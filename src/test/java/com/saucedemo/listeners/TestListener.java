package com.saucedemo.listeners;

import com.aventstack.extentreports.Status;
import com.saucedemo.base.BaseTest;
import com.saucedemo.utils.ExtentReportManager;
import com.saucedemo.utils.ScreenshotUtils;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * TestNG listener wired into the suite via {@code testng.xml}.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Creates an ExtentTest entry for every test method.</li>
 *   <li>Marks tests PASS / FAIL / SKIP in the report.</li>
 *   <li>Attaches a screenshot to the report on failure.</li>
 *   <li>Flushes the report once the entire suite finishes.</li>
 * </ul>
 */
public class TestListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(TestListener.class);

    // ── Suite lifecycle ──────────────────────────────────────────────────────

    @Override
    public void onStart(ITestContext context) {
        log.info("▶  Suite starting: {}", context.getName());
        ExtentReportManager.getInstance(); // eagerly initialise the report
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("■  Suite finished: {}", context.getName());
        ExtentReportManager.flush();
    }

    // ── Test lifecycle ───────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        String testName = formatName(result);
        log.info("  → Starting: {}", testName);
        ExtentReportManager.createTest(testName);
        ExtentReportManager.getTest().info("Test started");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("  ✔ PASSED:  {}", formatName(result));
        ExtentReportManager.getTest().pass("Test passed");
        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = formatName(result);
        log.error("  ✘ FAILED:  {}", testName);

        // Capture screenshot via the driver held by the test instance
        if (result.getInstance() instanceof BaseTest baseTest) {
            String screenshotPath = ScreenshotUtils.capture(baseTest.getDriver(), testName);
            if (screenshotPath != null) {
                ExtentReportManager.getTest()
                        .addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
            }
        }

        ExtentReportManager.getTest()
                .log(Status.FAIL, result.getThrowable());

        ExtentReportManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("  ⚠ SKIPPED: {}", formatName(result));
        ExtentReportManager.getTest()
                .skip("Test skipped: " + result.getThrowable().getMessage());
        ExtentReportManager.removeTest();
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private String formatName(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName()
                + " :: " + result.getMethod().getMethodName();
    }
}
