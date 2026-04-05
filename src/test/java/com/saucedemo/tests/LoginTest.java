package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.FrameworkConfig;
import com.saucedemo.data.LoginTestData;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.annotations.Test;

/**
 * Tests for the SauceDemo login page.
 *
 * <p>Covers:
 * <ul>
 *   <li>Successful login with valid credentials</li>
 *   <li>Failed login with invalid / empty credentials (data-driven)</li>
 *   <li>Locked-out user error</li>
 * </ul>
 *
 * <p>Each test gets a fresh browser from {@link BaseTest#setUp}.
 */
public class LoginTest extends BaseTest {

    // ── Happy path ────────────────────────────────────────────────────────────

    @Test(description = "Standard user can log in successfully",
          dataProvider = "validCredentials",
          dataProviderClass = LoginTestData.class)
    public void loginWithValidCredentials(String username, String password) {
        log.info("TEST: loginWithValidCredentials – user={}", username);

        LoginPage loginPage = new LoginPage(getDriver());
        InventoryPage inventoryPage = loginPage.login(username, password);

        inventoryPage.assertInventoryLoaded();
        log.info("PASS: Inventory page loaded after login");
    }

    @Test(description = "Login navigates to the inventory URL")
    public void loginRedirectsToInventory() {
        log.info("TEST: loginRedirectsToInventory");

        new LoginPage(getDriver())
                .login(FrameworkConfig.STANDARD_USER, FrameworkConfig.PASSWORD);

        String currentUrl = getDriver().getCurrentUrl();
        org.testng.Assert.assertEquals(currentUrl, FrameworkConfig.INVENTORY_URL,
                "Unexpected URL after login: " + currentUrl);
    }

    // ── Negative / error cases ────────────────────────────────────────────────

    @Test(description = "Login fails and shows error for invalid credentials",
          dataProvider = "invalidCredentials",
          dataProviderClass = LoginTestData.class)
    public void loginWithInvalidCredentialsShowsError(String username, String password,
                                                       String expectedError) {
        log.info("TEST: loginWithInvalidCredentials – user='{}', expectedError='{}'",
                username, expectedError);

        new LoginPage(getDriver())
                .enterUsername(username)
                .enterPassword(password)
                .clickLoginExpectingFailure()
                .assertErrorMessage(expectedError);
    }

    @Test(description = "Login page shows no error on first load")
    public void loginPageHasNoInitialError() {
        log.info("TEST: loginPageHasNoInitialError");
        new LoginPage(getDriver()).assertNoError();
    }
}
