package tests;

import appuim.project.infrastructure.AppiumDriverSetup;
import appuim.project.pages.ClockPage;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class TimerTest {

    private ClockPage clockPage;

    @BeforeEach
    public void setup() throws Exception {
        AppiumDriverSetup.initDriver();
        clockPage = new ClockPage(AppiumDriverSetup.driver);
    }

    @Test
    public void testTimerFunctionality_30Seconds() throws InterruptedException {
        assertNotNull(AppiumDriverSetup.driver, "הדרייבר לא אותחל בהצלחה!");

        // 1) Ensure app is up + go to Timer
        clockPage.clickTimerTab();

        // 2) Ensure keypad visible
        clockPage.waitForTimerKeypad();

        // 3) Set time (50 sec)
        clockPage.enterTime50Seconds();

        // 4) Verify digits captured (setup display)
        String setupText = clockPage.getSetupTimeText();
        System.out.println("SETUP TIME TEXT: " + setupText);
        assertTrue(setupText.contains("50s") || setupText.contains("50"), "הספרות לא נקלטו! נמצא: " + setupText);

        // 5) Start timer
        clockPage.clickStart();

        // 6) Wait 30 seconds and verify it decreased
        String beforeText = clockPage.getRunningTimeText();
        int beforeSec = ClockPage.parseToSeconds(beforeText);
        System.out.println("RUNNING TIME BEFORE: " + beforeText + " (" + beforeSec + " sec)");

        Thread.sleep(30_000);

        String afterText = clockPage.getRunningTimeText();
        int afterSec = ClockPage.parseToSeconds(afterText);
        System.out.println("RUNNING TIME AFTER 30s: " + afterText + " (" + afterSec + " sec)");

        assertTrue(afterSec < beforeSec, "הטיימר לא ירד. לפני=" + beforeText + ", אחרי=" + afterText);
        assertTrue((beforeSec - afterSec) >= 25, "הירידה קטנה מדי. לפני=" + beforeSec + " אחרי=" + afterSec);
    }

    @AfterEach
    public void tearDown() {
        AppiumDriverSetup.quitDriver();
    }
}