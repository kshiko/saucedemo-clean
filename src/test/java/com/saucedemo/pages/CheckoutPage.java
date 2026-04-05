package com.saucedemo.pages;

import com.saucedemo.config.FrameworkConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object covering both checkout steps and the confirmation page.
 *
 * <ul>
 *   <li>Step One  – personal information form ({@code /checkout-step-one.html})</li>
 *   <li>Step Two  – order overview ({@code /checkout-step-two.html})</li>
 *   <li>Complete  – order confirmation ({@code /checkout-complete.html})</li>
 * </ul>
 */
public class CheckoutPage extends BasePage {

    // ── Step One locators ─────────────────────────────────────────────────────
    private static final By FIRST_NAME_FIELD  = By.id("first-name");
    private static final By LAST_NAME_FIELD   = By.id("last-name");
    private static final By POSTAL_CODE_FIELD = By.id("postal-code");
    private static final By CONTINUE_BUTTON   = By.id("continue");
    private static final By ERROR_MESSAGE     = By.cssSelector("[data-test='error']");

    // ── Step Two locators ─────────────────────────────────────────────────────
    private static final By ITEM_NAMES        = By.className("inventory_item_name");
    private static final By ITEM_PRICES       = By.className("inventory_item_price");
    private static final By SUMMARY_SUBTOTAL  = By.className("summary_subtotal_label");
    private static final By SUMMARY_TAX       = By.className("summary_tax_label");
    private static final By SUMMARY_TOTAL     = By.className("summary_total_label");
    private static final By FINISH_BUTTON     = By.id("finish");

    // ── Confirmation locators ─────────────────────────────────────────────────
    private static final By COMPLETE_HEADER   = By.className("complete-header");
    private static final By COMPLETE_TEXT     = By.className("complete-text");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    // ── Step One actions ──────────────────────────────────────────────────────

    /**
     * Fills in the customer information form.
     *
     * @return {@code this} for method chaining
     */
    public CheckoutPage fillInPersonalDetails(String firstName, String lastName, String postalCode) {
        log.info("Filling checkout details: {} {} / {}", firstName, lastName, postalCode);
        type(FIRST_NAME_FIELD, firstName);
        type(LAST_NAME_FIELD, lastName);
        type(POSTAL_CODE_FIELD, postalCode);
        return this;
    }

    /** Clicks Continue and advances to Step Two. */
    public CheckoutPage clickContinue() {
        log.info("Clicking Continue on checkout step one");
        waitAndClick(CONTINUE_BUTTON);
        waitForUrl(FrameworkConfig.CHECKOUT_STEP_TWO_URL);
        return this;
    }

    /**
     * Clicks Continue when a validation error is expected.
     * Does NOT wait for the step-two URL – returns {@code this} to allow
     * error assertions on step one.
     */
    public CheckoutPage clickContinueExpectingError() {
        log.info("Clicking Continue (expecting validation error)");
        waitAndClick(CONTINUE_BUTTON);
        return this;
    }

    // ── Step Two actions ──────────────────────────────────────────────────────

    /** Clicks Finish to place the order. */
    public CheckoutPage clickFinish() {
        log.info("Clicking Finish to place order");
        waitAndClick(FINISH_BUTTON);
        waitForUrl(FrameworkConfig.CHECKOUT_COMPLETE_URL);
        return this;
    }

    // ── Step Two assertions ───────────────────────────────────────────────────

    /**
     * Asserts that the order overview lists an item with the given name and price.
     *
     * <p>Searches all line items so this method can be called once per product.
     */
    public CheckoutPage assertItemInOverview(String expectedName, String expectedPrice) {
        log.info("Asserting order overview contains: {} at {}", expectedName, expectedPrice);

        List<String> names = driver.findElements(ITEM_NAMES)
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());

        List<String> prices = driver.findElements(ITEM_PRICES)
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());

        Assert.assertTrue(names.contains(expectedName),
                "Item '" + expectedName + "' not found in order overview. Found: " + names);

        int index = names.indexOf(expectedName);
        Assert.assertEquals(prices.get(index), expectedPrice,
                "Price mismatch for '" + expectedName + "'");
        return this;
    }

    /** Asserts that the subtotal label contains the expected value. */
    public CheckoutPage assertSubtotal(String expectedSubtotal) {
        log.info("Asserting subtotal contains: {}", expectedSubtotal);
        String subtotal = getText(SUMMARY_SUBTOTAL);
        Assert.assertTrue(subtotal.contains(expectedSubtotal),
                "Expected subtotal to contain '" + expectedSubtotal + "' but was: '" + subtotal + "'");
        return this;
    }

    // ── Confirmation assertions ───────────────────────────────────────────────

    /** Asserts the order confirmation header is displayed. */
    public CheckoutPage assertOrderComplete() {
        log.info("Asserting order completion");
        Assert.assertEquals(getCurrentUrl(), FrameworkConfig.CHECKOUT_COMPLETE_URL,
                "Not on checkout complete page");

        String headerText = getText(COMPLETE_HEADER);
        Assert.assertEquals(headerText, "Thank you for your order!",
                "Unexpected completion header: " + headerText);
        return this;
    }

    /** Asserts the error message is visible with the expected text. */
    public CheckoutPage assertErrorMessage(String expectedMessage) {
        String actual = getText(ERROR_MESSAGE);
        Assert.assertTrue(actual.contains(expectedMessage),
                "Expected error '" + expectedMessage + "' but got: '" + actual + "'");
        return this;
    }
}
