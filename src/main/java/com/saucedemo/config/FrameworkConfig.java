package com.saucedemo.config;

/**
 * Central configuration constants for the automation framework.
 *
 * <p>All configurable values that might change between environments are
 * gathered here. Runtime overrides are accepted via Java system properties
 * (e.g. {@code -Dbrowser=firefox}), with sensible defaults so the suite
 * runs out-of-the-box with no extra arguments.
 *
 * <p>Usage example:
 * <pre>
 *   String browser = FrameworkConfig.getBrowser();   // "chrome" by default
 *   boolean headless = FrameworkConfig.isHeadless(); // false by default
 * </pre>
 */
public final class FrameworkConfig {

    // ── URLs ────────────────────────────────────────────────────────────────
    public static final String BASE_URL               = "https://www.saucedemo.com";
    public static final String INVENTORY_URL          = BASE_URL + "/inventory.html";
    public static final String CART_URL               = BASE_URL + "/cart.html";
    public static final String CHECKOUT_STEP_ONE_URL  = BASE_URL + "/checkout-step-one.html";
    public static final String CHECKOUT_STEP_TWO_URL  = BASE_URL + "/checkout-step-two.html";
    public static final String CHECKOUT_COMPLETE_URL  = BASE_URL + "/checkout-complete.html";

    // ── Credentials (standard saucedemo test accounts) ───────────────────────
    public static final String STANDARD_USER     = "standard_user";
    public static final String LOCKED_OUT_USER   = "locked_out_user";
    public static final String PROBLEM_USER      = "problem_user";
    public static final String PERFORMANCE_USER  = "performance_glitch_user";
    public static final String PASSWORD          = "secret_sauce";

    // ── Timeouts (seconds) ───────────────────────────────────────────────────
    public static final int IMPLICIT_WAIT_SEC  = 0;   // Prefer explicit waits; keep implicit at 0
    public static final int EXPLICIT_WAIT_SEC  = 10;
    public static final int PAGE_LOAD_SEC      = 30;

    // ── Reporting ────────────────────────────────────────────────────────────
    public static final String REPORTS_DIR    = "test-output/extent-reports/";
    public static final String REPORT_FILE    = REPORTS_DIR + "TestReport.html";
    public static final String SCREENSHOTS_DIR = "test-output/screenshots/";

    // ── Browser / driver config (overridable via system properties) ──────────

    /**
     * Returns the browser to use. Defaults to {@code "chrome"}.
     * Override at runtime: {@code -Dbrowser=firefox}.
     */
    public static String getBrowser() {
        return System.getProperty("browser", "chrome");
    }

    /**
     * Returns {@code true} when the suite should run headless.
     * Override at runtime: {@code -Dheadless=true}.
     */
    public static boolean isHeadless() {
        return Boolean.parseBoolean(System.getProperty("headless", "false"));
    }

    // Prevent instantiation
    private FrameworkConfig() {}
}
