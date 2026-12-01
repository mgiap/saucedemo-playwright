import com.microsoft.playwright.assertions.PageAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Tests for logging in and out, and for access control.
 * Every test starts on the login page with a fresh browser (see BaseTest).
 */
class LoginTest extends BaseTest {

    private static final String PASSWORD = "secret_sauce";
    private static final Pattern INVENTORY_URL = Pattern.compile(".*inventory.*");

    LoginPage loginPage;

    @BeforeEach
    void openLoginPage() {
        loginPage = new LoginPage(page).open();
    }

    /*
     * LOGIN-01 Valid login
     * Given: an active user with the correct password
     * When:  the user logs in
     * Then:  the product page opens
     */
    @Test
    @DisplayName("LOGIN-01: valid user logs in and reaches the product page")
    void validLogin() {
        loginPage.login("standard_user", PASSWORD);

        assertThat(page).hasURL(INVENTORY_URL);
    }

    /*
     * LOGIN-02 All accepted users can log in
     * The demo shop has several test users. All of them except the locked one
     * should reach the product page. performance_glitch_user is slow on purpose,
     * so we give the check more time than the default 5 seconds.
     */
    @ParameterizedTest(name = "[{index}] {0} can log in")
    @ValueSource(strings = {"standard_user", "problem_user", "performance_glitch_user", "error_user", "visual_user"})
    @DisplayName("LOGIN-02: every active test user can log in")
    void allActiveUsersCanLogIn(String user) {
        loginPage.login(user, PASSWORD);

        assertThat(page).hasURL(INVENTORY_URL, new PageAssertions.HasURLOptions().setTimeout(15_000));
    }

    /*
     * LOGIN-03 Invalid logins (data-driven)
     * Each row is one run: username, password, part of the expected error text.
     * '' means an empty field.
     */
    @ParameterizedTest(name = "[{index}] user=''{0}'', password=''{1}'' -> ''{2}''")
    @CsvSource({
            // wrong or unknown credentials
            "standard_user,   wrong_password, do not match",
            "unknown_user,    secret_sauce,   do not match",
            "admin,           admin,          do not match",
            // username and password are case-sensitive
            "STANDARD_USER,   secret_sauce,   do not match",
            "standard_user,   SECRET_SAUCE,   do not match",
            // a blocked account is refused even with the correct password
            "locked_out_user, secret_sauce,   locked out",
            // empty fields
            "'',              secret_sauce,   Username is required",
            "standard_user,   '',             Password is required",
            "'',              '',             Username is required"
    })
    @DisplayName("LOGIN-03: invalid logins are refused with the right error")
    void invalidLoginShowsError(String user, String pass, String expectedError) {
        loginPage.login(user, pass);

        assertThat(loginPage.errorMessage()).containsText(expectedError);
        // a refused login must never reach the product page
        assertThat(page).not().hasURL(INVENTORY_URL);
    }

    /*
     * LOGIN-04 Closing the error message
     * Given: an error message is shown
     * When:  the user clicks the X on the error
     * Then:  the error disappears
     */
    @Test
    @DisplayName("LOGIN-04: the error message can be closed")
    void errorMessageCanBeClosed() {
        loginPage.login("locked_out_user", PASSWORD);
        assertThat(loginPage.errorMessage()).isVisible();

        loginPage.closeError();

        assertThat(loginPage.errorMessage()).isHidden();
    }

    /*
     * LOGIN-05 Protected page without login
     * Given: the user is not logged in
     * When:  the user opens the product page address directly
     * Then:  the shop sends the user back to login with an error
     */
    @Test
    @DisplayName("LOGIN-05: the product page cannot be opened without login")
    void productPageNeedsLogin() {
        new InventoryPage(page).open();

        assertThat(loginPage.errorMessage()).containsText("You can only access");
        assertThat(loginPage.loginButton()).isVisible();
    }

    /*
     * LOGIN-06 Logout
     * Given: a logged-in user
     * When:  the user logs out through the menu
     * Then:  the login page is shown, and the product page is locked again
     */
    @Test
    @DisplayName("LOGIN-06: after logout the product page is locked again")
    void logoutLocksTheShop() {
        loginPage.login("standard_user", PASSWORD);
        InventoryPage inventoryPage = new InventoryPage(page);
        assertThat(page).hasURL(INVENTORY_URL);

        inventoryPage.logout();
        assertThat(loginPage.loginButton()).isVisible();

        // try to go back to the shop without logging in again
        inventoryPage.open();
        assertThat(loginPage.errorMessage()).containsText("You can only access");
    }
}
