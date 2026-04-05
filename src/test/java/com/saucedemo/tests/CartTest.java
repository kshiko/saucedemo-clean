package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.FrameworkConfig;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;

/**
 * Tests for the shopping cart page.
 *
 * <p>Pre-condition: logged in as standard user with the Backpack
 * and Bike Light already added to the cart.
 */
public class CartTest extends BaseTest {

    private CartPage cartPage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void loginAndAddItems(Method method) {
        log.info("Pre-condition: login + add items for '{}'", method.getName());
        InventoryPage inventoryPage = new LoginPage(getDriver())
                .login(FrameworkConfig.STANDARD_USER, FrameworkConfig.PASSWORD);

        inventoryPage.addBackpackAndBikeLight();
        cartPage = inventoryPage.goToCart();
    }

    // ── Tests ─────────────────────────────────────────────────────────────────

    @Test(description = "Cart page URL is correct after navigation")
    public void cartPageUrlIsCorrect() {
        log.info("TEST: cartPageUrlIsCorrect");
        cartPage.assertOnCartPage();
    }

    @Test(description = "Cart contains Sauce Labs Backpack with correct price")
    public void cartContainsBackpack() {
        log.info("TEST: cartContainsBackpack");
        cartPage.assertItemInCart("Sauce Labs Backpack", "$29.99");
    }

    @Test(description = "Cart contains Sauce Labs Bike Light with correct price")
    public void cartContainsBikeLight() {
        log.info("TEST: cartContainsBikeLight");
        cartPage.assertItemInCart("Sauce Labs Bike Light", "$9.99");
    }

    @Test(description = "Cart shows exactly 2 items when 2 products were added")
    public void cartShowsCorrectItemCount() {
        log.info("TEST: cartShowsCorrectItemCount");
        cartPage.assertCartItemCount(2);
    }

    @Test(description = "Proceeding to checkout from cart lands on step one URL")
    public void proceedToCheckoutNavigatesToStepOne() {
        log.info("TEST: proceedToCheckoutNavigatesToStepOne");
        cartPage.proceedToCheckout();
        org.testng.Assert.assertEquals(getDriver().getCurrentUrl(),
                FrameworkConfig.CHECKOUT_STEP_ONE_URL,
                "Unexpected URL after clicking Checkout");
    }
}
