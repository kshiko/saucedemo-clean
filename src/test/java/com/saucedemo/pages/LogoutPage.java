package com.saucedemo.pages;

import com.saucedemo.config.FrameworkConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

/**
 * Page Object for the logout flow.
 *
 * <p>Logout is accessed via the hamburger menu on any post-login page.
 * This page object handles opening the menu, clicking logout, and
 * asserting the user is returned to the login page.
 */
public class LogoutPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    private static final By MENU_BUTTON       = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK       = By.id("logout_sidebar_link");
    private static final By MENU_CLOSE_BUTTON = By.id("react-burger-cross-btn");
    private static final By LOGIN_BUTTON      = By.id("login-button");

    public LogoutPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    /** Opens the hamburger navigation menu. */
    public LogoutPage openMenu() {
        log.info("Opening navigation menu");
        waitAndClick(MENU_BUTTON);
        // Wait for the logout link to be visible before proceeding
        waitForVisible(LOGOUT_LINK);
        return this;
    }

    /** Clicks the Logout link inside the navigation menu. */
    public LogoutPage clickLogout() {
        log.info("Clicking logout");
        waitAndClick(LOGOUT_LINK);
        // Wait until we're back on the login page
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON));
        return this;
    }

    /**
     * Convenience: opens menu and logs out in one call.
     */
    public LogoutPage logout() {
        return openMenu().clickLogout();
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /** Asserts the user has been returned to the login page after logout. */
    public LogoutPage assertLoggedOut() {
        log.info("Asserting logout success");
        Assert.assertEquals(getCurrentUrl(), FrameworkConfig.BASE_URL + "/",
                "Expected login page URL after logout but was: " + getCurrentUrl());
        Assert.assertTrue(isElementPresent(LOGIN_BUTTON),
                "Login button not visible – logout may have failed");
        return this;
    }
}
