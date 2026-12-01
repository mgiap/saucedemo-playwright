import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Tests for the product list: showing, sorting, adding and removing products,
 * and opening a product's detail page.
 */
class InventoryTest extends BaseTest {

    InventoryPage inventoryPage;

    @BeforeEach
    void loginAsStandardUser() {
        new LoginPage(page).open().login("standard_user", "secret_sauce");
        assertThat(page).hasURL(Pattern.compile(".*inventory.*"));
        inventoryPage = new InventoryPage(page);
    }

    /*
     * INV-01 Product list
     * Then: the shop shows all 6 products
     */
    @Test
    @DisplayName("INV-01: the product page shows all 6 products")
    void showsAllProducts() {
        assertThat(inventoryPage.itemNames()).hasCount(6);
        assertThat(inventoryPage.itemPrices()).hasCount(6);
    }

    /*
     * INV-02 Sorting (data-driven)
     * Each row: sort option and the product that must come first.
     * az = name A to Z, za = name Z to A, lohi = price low to high, hilo = price high to low
     */
    @ParameterizedTest(name = "[{index}] sort ''{0}'' -> first product ''{1}''")
    @CsvSource({
            "az,   Sauce Labs Backpack",
            "za,   Test.allTheThings() T-Shirt (Red)",
            "lohi, Sauce Labs Onesie",
            "hilo, Sauce Labs Fleece Jacket"
    })
    @DisplayName("INV-02: sorting puts the right product first")
    void sortingPutsRightProductFirst(String option, String expectedFirstProduct) {
        inventoryPage.sortBy(option);

        assertThat(inventoryPage.itemNames().first()).hasText(expectedFirstProduct);
    }

    /*
     * INV-03 Add and remove on the product list
     * Given: an empty cart
     * When:  the user adds the backpack and then removes it again
     * Then:  the badge shows 1 after adding and disappears after removing,
     *        and the button switches between "Add to cart" and "Remove"
     */
    @Test
    @DisplayName("INV-03: a product can be added and removed again on the product list")
    void addAndRemoveOnProductList() {
        inventoryPage.addToCart("sauce-labs-backpack");
        assertThat(inventoryPage.cartBadge()).hasText("1");
        assertThat(inventoryPage.removeButton("sauce-labs-backpack")).isVisible();

        inventoryPage.removeFromCart("sauce-labs-backpack");
        assertThat(inventoryPage.cartBadge()).isHidden();
        assertThat(inventoryPage.addButton("sauce-labs-backpack")).isVisible();
    }

    /*
     * INV-04 Several products
     * When: the user adds three different products
     * Then: the badge counts them correctly
     */
    @Test
    @DisplayName("INV-04: the cart badge counts several products")
    void badgeCountsSeveralProducts() {
        inventoryPage.addToCart("sauce-labs-backpack");
        inventoryPage.addToCart("sauce-labs-bike-light");
        inventoryPage.addToCart("sauce-labs-onesie");

        assertThat(inventoryPage.cartBadge()).hasText("3");
    }

    /*
     * INV-05 Product detail page
     * When: the user clicks a product name
     * Then: the detail page shows the same name and price, and "Back to products" works
     */
    @Test
    @DisplayName("INV-05: the detail page shows the product and leads back")
    void productDetailPage() {
        inventoryPage.openProduct("Sauce Labs Backpack");
        ProductDetailPage detailPage = new ProductDetailPage(page);

        assertThat(detailPage.name()).hasText("Sauce Labs Backpack");
        assertThat(detailPage.price()).hasText("$29.99");

        detailPage.backToProducts();
        assertThat(inventoryPage.itemNames()).hasCount(6);
    }

    /*
     * INV-06 Known defect: problem_user sees the same image for every product
     * This test is written the way the shop SHOULD behave. It is disabled because
     * the demo shop has this bug on purpose. It documents the defect instead of
     * letting the pipeline fail every time.
     */
    @Test
    @Disabled("Known defect: problem_user sees the same image for all products")
    @DisplayName("INV-06: every product has its own image (problem_user)")
    void everyProductHasItsOwnImage() {
        page.navigate("https://www.saucedemo.com");
        new LoginPage(page).login("problem_user", "secret_sauce");

        String firstImage = page.locator(".inventory_item_img img").nth(0).getAttribute("src");
        String secondImage = page.locator(".inventory_item_img img").nth(1).getAttribute("src");

        org.junit.jupiter.api.Assertions.assertNotEquals(firstImage, secondImage);
    }
}
