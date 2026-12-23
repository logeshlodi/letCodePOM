package assessment;

import static org.assertj.core.api.Assertions.assertThat;

import org.letcode.config.Config;
import org.letcode.config.PracticePage;
import org.letcode.seleniumBase.Locators;
import org.letcode.seleniumBase.SeleniumBase;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The same login as TC001Login, written in the wrapper-method style: locators sit inside the
 * test. Compare the two to see what the Page Object Model buys you once a page is used by many
 * tests.
 *
 * <p>The old version logged in to letcode.in, whose login page no longer exists, and had a real
 * email address and password typed into the code. Credentials now come from Config, so a real
 * secret would arrive through an environment variable and never be committed.
 */
public class Login extends SeleniumBase {

    @BeforeMethod(alwaysRun = true)
    void launch() {
        setUp(PracticePage.LOGIN.url());
    }

    @AfterMethod(alwaysRun = true)
    void cleanUp() {
        quit();
    }

    @Test(groups = {"ui", "live"}, description = "Wrapper-method style login")
    void login() {
        type(element(Locators.id, "username"), Config.get("login.username"));
        type(element(Locators.id, "password"), Config.get("login.password"));
        click(element(Locators.css, "button[type='submit']"));

        // Wait for something that exists only on the next page. Reading the h2 straight away
        // could read the login page's own h2 before the browser has moved on.
        element(Locators.css, "a[href$='logout'], a.logout");
        assertThat(element(Locators.tagName, "h2").getText().trim()).isEqualTo("Secure Area");
    }
}
