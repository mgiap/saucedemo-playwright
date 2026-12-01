# Saucedemo Test Automation with Playwright

Automated UI tests for the demo web shop https://www.saucedemo.com, written in Java with **Playwright**, **JUnit 5** and **Maven**.

This project tests the same shop as my Selenium project, so the two tools can be compared directly.

## What is tested

### Login (`LoginTest`)

| ID | Test |
|---|---|
| LOGIN-01 | A valid user logs in and reaches the product page |
| LOGIN-02 | Every active test user can log in (data-driven, 5 users) |
| LOGIN-03 | Invalid logins are refused with the right error (data-driven, 9 cases: wrong or unknown credentials, case sensitivity, locked user, empty fields) |
| LOGIN-04 | The error message can be closed |
| LOGIN-05 | The product page cannot be opened without login |
| LOGIN-06 | After logout, the product page is locked again |

### Product list (`InventoryTest`)

| ID | Test |
|---|---|
| INV-01 | All 6 products are shown |
| INV-02 | Sorting by name and price puts the right product first (data-driven, 4 options) |
| INV-03 | A product can be added and removed again on the product list |
| INV-04 | The cart badge counts several products |
| INV-05 | The product detail page shows the right name and price, and leads back |
| INV-06 | Every product has its own image for `problem_user` (**disabled**: documents a known defect of the demo shop) |

### Cart and checkout (`CartCheckoutTest`)

| ID | Test |
|---|---|
| CART-01 | Adding a product puts it in the cart |
| CART-02 | The cart lists every added product |
| CART-03 | A product can be removed inside the cart |
| CART-04 | "Continue shopping" keeps the cart |
| CHK-01 | A user can complete a checkout; the cart is empty afterwards |
| CHK-02 | The checkout form refuses missing first name, last name or postal code (data-driven) |
| CHK-03 | The overview calculates item total, tax and total correctly |
| CHK-04 | Cancel on the checkout form goes back to the cart |

## Design

- **Page Object Model:** `LoginPage`, `InventoryPage`, `ProductDetailPage`, `CartPage` and `CheckoutPage` hold the locators and the actions. The tests contain no locators.
- **`BaseTest`:** shared browser setup and teardown. The browser window is visible locally and runs headless in CI.
- **Data-driven tests** with JUnit 5 `@ParameterizedTest` and `@CsvSource`.
- **Playwright auto-waiting:** actions and assertions wait automatically, so there are no sleeps and no explicit waits in the tests.
- **Stable page changes:** methods that open a new page wait for an element that exists only on that page.
- Every test is described as Given / When / Then.

## Tech

Java 23, Playwright for Java 1.64, JUnit 5, Maven, GitHub Actions

## Run

```
mvn test
```

On the first run, Playwright downloads its browsers automatically.

## CI

GitHub Actions installs the browser and runs all tests on every push and pull request (`.github/workflows/tests.yml`).
