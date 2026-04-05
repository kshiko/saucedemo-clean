package com.saucedemo.base;

import com.saucedemo.config.FrameworkConfig;
import com.saucedemo.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * Abstract base class for every test class.
 *
 * <p>Provides:
 * <ul>
 *   <li>Automatic browser launch ({@code @BeforeMethod}) and quit ({@code @AfterMethod}).</li>
 *   <li>Navigation to the SauceDemo base URL.</li>
 *   <li>A thread-local {@link WebDriver} getter so {@link com.saucedemo.listeners.TestListener}
 *       can access the driver for screenshot capture.</li>
 * </ul>
 *
 * <p>Subclasses must <em>not</em> override {@code @BeforeMethod} / {@code @AfterMethod} without
 * calling {@code super} – or, preferably, they should add their own setup in a separate
 * {@code @BeforeMethod} with a higher priority.
 */
public abstract class BaseTest {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    /** Thread-local driver – supports parallel test execution. */
    private final ThreadLocal<WebDriver> driverThread = new ThreadLocal<>();

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /**
     * Launches the browser and navigates to the application root before each test.
     *
     * @param method injected by TestNG – used for logging the test name
     */
    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        log.info("Setting up test: {}", method.getName());
        WebDriver driver = DriverFactory.createDriver();
        driverThread.set(driver);
        driver.get(FrameworkConfig.BASE_URL);
        log.info("Navigated to: {}", FrameworkConfig.BASE_URL);
    }

    /**
     * Quits the browser after each test, regardless of outcome.
     * Cleans up the thread-local reference to avoid leaks in parallel runs.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown(Method method) {
        log.info("Tearing down test: {}", method.getName());
        WebDriver driver = driverThread.get();
        if (driver != null) {
            try {
                driver.quit();
                log.info("Browser closed");
            } catch (Exception e) {
                log.warn("Failed to quit driver cleanly: {}", e.getMessage());
            } finally {
                driverThread.remove();
            }
        }
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    /**
     * Returns the {@link WebDriver} for the current thread.
     * Available to subclasses and the {@link com.saucedemo.listeners.TestListener}.
     */
    public WebDriver getDriver() {
        return driverThread.get();
    }
}
