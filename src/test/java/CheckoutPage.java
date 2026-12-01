import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page object for the three checkout pages:
 * the information form, the overview with the prices, and the "complete" page.
 */
public class CheckoutPage {

    private final Page page;

    // step one: information form
    private final Locator firstNameField;
    private final Locator lastNameField;
    private final Locator postalCodeField;
    private final Locator continueButton;
    private final Locator cancelButton;
    private final Locator errorMessage;

    // step two: overview
    private final Locator subtotalLabel;
    private final Locator taxLabel;
    private final Locator totalLabel;
    private final Locator finishButton;

    // complete page
    private final Locator confirmationHeader;
    private final Locator backHomeButton;

    public CheckoutPage(Page page) {
        this.page = page;
        this.firstNameField = page.locator("#first-name");
        this.lastNameField = page.locator("#last-name");
        this.postalCodeField = page.locator("#postal-code");
        this.continueButton = page.locator("#continue");
        this.cancelButton = page.locator("#cancel");
        this.errorMessage = page.locator("[data-test='error']");
        this.subtotalLabel = page.locator(".summary_subtotal_label");
        this.taxLabel = page.locator(".summary_tax_label");
        this.totalLabel = page.locator(".summary_total_label");
        this.finishButton = page.locator("#finish");
        this.confirmationHeader = page.locator("[data-test='complete-header']");
        this.backHomeButton = page.locator("#back-to-products");
    }

    /** Fills the three fields of the information form. */
    public void fillInformation(String firstName, String lastName, String postalCode) {
        firstNameField.fill(firstName);
        lastNameField.fill(lastName);
        postalCodeField.fill(postalCode);
    }

    /** Clicks Continue. If the form is valid, the overview opens. */
    public void continueToOverview() {
        continueButton.click();
    }

    /** Clicks Cancel on the information form and waits for the cart. */
    public void cancel() {
        cancelButton.click();
        page.waitForURL("**/cart.html");
    }

    /** Clicks Finish on the overview page. */
    public void finish() {
        finishButton.click();
    }

    /** Clicks "Back Home" on the complete page. */
    public void backHome() {
        backHomeButton.click();
        page.waitForURL("**/inventory.html");
    }

    public Locator errorMessage() {
        return errorMessage;
    }

    public Locator subtotalLabel() {
        return subtotalLabel;
    }

    public Locator taxLabel() {
        return taxLabel;
    }

    public Locator totalLabel() {
        return totalLabel;
    }

    public Locator confirmationHeader() {
        return confirmationHeader;
    }
}
