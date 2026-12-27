package io.github.logeshlodi.letcode.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.pages.DashboardPage;
import io.github.logeshlodi.letcode.pages.LoginPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Page Object Model + data-driven testing.
 *
 * <p>Each row of src/test/resources/testdata/login-data.xlsx is one run: username, password, the
 * message the page should show, and whether the login should succeed. The test has no locators
 * and no waits; the page objects own them.
 */
public class LoginDataDrivenTest extends LetCodeBase {

    @BeforeClass(alwaysRun = true)
    public void setData() {
        fileName = "login-data";
    }

    @Test(dataProvider = "data", groups = {"ui", "live"},
            description = "The login page shows the right message for each username and password")
    public void loginTest(String username, String password, String expectedMessage, String outcome) {
        LoginPage loginPage = new LoginPage(driver()).open();
        assertThat(loginPage.isUsernameFieldDisplayed()).as("username field is shown").isTrue();
        assertThat(loginPage.isPasswordFieldDisplayed()).as("password field is shown").isTrue();

        loginPage.enterUserName(username).enterUserPassword(password);

        if ("success".equalsIgnoreCase(outcome)) {
            DashboardPage dashboard = loginPage.clickLogin();
            assertThat(dashboard.getHeading()).isEqualTo("Secure Area");
            assertThat(dashboard.getFlashMessage()).contains(expectedMessage);
        } else {
            String message = loginPage.clickLoginExpectingError().getFlashMessage();
            assertThat(message).contains(expectedMessage);
        }
    }
}
