package appuim.project.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for Android Settings navigation.
 * Uses robust UiScrollable fallback (scrollable(true)) to support different containers.
 */
public class SettingsPage {

    private static final String SETTINGS_PKG = "com.android.settings";

    // Common title ids across builds
    private static final By[] TITLE_CANDIDATES = new By[]{
            AppiumBy.id(SETTINGS_PKG + ":id/collapsing_toolbar"),
            AppiumBy.id(SETTINGS_PKG + ":id/action_bar_title"),
            AppiumBy.id("android:id/action_bar_title")
    };

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public SettingsPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    /** Open item by enum (tries multiple labels). */
    public void openMainMenuItem(SettingsMainMenuItem item) {
        if (item == null) throw new IllegalArgumentException("item must not be null");
        scrollToAnyAndClick(item.getVisibleTexts());
    }

    /**
     * Robust scrolling:
     * 1) Try scrolling inside ANY scrollable container: new UiScrollable(new UiSelector().scrollable(true))
     * This avoids depending on recycler_view resource-id which changes across builds/screens.
     */
    public void scrollToTextAndClick(String text) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException("text must not be null/blank");
        String esc = escape(text);

        // Try by visible text
        By byText = AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))" +
                        ".scrollIntoView(new UiSelector().textContains(\"" + esc + "\"))"
        );

        try {
            wait.until(ExpectedConditions.elementToBeClickable(byText)).click();
            return;
        } catch (Exception ignored) {
            // continue to content-desc attempt
        }

        // Try by content-desc (description)
        By byDesc = AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))" +
                        ".scrollIntoView(new UiSelector().descriptionContains(\"" + esc + "\"))"
        );

        wait.until(ExpectedConditions.elementToBeClickable(byDesc)).click();
    }

    /** Try multiple candidates in order. */
    public void scrollToAnyAndClick(String... candidates) {
        if (candidates == null || candidates.length == 0) {
            throw new IllegalArgumentException("candidates must not be null/empty");
        }

        RuntimeException last = null;
        for (String c : candidates) {
            try {
                scrollToTextAndClick(c);
                return;
            } catch (Exception e) {
                last = new RuntimeException("Failed candidate: " + c, e);
            }
        }
        throw last != null ? last : new RuntimeException("Failed all candidates");
    }

    /**
     * Verify we're on a page with a title.
     * Robust check: try exact visible text anywhere, else check common title elements.
     */
    public boolean isOnPageWithTitle(String expectedTitle) {
        if (expectedTitle == null || expectedTitle.isBlank()) {
            throw new IllegalArgumentException("expectedTitle must not be null/blank");
        }
        String t = expectedTitle.trim();

        // 1) Visible text anywhere (most robust)
        By byText = AppiumBy.androidUIAutomator("new UiSelector().text(\"" + escape(t) + "\")");
        if (!driver.findElements(byText).isEmpty()) {
            return true;
        }

        // 2) Check title candidates
        for (By titleBy : TITLE_CANDIDATES) {
            try {
                WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(titleBy));
                String text = el.getText();
                String contentDesc = el.getAttribute("content-desc");
                if (equalsIgnoreCaseTrim(text, t) || equalsIgnoreCaseTrim(contentDesc, t)) {
                    return true;
                }
            } catch (TimeoutException ignored) {
            } catch (Exception ignored) {
            }
        }

        return false;
    }

    private static boolean equalsIgnoreCaseTrim(String a, String b) {
        if (a == null || b == null) return false;
        return a.trim().equalsIgnoreCase(b.trim());
    }

    private static String escape(String s) {
        return s.replace("\"", "\\\"");
    }
}