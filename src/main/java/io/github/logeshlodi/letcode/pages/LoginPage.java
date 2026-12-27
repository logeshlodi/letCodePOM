package io.github.logeshlodi.letcode.pages;

import io.github.logeshlodi.letcode.config.PracticePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Login page: the-internet.herokuapp.com/login, or its local copy practice-site/login.html.
 *
 * <p>The original version targeted phptravels.net, which now blocks automated browsers.
 * the-internet is maintained by the Selenium community (Elemental Selenium and Sauce Labs) for
 * exactly this kind of practice.
 *
 * <p>Design notes:
 * <ul>
 *   <li>Locators are private {@code By} fields: tests cannot reach into the page.</li>
 *   <li>Fluent API: methods that stay on the page return {@code this}, so steps chain.</li>
 *   <li>Methods that move to another page return that page object, so the flow is typed.</li>
 * </ul>
 */
public class LoginPage extends BasePage {

    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By loginButton = By.cssSelector("button[type='submit']");
    private final By flash = By.id("flash");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the login page for the current environment (local copy or live site). */
    public LoginPage open() {
        driver.get(PracticePage.LOGIN.url());
        visible(username);
        return this;
    }

    /** Waits until the login form is on screen, for a page reached by navigation rather than open(). */
    public LoginPage waitUntilLoaded() {
        visible(username);
        return this;
    }

    public boolean isUsernameFieldDisplayed() {
        return isDisplayed(username);
    }

    public boolean isPasswordFieldDisplayed() {
        return isDisplayed(password);
    }

    public LoginPage enterUserName(String user) {
        type(username, user);
        return this;
    }

    public LoginPage enterUserPassword(String pass) {
        type(password, pass);
        return this;
    }

    /** Clicks Login when the details are right: the next page is the secure area. */
    public DashboardPage clickLogin() {
        click(loginButton);
        return new DashboardPage(driver);
    }

    /** Clicks Login when the details are wrong: the browser stays here and shows an error. */
    public LoginPage clickLoginExpectingError() {
        click(loginButton);
        visible(flash);
        return this;
    }

    /** The message in the coloured banner, without the close button's "×". */
    public String getFlashMessage() {
        return text(flash).replace("×", "").trim();
    }

    /** The whole successful login in one step, for tests that are about what comes after it. */
    public DashboardPage login(String user, String pass) {
        return enterUserName(user).enterUserPassword(pass).clickLogin();
    }
}
