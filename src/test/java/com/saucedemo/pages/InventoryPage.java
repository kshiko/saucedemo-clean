package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;

import java.util.List;

/**
 * Page Object for the product inventory page ({@code /inventory.html}).
 *
 * <p>Covers adding / removing items, asserting cart badge count, and
 * navigating to the cart.
 */
public class InventoryPage extends BasePage {

    // ── Locators ──────────────────────────────────────────────────────────────
    private static final By CART_ICON          = By.className("shopping_cart_link");
    private static final By CART_BADGE         = By.className("shopping_cart_badge");
    private static final By INVENTORY_ITEMS    = By.className("inventory_item");
    private static final By ITEM_NAME          = By.className("inventory_item_name");
    private static final By ADD_TO_CART_BTN    = By.cssSelector(".btn_primary.btn_inventory");
    private static final By REMOVE_BTN         = By.cssSelector(".btn_secondary.btn_inventory");

    // Specific product add-to-cart buttons (used in original project)
    private static final By ADD_BACKPACK       = By.id("add-to-cart-sauce-labs-backpack");
    private static final By ADD_BIKE_LIGHT     = By.id("add-to-cart-sauce-labs-bike-light");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    /**
     * Adds the Sauce Labs Backpack and Bike Light to the cart.
     * Mirrors the original project's {@code addFirstTwoItemsToCart()}.
     */
    public InventoryPage addBackpackAndBikeLight() {
        log.info("Adding Sauce Labs Backpack to cart");
        waitAndClick(ADD_BACKPACK);
        log.info("Adding Sauce Labs Bike Light to cart");
        waitAndClick(ADD_BIKE_LIGHT);
        return this;
    }

    /**
     * Adds the first {@code count} items from the inventory to the cart.
     *
     * @param count how many items to add (1-based, max = available items)
     */
    public InventoryPage addItemsToCart(int count) {
        List<WebElement> addButtons = driver.findElements(ADD_TO_CART_BTN);
        Assert.assertTrue(addButtons.size() >= count,
                "Requested " + count + " items but only " + addButtons.size() + " available");
        for (int i = 0; i < count; i++) {
            log.info("Adding item #{} to cart", i + 1);
            addButtons.get(i).click();
        }
        return this;
    }

    /** Navigates to the shopping cart. */
    public CartPage goToCart() {
        log.info("Navigating to cart");
        waitAndClick(CART_ICON);
        return new CartPage(driver);
    }

    // ── Assertions ────────────────────────────────────────────────────────────

    /**
     * Asserts that the cart badge shows the expected item count.
     *
     * @param expectedCount expected number displayed on the badge
     */
    public InventoryPage assertCartCount(int expectedCount) {
        log.info("Asserting cart count is {}", expectedCount);
        String actual = getText(CART_BADGE);
        Assert.assertEquals(actual, String.valueOf(expectedCount),
                "Cart badge count mismatch");
        return this;
    }

    /**
     * Asserts that the cart badge is NOT present (i.e. cart is empty).
     * The badge element is only rendered when count > 0, so absence = empty cart.
     */
    public InventoryPage assertCartIsEmpty() {
        log.info("Asserting cart is empty (badge absent)");
        Assert.assertFalse(
                isElementPresent(CART_BADGE),
                "Cart badge is displayed but cart should be empty"
        );
        return this;
    }

    /** Asserts that the inventory page is loaded by checking the item list. */
    public InventoryPage assertInventoryLoaded() {
        log.info("Asserting inventory page is loaded");
        List<WebElement> items = driver.findElements(INVENTORY_ITEMS);
        Assert.assertTrue(items.size() > 0, "No inventory items found on page");
        return this;
    }
}
