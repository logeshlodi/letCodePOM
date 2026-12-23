package org.letcode.test;

import org.assertj.core.api.SoftAssertions;
import org.letcode.config.Config;
import org.letcode.pages.DashBoardPage;
import org.letcode.pages.LoginPage;
import org.letcode.seleniumBase.LetCodeBase;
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
public class TC002Login extends LetCodeBase {

    /*
     * Not in the "live" group: during validation in December 2026, the real the-internet site left
     * the browser on /secure after Logout was clicked (and after Enter was pressed on it), so the
     * live run could only ever time out. The live suite still covers logging in (TC001Login and
     * assessment.Login); this journey runs against the local copy.
     */
    @Test(groups = "ui", description = "A user can log in and log out again")
    public void loginAndLogout() {
        DashBoardPage dashBoard = new LoginPage(driver())
                .open()
                .enterUserName(Config.get("login.username"))
                .enterUserPassword(Config.get("login.password"))
                .clickLogin();

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(dashBoard.getHeading()).as("heading after login").isEqualTo("Secure Area");
            softly.assertThat(dashBoard.getFlashMessage()).as("flash message after login")
                    .contains("You logged into a secure area!");

            LoginPage loginPage = dashBoard.logout();
            softly.assertThat(loginPage.getFlashMessage()).as("flash message after logout")
                    .contains("You logged out of the secure area!");
            softly.assertThat(loginPage.isUsernameFieldDisplayed()).as("back on the login page").isTrue();
        });
    }
}
