package com.saucedemo.utils;

import com.saucedemo.config.FrameworkConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Centralised, reusable wait helpers built on top of {@link WebDriverWait}.
 *
 * <p>Why explicit waits instead of implicit waits?
 * Mixing implicit and explicit waits can cause unpredictable timeouts.
 * Keeping implicit wait at 0 and using explicit waits everywhere gives
 * deterministic, fast-failing tests.
 */
public final class WaitUtils {

    private WaitUtils() {}

    // ── Factory ──────────────────────────────────────────────────────────────

    /** Returns a new {@link WebDriverWait} using the default explicit timeout. */
    public static WebDriverWait defaultWait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(FrameworkConfig.EXPLICIT_WAIT_SEC));
    }

    /** Returns a new {@link WebDriverWait} with a custom timeout in seconds. */
    public static WebDriverWait customWait(WebDriver driver, int timeoutSeconds) {
        return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    // ── Element conditions ───────────────────────────────────────────────────

    /** Waits until the element identified by {@code locator} is visible. */
    public static WebElement waitForVisible(WebDriver driver, By locator) {
        return defaultWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Waits until the element is clickable (visible + enabled). */
    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return defaultWait(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    /** Waits until an element is present in the DOM (not necessarily visible). */
    public static WebElement waitForPresence(WebDriver driver, By locator) {
        return defaultWait(driver).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /** Returns {@code true} if an element exists in the DOM right now (no wait). */
    public static boolean elementExists(WebDriver driver, By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    // ── URL / page conditions ────────────────────────────────────────────────

    /** Waits until the current URL equals the expected value. */
    public static void waitForUrl(WebDriver driver, String expectedUrl) {
        defaultWait(driver).until(ExpectedConditions.urlToBe(expectedUrl));
    }

    /** Waits until the current URL contains the given fragment. */
    public static void waitForUrlContains(WebDriver driver, String urlFragment) {
        defaultWait(driver).until(ExpectedConditions.urlContains(urlFragment));
    }
}
