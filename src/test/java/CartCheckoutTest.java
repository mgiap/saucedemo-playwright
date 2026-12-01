import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Tests for the cart and the checkout.
 * Before each test the user is logged in and on the product page.
 */
class CartCheckoutTest extends BaseTest {

    InventoryPage inventoryPage;
    CartPage cartPage;
    CheckoutPage checkoutPage;

    @BeforeEach
    void loginAndCreatePages() {
        new LoginPage(page).open().login("standard_user", "secret_sauce");
        assertThat(page).hasURL(Pattern.compile(".*inventory.*"));

        inventoryPage = new InventoryPage(page);
        cartPage = new CartPage(page);
        checkoutPage = new CheckoutPage(page);
    }

    /** Puts the backpack in the cart and goes to the information form. */
    private void goToCheckoutWithBackpack() {
        inventoryPage.addBackpack();
        inventoryPage.openCart();
        cartPage.startCheckout();
    }

    /*
     * CART-01 Add to cart
     * Given: a logged-in user on the product page
     * When:  the user adds the Sauce Labs Backpack to the cart
     * Then:  the cart badge shows 1, and the cart contains the Backpack
     */
    @Test
    @DisplayName("CART-01: adding a product puts it in the cart")
    void addToCart() {
        inventoryPage.addBackpack();
        assertThat(inventoryPage.cartBadge()).hasText("1");

        inventoryPage.openCart();
        assertThat(cartPage.productName()).hasText("Sauce Labs Backpack");
    }

    /*
     * CART-02 Several products in the cart
     * Then: the cart shows one row per product
     */
    @Test
    @DisplayName("CART-02: the cart lists every added product")
    void cartListsEveryProduct() {
        inventoryPage.addToCart("sauce-labs-backpack");
        inventoryPage.addToCart("sauce-labs-bike-light");
        inventoryPage.openCart();

        assertThat(cartPage.items()).hasCount(2);
    }

    /*
     * CART-03 Remove inside the cart
     * Given: one product in the cart
     * When:  the user removes it on the cart page
     * Then:  the cart is empty and the badge disappears
     */
    @Test
    @DisplayName("CART-03: a product can be removed inside the cart")
    void removeInsideCart() {
        inventoryPage.addBackpack();
        inventoryPage.openCart();

        cartPage.removeItem("sauce-labs-backpack");

        assertThat(cartPage.items()).hasCount(0);
        assertThat(inventoryPage.cartBadge()).isHidden();
    }

    /*
     * CART-04 Continue shopping keeps the cart
     * When:  the user goes back to the product list from the cart
     * Then:  the product is still in the cart (badge still 1)
     */
    @Test
    @DisplayName("CART-04: continue shopping keeps the cart")
    void continueShoppingKeepsCart() {
        inventoryPage.addBackpack();
        inventoryPage.openCart();

        cartPage.continueShopping();

        assertThat(inventoryPage.cartBadge()).hasText("1");
    }

    /*
     * CHK-01 Complete checkout
     * Given: one product in the cart
     * When:  the user fills the form and finishes the order
     * Then:  a thank-you message is shown, the cart is empty,
     *        and "Back Home" leads to the product page
     */
    @Test
    @DisplayName("CHK-01: user can complete a checkout")
    void checkout() {
        goToCheckoutWithBackpack();

        checkoutPage.fillInformation("Nhi", "Do", "65934");
        checkoutPage.continueToOverview();
        checkoutPage.finish();

        assertThat(checkoutPage.confirmationHeader()).containsText("Thank you for your order");
        assertThat(inventoryPage.cartBadge()).isHidden();

        checkoutPage.backHome();
        assertThat(inventoryPage.itemNames()).hasCount(6);
    }

    /*
     * CHK-02 Missing data in the form (data-driven)
     * Each row: first name, last name, postal code, expected error.
     * '' means the field is left empty.
     */
    @ParameterizedTest(name = "[{index}] first=''{0}'', last=''{1}'', zip=''{2}'' -> ''{3}''")
    @CsvSource({
            "'',  Do, 65934, First Name is required",
            "Nhi, '', 65934, Last Name is required",
            "Nhi, Do, '',    Postal Code is required",
            "'',  '', '',    First Name is required"
    })
    @DisplayName("CHK-02: the checkout form refuses missing data")
    void checkoutWithMissingData(String firstName, String lastName, String postalCode, String expectedError) {
        goToCheckoutWithBackpack();

        checkoutPage.fillInformation(firstName, lastName, postalCode);
        checkoutPage.continueToOverview();

        assertThat(checkoutPage.errorMessage()).containsText(expectedError);
        // the user must stay on the form and not reach the overview
        assertThat(page).hasURL(Pattern.compile(".*checkout-step-one.*"));
    }

    /*
     * CHK-03 Prices on the overview
     * Given: the backpack ($29.99) and the bike light ($9.99) in the cart
     * Then:  item total $39.98, tax 8% = $3.20, total $43.18
     */
    @Test
    @DisplayName("CHK-03: the overview calculates item total, tax and total")
    void overviewCalculatesPrices() {
        inventoryPage.addToCart("sauce-labs-backpack");
        inventoryPage.addToCart("sauce-labs-bike-light");
        inventoryPage.openCart();
        cartPage.startCheckout();

        checkoutPage.fillInformation("Nhi", "Do", "65934");
        checkoutPage.continueToOverview();

        assertThat(checkoutPage.subtotalLabel()).containsText("$39.98");
        assertThat(checkoutPage.taxLabel()).containsText("$3.20");
        assertThat(checkoutPage.totalLabel()).containsText("$43.18");
    }

    /*
     * CHK-04 Cancel the checkout
     * When:  the user clicks Cancel on the information form
     * Then:  the cart opens again and the product is still there
     */
    @Test
    @DisplayName("CHK-04: cancel on the form goes back to the cart")
    void cancelCheckout() {
        goToCheckoutWithBackpack();

        checkoutPage.cancel();

        assertThat(cartPage.productName()).hasText("Sauce Labs Backpack");
    }
}
