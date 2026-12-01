import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page object for the detail page of a single product.
 */
public class ProductDetailPage {

    private final Page page;

    private final Locator name;
    private final Locator price;
    private final Locator backButton;

    public ProductDetailPage(Page page) {
        this.page = page;
        this.name = page.locator("[data-test='inventory-item-name']");
        this.price = page.locator("[data-test='inventory-item-price']");
        this.backButton = page.locator("#back-to-products");
    }

    /** Goes back to the product list. */
    public void backToProducts() {
        backButton.click();
        page.waitForURL("**/inventory.html");
    }

    public Locator name() {
        return name;
    }

    public Locator price() {
        return price;
    }
}
