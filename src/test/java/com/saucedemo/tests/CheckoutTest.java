package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.config.FrameworkConfig;
import com.saucedemo.data.CheckoutTestData;
import com.saucedemo.pages.CheckoutPage;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.lang.reflect.Method;

/**
 * Tests for the end-to-end checkout flow.
 *
 * <p>Pre-condition: logged in as standard user, Backpack + Bike Light in cart,
 * and navigated to checkout step one.
 */
public class CheckoutTest extends BaseTest {

    private CheckoutPage checkoutPage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void loginAddItemsAndStartCheckout(Method method) {
        log.info("Pre-condition: login + add items + open checkout for '{}'", method.getName());

        InventoryPage inventoryPage = new LoginPage(getDriver())
                .login(FrameworkConfig.STANDARD_USER, FrameworkConfig.PASSWORD);

        inventoryPage.addBackpackAndBikeLight();

        checkoutPage = inventoryPage
                .goToCart()
                .proceedToCheckout();
    }

    // ── Happy path ────────────────────────────────────────────────────────────

    @Test(description = "Full checkout flow completes successfully with valid data",
          dataProvider = "validCustomerDetails",
          dataProviderClass = CheckoutTestData.class)
    public void fullCheckoutFlowCompletesSuccessfully(String firstName, String lastName,
                                                       String postalCode) {
        log.info("TEST: fullCheckoutFlow – {} {} / {}", firstName, lastName, postalCode);

        checkoutPage
                .fillInPersonalDetails(firstName, lastName, postalCode)
                .clickContinue()
                .assertItemInOverview("Sauce Labs Backpack", "$29.99")
                .assertItemInOverview("Sauce Labs Bike Light", "$9.99")
                .assertSubtotal("39.98")
                .clickFinish()
                .assertOrderComplete();
    }

    @Test(description = "Checkout step two shows both items in the order summary")
    public void checkoutOverviewShowsBothItems() {
        log.info("TEST: checkoutOverviewShowsBothItems");

        checkoutPage
                .fillInPersonalDetails("Test", "User", "12345")
                .clickContinue()
                .assertItemInOverview("Sauce Labs Backpack", "$29.99")
                .assertItemInOverview("Sauce Labs Bike Light", "$9.99");
    }

    @Test(description = "Checkout step two subtotal equals sum of item prices")
    public void checkoutSubtotalIsCorrect() {
        log.info("TEST: checkoutSubtotalIsCorrect");

        checkoutPage
                .fillInPersonalDetails("Test", "User", "12345")
                .clickContinue()
                .assertSubtotal("39.98");   // 29.99 + 9.99
    }

    // ── Negative / validation cases ───────────────────────────────────────────

    @Test(description = "Checkout step one shows error when required fields are missing",
          dataProvider = "invalidCustomerDetails",
          dataProviderClass = CheckoutTestData.class)
    public void checkoutStepOneValidatesRequiredFields(String firstName, String lastName,
                                                        String postalCode, String expectedError) {
        log.info("TEST: checkoutValidation – first='{}' last='{}' zip='{}' error='{}'",
                firstName, lastName, postalCode, expectedError);

        checkoutPage
                .fillInPersonalDetails(firstName, lastName, postalCode)
                .clickContinueExpectingError()
                .assertErrorMessage(expectedError);
    }
}
