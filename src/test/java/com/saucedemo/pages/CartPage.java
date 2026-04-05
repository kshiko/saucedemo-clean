package com.saucedemo.pages;

import com.saucedemo.config.FrameworkConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for the shopping cart ({@code /cart.html}).
 */
public class CartPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    private static final By CART_ITEMS         = By.className("cart_item");
    private static final By ITEM_NAMES         = By.className("inventory_item_name");
    private static final By ITEM_PRICES        = By.className("inventory_item_price");
    private static final By CHECKOUT_BUTTON    = By.id("checkout");
    private static final By CONTINUE_SHOPPING  = By.id("continue-shopping");
    private static final By CART_QUANTITY      = By.className("cart_quantity");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    /** Clicks the Checkout button and returns the {@link CheckoutPage}. */
    public CheckoutPage proceedToCheckout() {
        log.info("Proceeding to checkout");
        waitAndClick(CHECKOUT_BUTTON);
        waitForUrl(FrameworkConfig.CHECKOUT_STEP_ONE_URL);
        return new CheckoutPage(driver);
    }

    /** Clicks Continue Shopping and returns to the {@link InventoryPage}. */
    public InventoryPage continueShopping() {
        log.info("Clicking 'Continue Shopping'");
        waitAndClick(CONTINUE_SHOPPING);
        return new InventoryPage(driver);
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Asserts that a cart item with the given name and price exists.
     *
     * <p>Searches all cart items – not just the first – so multiple items
     * can be validated independently.
     *
     * @param expectedName  exact item name
     * @param expectedPrice price string including the $ sign, e.g. {@code "$29.99"}
     */
    public CartPage assertItemInCart(String expectedName, String expectedPrice) {
        log.info("Asserting cart contains: {} at {}", expectedName, expectedPrice);

        List<String> names = driver.findElements(ITEM_NAMES)
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());

        List<String> prices = driver.findElements(ITEM_PRICES)
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());

        Assert.assertTrue(names.contains(expectedName),
                "Item '" + expectedName + "' not found in cart. Cart contains: " + names);

        int index = names.indexOf(expectedName);
        Assert.assertEquals(prices.get(index), expectedPrice,
                "Price mismatch for item '" + expectedName + "'");
        return this;
    }

    /** Asserts that the cart displays the expected number of line items. */
    public CartPage assertCartItemCount(int expectedCount) {
        log.info("Asserting cart has {} items", expectedCount);
        int actual = driver.findElements(CART_ITEMS).size();
        Assert.assertEquals(actual, expectedCount,
                "Expected " + expectedCount + " cart items but found " + actual);
        return this;
    }

    /** Asserts the current URL is the cart page. */
    public CartPage assertOnCartPage() {
        Assert.assertEquals(getCurrentUrl(), FrameworkConfig.CART_URL,
                "Not on cart page – actual URL: " + getCurrentUrl());
        return this;
    }
}
