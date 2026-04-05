package com.saucedemo.data;

import com.saucedemo.config.FrameworkConfig;
import org.testng.annotations.DataProvider;

/**
 * TestNG {@link DataProvider}s for login-related tests.
 */
public class LoginTestData {

    /**
     * Valid credentials that should successfully authenticate.
     * Format: { username, password }
     */
    @DataProvider(name = "validCredentials")
    public static Object[][] validCredentials() {
        return new Object[][] {
                { FrameworkConfig.STANDARD_USER, FrameworkConfig.PASSWORD },
        };
    }

    /**
     * Invalid credential combinations and the expected error message fragment.
     * Format: { username, password, expectedErrorFragment }
     */
    @DataProvider(name = "invalidCredentials")
    public static Object[][] invalidCredentials() {
        return new Object[][] {
                { "invalid_user",               "wrong_pass",             "Username and password do not match" },
                { "",                           FrameworkConfig.PASSWORD,  "Username is required"              },
                { FrameworkConfig.STANDARD_USER, "",                       "Password is required"              },
                { FrameworkConfig.LOCKED_OUT_USER, FrameworkConfig.PASSWORD, "Sorry, this user has been locked out" },
        };
    }
}
