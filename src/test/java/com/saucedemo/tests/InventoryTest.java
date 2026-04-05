package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.FrameworkConfig;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;

/**
 * Tests for the inventory (product listing) page.
 *
 * <p>All tests require a logged-in session, so {@code loginAsStandardUser()}
 * runs before each test method in addition to {@link BaseTest#setUp}.
 */
public class InventoryTest extends BaseTest {

    private InventoryPage inventoryPage;

    /**
     * Logs in as the standard user before every test.
     * Priority = 1 ensures this runs after BaseTest.setUp (priority 0 default).
     */
    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void loginAsStandardUser(Method method) {
        log.info("Pre-condition: logging in for test '{}'", method.getName());
        inventoryPage = new LoginPage(getDriver())
                .login(FrameworkConfig.STANDARD_USER, FrameworkConfig.PASSWORD);
    }

    // ── Tests ─────────────────────────────────────────────────────────────────

    @Test(description = "Inventory page loads with products after login")
    public void inventoryPageLoadsAfterLogin() {
        log.info("TEST: inventoryPageLoadsAfterLogin");
        inventoryPage.assertInventoryLoaded();
    }

    @Test(description = "Cart is empty before any items are added")
    public void cartIsInitiallyEmpty() {
        log.info("TEST: cartIsInitiallyEmpty");
        inventoryPage.assertCartIsEmpty();
    }

    @Test(description = "Cart badge shows 2 after adding two specific products")
    public void addTwoItemsUpdatesCartBadge() {
        log.info("TEST: addTwoItemsUpdatesCartBadge");
        inventoryPage
                .assertCartIsEmpty()
                .addBackpackAndBikeLight()
                .assertCartCount(2);
    }

    @Test(description = "Cart badge increments correctly when adding items one at a time")
    public void cartBadgeIncrementsPerItem() {
        log.info("TEST: cartBadgeIncrementsPerItem");
        inventoryPage.assertCartIsEmpty();

        inventoryPage.addItemsToCart(1);
        inventoryPage.assertCartCount(1);

        inventoryPage.addItemsToCart(1);
        inventoryPage.assertCartCount(2);
    }
}
