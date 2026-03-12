package appuim.project.infrastructure;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Appium driver setup for Android Settings app.
 */
public final class AppiumSettingsDriverSetup {
    public static AndroidDriver driver;

    private AppiumSettingsDriverSetup() {
        // Utility class
    }

    /**
     * Initialize AndroidDriver with Settings app capabilities.
     *
     * @throws MalformedURLException if Appium server URL is invalid
     */
    public static void initDriver() throws MalformedURLException {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setPlatformVersion("15") // adjust if needed
                .setDeviceName("emulator-5554") // adjust if needed
                .setAutomationName("UiAutomator2")
                .setAppPackage("com.android.settings")
                .setAppActivity("com.android.settings.Settings")
                .setNoReset(false)
                .setFullReset(false);

        driver = new AndroidDriver(new URL("http://127.0.0.1:4723/wd/hub"), options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
    }


    public static void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}