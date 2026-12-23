package assessment;

import static org.assertj.core.api.Assertions.assertThat;

import org.letcode.config.PracticePage;
import org.letcode.seleniumBase.Locators;
import org.letcode.seleniumBase.SeleniumBase;
import org.openqa.selenium.WebElement;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Attribute, property and CSS value: three things that look alike and are not.
 *
 * <p>Formerly Transform.java, a main() method against saucedemo.com with no assertions and no
 * driver.quit(), so every run left a browser open. It is now a TestNG test on a local page.
 */
public class CssPropertiesTest extends SeleniumBase {

    @BeforeMethod(alwaysRun = true)
    void launch() {
        setUp(PracticePage.CSS_PROPERTIES.url());
    }

    @AfterMethod(alwaysRun = true)
    void cleanUp() {
        quit();
    }

    @Test(groups = "ui", description = "getDomAttribute, getDomProperty, getText and getCssValue")
    void readAttributePropertyAndCss() {
        WebElement button = element(Locators.id, "login-button");

        assertThat(button.getDomAttribute("value")).as("value written in the HTML").isEqualTo("Login");
        assertThat(button.getCssValue("text-transform")).as("CSS makes it look upper case").isEqualTo("uppercase");
        assertThat(button.getDomAttribute("data-test")).as("data-test attribute").isEqualTo("login-button");

        WebElement agree = element(Locators.id, "agree");
        assertThat(agree.getDomAttribute("checked")).as("not checked in the HTML").isNull();
        agree.click();
        assertThat(agree.getDomProperty("checked")).as("the live property changes on click").isEqualTo("true");
    }
}
