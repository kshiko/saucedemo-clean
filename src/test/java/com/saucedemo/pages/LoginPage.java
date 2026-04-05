package com.saucedemo.pages;

import com.saucedemo.config.FrameworkConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

/**
 * Page Object for the SauceDemo login screen ({@code /}).
 *
 * <p>Exposes actions (enter credentials, click login) and assertions
 * (verify successful login, verify error message).
 */
public class LoginPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    private static final By USERNAME_FIELD  = By.id("user-name");
    private static final By PASSWORD_FIELD  = By.id("password");
    private static final By LOGIN_BUTTON    = By.id("login-button");
    private static final By ERROR_MESSAGE   = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    /** Types the given username into the username field. */
    public LoginPage enterUsername(String username) {
        log.info("Entering username: {}", username);
        type(USERNAME_FIELD, username);
        return this;
    }

    /** Types the given password into the password field. */
    public LoginPage enterPassword(String password) {
        log.info("Entering password");
        type(PASSWORD_FIELD, password);
        return this;
    }

    /** Clicks the Login button. */
    public InventoryPage clickLogin() {
        log.info("Clicking login button");
        waitAndClick(LOGIN_BUTTON);
        waitForUrl(FrameworkConfig.INVENTORY_URL);
        return new InventoryPage(driver);
    }

    /**
     * Clicks the login button when bad credentials are expected.
     * Does NOT wait for the inventory URL – returns this page.
     */
    public LoginPage clickLoginExpectingFailure() {
        log.info("Clicking login button (expecting failure)");
        waitAndClick(LOGIN_BUTTON);
        return this;
    }

    /**
     * Convenience method: enters credentials and clicks Login in one call.
     *
     * @param username test username
     * @param password test password
     * @return the {@link InventoryPage} after successful login
     */
    public InventoryPage login(String username, String password) {
        return enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /** Asserts that the error banner is displayed with the expected message. */
    public LoginPage assertErrorMessage(String expectedMessage) {
        log.info("Asserting error message contains: {}", expectedMessage);
        String actualMessage = getText(ERROR_MESSAGE);
        Assert.assertTrue(
                actualMessage.contains(expectedMessage),
                "Expected error to contain '" + expectedMessage + "' but was: '" + actualMessage + "'"
        );
        return this;
    }

    /** Asserts that no error message is visible. */
    public LoginPage assertNoError() {
        Assert.assertFalse(
                isElementPresent(ERROR_MESSAGE),
                "Unexpected error message displayed on login page"
        );
        return this;
    }
}
