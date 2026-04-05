# SauceDemo Automation Framework

A **production-grade Selenium + TestNG automation framework** for [saucedemo.com](https://www.saucedemo.com), built to portfolio-quality standards by applying senior automation engineering principles.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Architecture & Design Patterns](#2-architecture--design-patterns)
3. [Project Structure](#3-project-structure)
4. [Technology Stack](#4-technology-stack)
5. [Prerequisites](#5-prerequisites)
6. [Setup & Installation](#6-setup--installation)
7. [Running the Tests](#7-running-the-tests)
8. [Test Coverage](#8-test-coverage)
9. [Reports & Logs](#9-reports--logs)
10. [Configuration Reference](#10-configuration-reference)
11. [What Was Fixed & Enhanced](#11-what-was-fixed--enhanced)
12. [Extending the Framework](#12-extending-the-framework)

---

## 1. Project Overview

This suite covers the core user journeys on SauceDemo:

| Journey       | Scenarios                                                      |
|---------------|----------------------------------------------------------------|
| **Login**     | Valid login, invalid credentials (data-driven), locked-out user |
| **Inventory** | Page loads, empty cart state, add items, badge increments      |
| **Cart**      | Item names & prices, item count, proceed to checkout           |
| **Checkout**  | Full E2E flow (data-driven), order summary, validation errors  |
| **Logout**    | Menu opens, logout redirects, session is invalidated           |

---

## 2. Architecture & Design Patterns

### Page Object Model (POM)
Every UI screen has a dedicated class under `pages/`. Test classes interact **only** with page objects – never with `WebDriver` or locators directly.

```
Test Class  →  Page Object  →  WebDriver
```

Each page method returns either `this` (for chaining) or the **next logical page object** (for navigation), making tests read like plain English:

```java
new LoginPage(driver)
    .login(STANDARD_USER, PASSWORD)   // → InventoryPage
    .addBackpackAndBikeLight()
    .goToCart()                        // → CartPage
    .assertItemInCart("Sauce Labs Backpack", "$29.99");
```

### Base Classes
- **`BasePage`** – parent of all page objects; initialises `PageFactory`, wraps common wait/click/type helpers.
- **`BaseTest`** – parent of all test classes; owns the `@BeforeMethod` / `@AfterMethod` lifecycle (browser launch + quit).

### Factory Pattern – `DriverFactory`
Browser creation is completely decoupled from tests. Switching browsers requires only a single CLI flag.

### Fluent / Method-Chaining API
All page action methods return `this`, enabling readable, pipeline-style test steps without intermediate variables.

### Data-Driven Testing – TestNG `@DataProvider`
Test data is isolated in `data/` classes. Adding a new credential or checkout detail only requires editing one place.

### Listener Pattern – `TestListener`
A single `ITestListener` handles:
- Creating ExtentReport entries per test
- Attaching failure screenshots automatically
- Flushing the report after the suite

### Thread Safety
`DriverFactory` returns a new driver per call, and `BaseTest` stores it in a `ThreadLocal`. `ExtentReportManager` uses a `ThreadLocal<ExtentTest>`. The suite is safe for parallel execution.

---

## 3. Project Structure

```
saucedemo-automation/
│
├── pom.xml                                  # Maven build + dependency management
│
├── src/
│   ├── main/java/com/saucedemo/
│   │   ├── config/
│   │   │   └── FrameworkConfig.java         # URLs, credentials, timeouts (one place)
│   │   └── utils/
│   │       ├── DriverFactory.java           # Browser creation (Chrome/Firefox/Edge)
│   │       ├── WaitUtils.java               # Explicit wait helpers
│   │       ├── ScreenshotUtils.java         # PNG capture on failure
│   │       └── ExtentReportManager.java     # Thread-safe HTML report singleton
│   │
│   └── test/java/com/saucedemo/
│       ├── base/
│       │   └── BaseTest.java                # @BeforeMethod / @AfterMethod lifecycle
│       ├── pages/
│       │   ├── BasePage.java                # PageFactory init + shared helpers
│       │   ├── LoginPage.java
│       │   ├── InventoryPage.java
│       │   ├── CartPage.java
│       │   ├── CheckoutPage.java
│       │   └── LogoutPage.java
│       ├── tests/
│       │   ├── LoginTest.java
│       │   ├── InventoryTest.java
│       │   ├── CartTest.java
│       │   ├── CheckoutTest.java
│       │   └── LogoutTest.java
│       ├── data/
│       │   ├── LoginTestData.java           # @DataProvider for login scenarios
│       │   └── CheckoutTestData.java        # @DataProvider for checkout scenarios
│       └── listeners/
│           └── TestListener.java            # ITestListener: reports + screenshots
│
└── src/test/resources/
    ├── testng.xml                           # Suite definition (smoke + regression)
    └── logback-test.xml                     # Console + rolling file logging
```

---

## 4. Technology Stack

| Component          | Library / Tool                        | Version  |
|--------------------|---------------------------------------|----------|
| Language           | Java                                  | 17       |
| Build tool         | Apache Maven                          | 3.x      |
| Browser automation | Selenium WebDriver                    | 4.18.1   |
| Driver management  | WebDriverManager (bonigarcia)         | 5.7.0    |
| Test framework     | TestNG                                | 7.10.2   |
| HTML reports       | ExtentReports (Spark reporter)        | 5.1.1    |
| Logging            | SLF4J + Logback                       | latest   |
| Target application | [saucedemo.com](https://www.saucedemo.com) | –   |

---

## 5. Prerequisites

| Requirement | Minimum version |
|-------------|----------------|
| JDK         | 17             |
| Maven       | 3.8            |
| Chrome / Firefox / Edge | any recent version |
| Internet access | Required (WebDriverManager downloads drivers) |

> **No manual driver download required.** WebDriverManager automatically detects your installed browser version and downloads the matching driver at runtime.

---

## 6. Setup & Installation

```bash
# 1. Clone the repository
git clone <repo-url>
cd saucedemo-automation

# 2. Verify Java and Maven
java -version   # must be 17+
mvn -version

# 3. Compile and download dependencies
mvn compile
```

That's it – no environment variables, no manual driver paths.

---

## 7. Running the Tests

### Run the full suite (Chrome, headed)
```bash
mvn test
```

### Run headless (ideal for CI)
```bash
mvn test -Dheadless=true
```

### Choose a different browser
```bash
mvn test -Dbrowser=firefox
mvn test -Dbrowser=edge
```

### Combine options
```bash
mvn test -Dbrowser=chrome -Dheadless=true
```

### Run only the smoke group
The `testng.xml` `Smoke Tests` test element filters on the `smoke` group. To run only smoke tests, point Surefire at a smoke-only XML or temporarily comment out the Regression block. Alternatively, use the TestNG group filter:
```bash
mvn test -Dgroups=smoke
```

---

## 8. Test Coverage

### LoginTest
| Test Method | Description |
|---|---|
| `loginWithValidCredentials` | Data-driven: standard_user logs in and inventory loads |
| `loginRedirectsToInventory` | URL is `/inventory.html` after login |
| `loginWithInvalidCredentialsShowsError` | Data-driven: empty fields, wrong pass, locked-out user all show correct errors |
| `loginPageHasNoInitialError` | No error banner on first page load |

### InventoryTest
| Test Method | Description |
|---|---|
| `inventoryPageLoadsAfterLogin` | Items present on inventory page |
| `cartIsInitiallyEmpty` | Cart badge absent before adding anything |
| `addTwoItemsUpdatesCartBadge` | Badge shows "2" after adding backpack + bike light |
| `cartBadgeIncrementsPerItem` | Badge increments correctly per individual add |

### CartTest
| Test Method | Description |
|---|---|
| `cartPageUrlIsCorrect` | URL equals `/cart.html` |
| `cartContainsBackpack` | Backpack present with price $29.99 |
| `cartContainsBikeLight` | Bike Light present with price $9.99 |
| `cartShowsCorrectItemCount` | Exactly 2 line items displayed |
| `proceedToCheckoutNavigatesToStepOne` | Checkout button lands on step-one URL |

### CheckoutTest
| Test Method | Description |
|---|---|
| `fullCheckoutFlowCompletesSuccessfully` | Data-driven E2E: fill details → overview → finish → "Thank you" |
| `checkoutOverviewShowsBothItems` | Both products appear in step-two overview |
| `checkoutSubtotalIsCorrect` | Subtotal label contains "39.98" |
| `checkoutStepOneValidatesRequiredFields` | Data-driven: empty first/last/zip each show correct error |

### LogoutTest
| Test Method | Description |
|---|---|
| `logoutReturnsToLoginPage` | URL is `/` and login button visible after logout |
| `logoutInvalidatesSession` | Direct navigation to inventory after logout redirects to login |
| `menuOpensWithLogoutLink` | Hamburger menu opens and logout link is visible |

---

## 9. Reports & Logs

After a test run:

| Output | Location |
|--------|----------|
| **HTML Report** | `test-output/extent-reports/TestReport.html` |
| **Screenshots** (failures) | `test-output/screenshots/<TestName>_<timestamp>.png` |
| **Log file** | `test-output/logs/automation.log` |
| **TestNG default report** | `test-output/index.html` |

Open `TestReport.html` in any browser for a full run summary with PASS/FAIL/SKIP counts, timing, system info, and embedded screenshots.

---

## 10. Configuration Reference

All configuration lives in `FrameworkConfig.java`. The key values:

| Property | Default | Override |
|----------|---------|---------|
| Browser | `chrome` | `-Dbrowser=firefox` |
| Headless | `false` | `-Dheadless=true` |
| Explicit wait | 10 s | Edit `FrameworkConfig.EXPLICIT_WAIT_SEC` |
| Page load timeout | 30 s | Edit `FrameworkConfig.PAGE_LOAD_SEC` |
| Base URL | `https://www.saucedemo.com` | Edit `FrameworkConfig.BASE_URL` |

---

## 11. What Was Fixed & Enhanced

The original project had the following issues, all of which have been resolved:

| # | Original Issue | Fix Applied |
|---|---------------|-------------|
| 1 | Hardcoded driver path (`C:\Users\Keo\Downloads\...`) | **WebDriverManager** – zero-config, cross-platform |
| 2 | All tests used `EdgeDriver` only | **DriverFactory** supports Chrome, Firefox, Edge via `-Dbrowser` |
| 3 | No base test class – driver setup copy-pasted in every test | **`BaseTest`** centralises browser lifecycle |
| 4 | No login step before Cart / Inventory / Checkout / Logout tests | All tests have a `@BeforeMethod` that logs in first |
| 5 | `CartPage` stored `EdgeDriver` field but received `WebDriver` – NPE at runtime | Fixed field type, constructor, and all usages |
| 6 | `InventoryPage.assertCartIsEmpty()` asserted `isDisplayed()` is `false` on a container that always exists | Now asserts the **badge** (which only renders when count > 0) is absent |
| 7 | `CheckoutPage.assertCheckoutComplete()` called `isDisplayed()` without asserting the result | Replaced with a proper `Assert.assertEquals` on the header text |
| 8 | `CheckoutPage.verifyItemsInCheckout()` only found the **first** element, not a specific item | List-based search: finds by name then verifies the paired price |
| 9 | `CheckoutTest` called `verifyItemsInCheckout` without ever filling in personal details | Full flow: fill → continue → overview → finish |
| 10 | `CartTest.cartItemsTest` tried to verify items without logging in or adding them | Proper `@BeforeMethod` does login + add items + navigate to cart |
| 11 | Implicit wait only – timing issues on slow pages | **`WaitUtils`** explicit waits throughout; implicit wait set to 0 |
| 12 | No `testng.xml` – tests ran in undefined order | Full suite XML with smoke + regression groups |
| 13 | No test data separation | **`@DataProvider`** classes in `data/` package |
| 14 | No logging | **SLF4J + Logback** – console + rolling file |
| 15 | No failure screenshots | **`ScreenshotUtils`** + **`TestListener`** auto-capture |
| 16 | No HTML report | **ExtentReports** with dark theme, system info, screenshot embedding |
| 17 | Java compiler source set to `25` (non-existent) | Set to `17` (LTS) |
| 18 | Inconsistent use of `WebDriver` vs `EdgeDriver` types | All page objects use `WebDriver` interface |
| 19 | Test classes in root package, pages in a relative `pages/` sub-folder | Proper `com.saucedemo.tests` and `com.saucedemo.pages` packaging |
| 20 | No assertions on login success | Login page returns `InventoryPage`; inventory loaded assertion added |

---

## 12. Extending the Framework

### Add a new page
1. Create `src/test/java/com/saucedemo/pages/YourPage.java` extending `BasePage`.
2. Use `By` locators as `private static final` constants.
3. Return `this` from action methods (chaining) or the next page from navigation methods.

### Add a new test class
1. Create `src/test/java/com/saucedemo/tests/YourTest.java` extending `BaseTest`.
2. Add a `@BeforeMethod(dependsOnMethods = "setUp")` for any pre-conditions (e.g. login).
3. Register the class in `testng.xml`.

### Add a new browser
Extend the `switch` block in `DriverFactory.createDriver()` with the new browser case and its options.

### Run in CI (e.g. GitHub Actions)
```yaml
- name: Run tests
  run: mvn test -Dheadless=true -Dbrowser=chrome
```
Artifact the `test-output/` directory to preserve reports and screenshots.
