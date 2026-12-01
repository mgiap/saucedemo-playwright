import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page object for the shopping cart page.
 */
public class CartPage {

    private final Page page;

    private final Locator items;
    private final Locator productName;
    private final Locator checkoutButton;
    private final Locator continueShoppingButton;

    public CartPage(Page page) {
        this.page = page;
        this.items = page.locator(".cart_item");
        this.productName = page.locator("[data-test='inventory-item-name']");
        this.checkoutButton = page.locator("#checkout");
        this.continueShoppingButton = page.locator("#continue-shopping");
    }

    /** Clicks Checkout and waits for the information form. */
    public void startCheckout() {
        checkoutButton.click();
        page.waitForURL("**/checkout-step-one.html");
    }

    /** Goes back to the product list. */
    public void continueShopping() {
        continueShoppingButton.click();
        page.waitForURL("**/inventory.html");
    }

    /** Removes one product from inside the cart. */
    public void removeItem(String productSlug) {
        page.locator("[data-test='remove-" + productSlug + "']").click();
    }

    /** All rows in the cart (use with hasCount). */
    public Locator items() {
        return items;
    }

    /** Product names in the cart. With one product it is exactly one element. */
    public Locator productName() {
        return productName;
    }
}
