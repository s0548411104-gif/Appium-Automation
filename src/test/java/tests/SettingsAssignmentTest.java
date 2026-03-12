package tests;

import appuim.project.infrastructure.AppiumSettingsDriverSetup;
import appuim.project.pages.SettingsMainMenuItem;
import appuim.project.pages.SettingsPage;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class SettingsAssignmentTest {

    private SettingsPage settingsPage;

    @BeforeEach
    public void setup() throws Exception {
        AppiumSettingsDriverSetup.initDriver();

        assertEquals(
                "com.android.settings",
                AppiumSettingsDriverSetup.driver.getCurrentPackage(),
                "Settings app did not launch"
        );

        settingsPage = new SettingsPage(AppiumSettingsDriverSetup.driver);
    }

    @Test
    public void testNavigateDirectlyToAbout() {
        // Go directly to About (from the main Settings screen)
        try {
            settingsPage.openMainMenuItem(SettingsMainMenuItem.ABOUT_DEVICE);
        } catch (Exception e) {
            System.out.println("DEBUG - CURRENT ACTIVITY: " + AppiumSettingsDriverSetup.driver.currentActivity());
            System.out.println("DEBUG - PAGE SOURCE (main settings):\n" + AppiumSettingsDriverSetup.driver.getPageSource());
            throw e;
        }

        boolean onAboutPage =
                settingsPage.isOnPageWithTitle("About emulated device")
                        || settingsPage.isOnPageWithTitle("About phone")
                        || settingsPage.isOnPageWithTitle("About device");

        assertTrue(
                onAboutPage,
                "Did not navigate to an About page. PageSource:\n" + AppiumSettingsDriverSetup.driver.getPageSource()
        );
    }

    @AfterEach
    public void tearDown() {
        AppiumSettingsDriverSetup.quitDriver();
    }
}