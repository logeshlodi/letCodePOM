package io.github.logeshlodi.letcode.tests;

import org.assertj.core.api.SoftAssertions;
import io.github.logeshlodi.letcode.config.Config;
import io.github.logeshlodi.letcode.pages.DashboardPage;
import io.github.logeshlodi.letcode.pages.LoginPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/**
 * Fluent page objects and soft assertions.
 *
 * <p>The whole journey (log in, check the secure area, log out, check the login page) reads as
 * one chain because each page method returns the page the user lands on.
 *
 * <p>Soft assertions record every failed check and report them all at the end, so one run shows
 * every broken detail on a page instead of stopping at the first. {@code assertSoftly} calls
 * {@code assertAll()} for you, so it can't be forgotten. (TestNG's own SoftAssert does the same
 * job; TestNG 7.13 deprecates its Assert class in favour of AssertJ, so the project uses AssertJ.)
 *
 * <p>The old version read TC002.xlsx but ignored the data and typed fixed values. The credentials
 * now come from Config, which is how a real suite reads secrets (environment variables in CI).
 */
public class LoginLogoutTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "A user can log in and log out again")
    public void loginAndLogout() {
        DashboardPage dashboard = new LoginPage(driver())
                .open()
                .enterUserName(Config.get("login.username"))
                .enterUserPassword(Config.get("login.password"))
                .clickLogin();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(dashboard.getHeading()).as("heading after login").isEqualTo("Secure Area");
            softly.assertThat(dashboard.getFlashMessage()).as("flash message after login")
                    .contains("You logged into a secure area!");

            LoginPage loginPage = dashboard.logout();
            softly.assertThat(loginPage.getFlashMessage()).as("flash message after logout")
                    .contains("You logged out of the secure area!");
            softly.assertThat(loginPage.isUsernameFieldDisplayed()).as("back on the login page").isTrue();
        });
    }
}
