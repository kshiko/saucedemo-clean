package com.saucedemo.data;

import org.testng.annotations.DataProvider;

/**
 * TestNG {@link DataProvider}s for checkout-related tests.
 *
 * <p>Separating test data from test logic keeps tests readable and makes
 * it trivial to add new data sets without touching the test class.
 */
public class CheckoutTestData {

    /**
     * Valid customer detail combinations.
     * Format: { firstName, lastName, postalCode }
     */
    @DataProvider(name = "validCustomerDetails")
    public static Object[][] validCustomerDetails() {
        return new Object[][] {
                { "Jane",  "Doe",    "10001" },
                { "John",  "Smith",  "90210" },
                { "Alice", "Wonder", "2000"  },
        };
    }

    /**
     * Invalid / incomplete customer detail combinations that should
     * trigger a validation error on checkout step one.
     * Format: { firstName, lastName, postalCode, expectedErrorFragment }
     */
    @DataProvider(name = "invalidCustomerDetails")
    public static Object[][] invalidCustomerDetails() {
        return new Object[][] {
                { "",      "Doe",   "10001", "First Name is required"   },
                { "Jane",  "",      "10001", "Last Name is required"    },
                { "Jane",  "Doe",   "",      "Postal Code is required"  },
        };
    }
}
