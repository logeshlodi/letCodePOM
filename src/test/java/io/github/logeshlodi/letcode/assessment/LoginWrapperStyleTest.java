package io.github.logeshlodi.letcode.assessment;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.config.Config;
import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.base.Locators;
import io.github.logeshlodi.letcode.base.SeleniumBase;
import org.openqa.selenium.Keys;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * The same login as LoginDataDrivenTest, written in the wrapper-method style: locators sit inside the
 * test. Compare the two to see what the Page Object Model buys you once a page is used by many
 * tests.
 *
 * <p>The old version logged in to letcode.in, whose login page no longer exists, and had a real
 * email address and password typed into the code. Credentials now come from Config, so a real
 * secret would arrive through an environment variable and never be committed.
 */
public class LoginWrapperStyleTest extends SeleniumBase {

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

    /**
     * Restored from the old version: GoogleTest typed a search and pressed ENTER in one call
     * ({@code type(element, text, Keys.ENTER)}), and the old Login found its fields by
     * {@code name}. Google now answers automated browsers with bot checks, so the same two ideas
     * run here on the login form: find the fields by {@code name}, and submit the form from the
     * keyboard instead of clicking the button.
     */
    @Test(groups = {"ui", "live"}, description = "Wrapper-method style login submitted with the ENTER key")
    void loginWithEnterKey() {
        type(element(Locators.name, "username"), Config.get("login.username"));
        type(element(Locators.name, "password"), Config.get("login.password"), Keys.ENTER);

        element(Locators.css, "a[href$='logout'], a.logout");
        assertThat(element(Locators.tagName, "h2").getText().trim()).isEqualTo("Secure Area");
    }
}
