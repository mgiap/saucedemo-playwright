import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/**
 * Page object for the login page (https://www.saucedemo.com).
 * Holds the locators of the login form and the actions a user can do there.
 */
public class LoginPage {

    private final Page page;

    private final Locator usernameField;
    private final Locator passwordField;
    private final Locator loginButton;
    private final Locator errorMessage;
    private final Locator errorCloseButton;

    public LoginPage(Page page) {
        this.page = page;
        this.usernameField = page.locator("#user-name");
        this.passwordField = page.locator("#password");
        // find the button the way a user sees it: "the button called Login"
        this.loginButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login"));
        this.errorMessage = page.locator("[data-test='error']");
        this.errorCloseButton = page.locator("[data-test='error-button']");
    }

    /** Opens the login page. */
    public LoginPage open() {
        page.navigate("https://www.saucedemo.com");
        return this;
    }

    /** Types the username and password, then clicks Login. */
    public void login(String user, String pass) {
        usernameField.fill(user);
        passwordField.fill(pass);
        loginButton.click();
    }

    /** Closes the red error box with the small X button. */
    public void closeError() {
        errorCloseButton.click();
    }

    public Locator errorMessage() {
        return errorMessage;
    }

    public Locator loginButton() {
        return loginButton;
    }
}
