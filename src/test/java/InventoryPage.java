import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page object for the product list (inventory page) and the header menu.
 * Products are addressed by their "slug", e.g. "sauce-labs-backpack",
 * which is the last part of their add / remove button id.
 */
public class InventoryPage {

    private final Page page;

    private final Locator itemNames;
    private final Locator itemPrices;
    private final Locator sortDropdown;
    private final Locator cartBadge;
    private final Locator cartLink;
    private final Locator menuButton;
    private final Locator logoutLink;

    public InventoryPage(Page page) {
        this.page = page;
        this.itemNames = page.locator("[data-test='inventory-item-name']");
        this.itemPrices = page.locator("[data-test='inventory-item-price']");
        this.sortDropdown = page.locator("[data-test='product-sort-container']");
        this.cartBadge = page.locator("[data-test='shopping-cart-badge']");
        this.cartLink = page.locator("[data-test='shopping-cart-link']");
        this.menuButton = page.locator("#react-burger-menu-btn");
        this.logoutLink = page.locator("#logout_sidebar_link");
    }

    /** Opens the product list directly (used to check access without login). */
    public void open() {
        page.navigate("https://www.saucedemo.com/inventory.html");
    }

    /** Clicks "Add to cart" for one product, e.g. addToCart("sauce-labs-backpack"). */
    public void addToCart(String productSlug) {
        addButton(productSlug).click();
    }

    /** Shortcut for the product we use most often. */
    public void addBackpack() {
        addToCart("sauce-labs-backpack");
    }

    /** Clicks "Remove" for one product on the product list. */
    public void removeFromCart(String productSlug) {
        removeButton(productSlug).click();
    }

    public Locator addButton(String productSlug) {
        return page.locator("[data-test='add-to-cart-" + productSlug + "']");
    }

    public Locator removeButton(String productSlug) {
        return page.locator("[data-test='remove-" + productSlug + "']");
    }

    /** Chooses a sort order: "az", "za", "lohi" (price low to high) or "hilo". */
    public void sortBy(String option) {
        sortDropdown.selectOption(option);
    }

    /** Opens the detail page of one product by clicking its name. */
    public void openProduct(String productName) {
        itemNames.filter(new Locator.FilterOptions().setHasText(productName)).click();
        // wait for an element that exists ONLY on the detail page.
        // waiting for the URL is not enough: the shop changes the URL first and redraws the page a moment later
        page.locator("#back-to-products").waitFor();
    }

    /** Opens the cart and waits until the cart page is really there. */
    public void openCart() {
        cartLink.click();
        // click() only waits BEFORE the click, so wait for the new page.
        // wait for the Checkout button, which exists ONLY on the cart page.
        // waiting for the URL is not enough: the shop changes the URL first and redraws the page a moment later
        page.locator("#checkout").waitFor();
    }

    /** Logs out through the side menu. */
    public void logout() {
        menuButton.click();
        logoutLink.click();
    }

    public Locator itemNames() {
        return itemNames;
    }

    public Locator itemPrices() {
        return itemPrices;
    }

    public Locator cartBadge() {
        return cartBadge;
    }
}
