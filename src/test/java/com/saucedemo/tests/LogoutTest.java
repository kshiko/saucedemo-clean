package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.FrameworkConfig;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.LogoutPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;

/**
 * Tests for the logout flow.
 *
 * <p>Pre-condition: user is logged in as standard_user before each test.
 */
public class LogoutTest extends BaseTest {

    private LogoutPage logoutPage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void loginAsStandardUser(Method method) {
        log.info("Pre-condition: login for '{}'", method.getName());
        // Login and wrap the resulting inventory page as a LogoutPage
        // (LogoutPage actions are available on any post-login page)
        new LoginPage(getDriver())
                .login(FrameworkConfig.STANDARD_USER, FrameworkConfig.PASSWORD);
        logoutPage = new LogoutPage(getDriver());
    }

    // ── Tests ─────────────────────────────────────────────────────────────────

    @Test(description = "User can open hamburger menu and log out successfully")
    public void logoutReturnsToLoginPage() {
        log.info("TEST: logoutReturnsToLoginPage");
        logoutPage.logout().assertLoggedOut();
    }

    @Test(description = "After logout, navigating back does not restore the session")
    public void logoutInvalidatesSession() {
        log.info("TEST: logoutInvalidatesSession");
        logoutPage.logout().assertLoggedOut();

        // Attempt to navigate directly to the inventory page
        getDriver().navigate().to(FrameworkConfig.INVENTORY_URL);

        // Should be redirected back to login
        String currentUrl = getDriver().getCurrentUrl();
        org.testng.Assert.assertEquals(currentUrl, FrameworkConfig.BASE_URL + "/",
                "Expected redirect to login page but landed on: " + currentUrl);
    }

    @Test(description = "Menu opens and shows logout link before clicking logout")
    public void menuOpensWithLogoutLink() {
        log.info("TEST: menuOpensWithLogoutLink");
        logoutPage.openMenu();
        // asserting logout link is visible is done inside openMenu() via waitForVisible
        // If we reach here without timeout, the link was visible.
    }
}
