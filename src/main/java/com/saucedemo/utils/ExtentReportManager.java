package com.saucedemo.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.saucedemo.config.FrameworkConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;

/**
 * Thread-safe singleton that manages the {@link ExtentReports} instance and
 * per-thread {@link ExtentTest} references.
 *
 * <p>Tests never create {@code ExtentTest} objects directly – the
 * {@link com.saucedemo.listeners.TestListener} drives the lifecycle:
 * <ol>
 *   <li>{@code createTest(name)} – called in {@code @BeforeMethod}.</li>
 *   <li>{@code getTest()} – used inside tests to log steps.</li>
 *   <li>{@code flush()} – called once in {@code @AfterSuite} to write the HTML.</li>
 * </ol>
 */
public final class ExtentReportManager {

    private static final Logger log = LoggerFactory.getLogger(ExtentReportManager.class);

    /** Lazy singleton – initialised once when first test is registered. */
    private static ExtentReports extent;

    /** ThreadLocal so parallel tests each have their own {@link ExtentTest}. */
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    private ExtentReportManager() {}

    // ── Initialisation ───────────────────────────────────────────────────────

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            extent = createInstance();
        }
        return extent;
    }

    private static ExtentReports createInstance() {
        String reportPath = Paths.get(FrameworkConfig.REPORT_FILE).toAbsolutePath().toString();

        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setTheme(Theme.DARK);
        spark.config().setDocumentTitle("SauceDemo Automation Report");
        spark.config().setReportName("SauceDemo Test Results");
        spark.config().setTimeStampFormat("dd MMM yyyy HH:mm:ss");
        spark.config().setEncoding("UTF-8");

        ExtentReports er = new ExtentReports();
        er.attachReporter(spark);
        er.setSystemInfo("Application", "SauceDemo");
        er.setSystemInfo("Environment", "QA");
        er.setSystemInfo("Browser", FrameworkConfig.getBrowser());
        er.setSystemInfo("Base URL", FrameworkConfig.BASE_URL);
        er.setSystemInfo("Java Version", System.getProperty("java.version"));
        er.setSystemInfo("OS", System.getProperty("os.name"));

        log.info("ExtentReports initialised – report will be written to: {}", reportPath);
        return er;
    }

    // ── Per-test lifecycle ───────────────────────────────────────────────────

    /** Creates and registers an {@link ExtentTest} for the current thread. */
    public static ExtentTest createTest(String testName) {
        ExtentTest test = getInstance().createTest(testName);
        testThread.set(test);
        return test;
    }

    /** Returns the {@link ExtentTest} for the current thread. */
    public static ExtentTest getTest() {
        return testThread.get();
    }

    /** Removes the thread-local reference (called after each test). */
    public static void removeTest() {
        testThread.remove();
    }

    /** Flushes all pending results to disk.  Call once after the suite finishes. */
    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
            log.info("ExtentReports flushed.");
        }
    }
}
