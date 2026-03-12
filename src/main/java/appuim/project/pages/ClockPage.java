package appuim.project.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Page Object for Google Clock (DeskClock) - Timer.
 * Verified on Android 15 emulator where running timer shows seconds in: com.google.android.deskclock:id/timer_text
 */
public class ClockPage {

    private static final String PKG = "com.google.android.deskclock";

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public ClockPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private final By timerTab = AppiumBy.accessibilityId("Timer");

    private final By digitKey5 = AppiumBy.xpath("//android.widget.Button[@content-desc='5' or @text='5']");
    private final By digitKey0 = AppiumBy.xpath("//android.widget.Button[@content-desc='0' or @text='0']");

    private final By startBtn = AppiumBy.id(PKG + ":id/fab");

    // Setup text appears like: "00h 00m 50s"
    private final By setupDisplay = AppiumBy.xpath(
            "//android.widget.TextView[contains(@text,'h') and contains(@text,'m') and contains(@text,'s')]"
    );

    // Running countdown shows seconds only, e.g. "49"
    private final By runningSeconds = AppiumBy.id(PKG + ":id/timer_text");

    public void clickTimerTab() {
        wait.until(ExpectedConditions.elementToBeClickable(timerTab)).click();
    }

    public void waitForTimerKeypad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(digitKey5));
    }

    public void enterTime50Seconds() {
        wait.until(ExpectedConditions.elementToBeClickable(digitKey5)).click();
        wait.until(ExpectedConditions.elementToBeClickable(digitKey0)).click();
    }

    public String getSetupTimeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(setupDisplay)).getText();
    }

    public void clickStart() {
        wait.until(ExpectedConditions.elementToBeClickable(startBtn)).click();
    }

    public String getRunningTimeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(runningSeconds)).getText();
    }

    /**
     * Parse timer text into seconds.
     * Supports:
     *  - "49" (seconds remaining)
     *  - "00h 00m 50s"
     *  - "0:50" / "00:50" / "1:02:03" (fallback for other builds)
     */
    public static int parseToSeconds(String timeText) {
        if (timeText == null || timeText.isBlank()) {
            throw new IllegalArgumentException("timeText is null/blank");
        }

        String t = timeText.trim();

        if (t.matches("^\\d+$")) {
            return Integer.parseInt(t);
        }

        Pattern hms = Pattern.compile("(?:(\\d+)h)?\\s*(?:(\\d+)m)?\\s*(?:(\\d+)s)?", Pattern.CASE_INSENSITIVE);
        Matcher m = hms.matcher(t.replaceAll("\\s+", " "));
        if (m.matches() && (m.group(1) != null || m.group(2) != null || m.group(3) != null)) {
            int hh = safeInt(m.group(1));
            int mm = safeInt(m.group(2));
            int ss = safeInt(m.group(3));
            return hh * 3600 + mm * 60 + ss;
        }

        if (t.contains(":")) {
            String[] parts = t.split(":");
            if (parts.length == 2) {
                int mm = Integer.parseInt(parts[0].trim());
                int ss = Integer.parseInt(parts[1].trim());
                return mm * 60 + ss;
            }
            if (parts.length == 3) {
                int hh = Integer.parseInt(parts[0].trim());
                int mm = Integer.parseInt(parts[1].trim());
                int ss = Integer.parseInt(parts[2].trim());
                return hh * 3600 + mm * 60 + ss;
            }
        }

        throw new IllegalArgumentException("Unsupported time format: " + timeText);
    }

    private static int safeInt(String s) {
        if (s == null || s.isBlank()) {
            return 0;
        }
        return Integer.parseInt(s.trim());
    }
}