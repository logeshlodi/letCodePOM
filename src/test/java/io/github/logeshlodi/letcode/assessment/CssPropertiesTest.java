package io.github.logeshlodi.letcode.assessment;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.base.Locators;
import io.github.logeshlodi.letcode.base.SeleniumBase;
import org.openqa.selenium.WebElement;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/**
 * Attribute, property and CSS value: three things that look alike and are not.
 *
 * <p>Formerly Transform.java, a main() method against saucedemo.com with no assertions and no
 * driver.quit(), so every run left a browser open. It is now a TestNG test with assertions.
 *
 * <p>Changed so it runs on real sites, and why: this test used to run only on a local page made
 * for it, so no run ever checked it against a real site. It now runs live like every other browser
 * test (TestNG group "live"), on two pages, each mirrored locally for the offline build:
 * <ul>
 *   <li>The saucedemo.com login button, the element the original program read. saucedemo's new
 *       design no longer sets {@code text-transform: uppercase} on it, so the CSS check reads its
 *       {@code cursor} style instead: still a value that only the stylesheet knows.</li>
 *   <li>The checkboxes on Selenium's own test page, www.selenium.dev/selenium/web/formPage.html.
 *       saucedemo has no checkbox, and the-internet's checkbox page now copies every click into
 *       the {@code checked} attribute with a script, which would hide the very difference this
 *       lesson shows. Selenium's page is plain HTML.</li>
 * </ul>
 */
public class CssPropertiesTest extends SeleniumBase {

    @AfterMethod(alwaysRun = true)
    void cleanUp() {
        quit();
    }

    @Test(groups = {"ui", "live"}, description = "getDomAttribute, getText and getCssValue on the saucedemo login button")
    void readAttributeTextAndCss() {
        setUp(PracticePage.CSS_PROPERTIES.url());
        WebElement button = element(Locators.id, "login-button");

        assertThat(button.getDomAttribute("value")).as("value written in the HTML").isEqualTo("Login");
        assertThat(button.getText()).as("an <input> has no text: what it shows is its value attribute").isEmpty();
        assertThat(button.getDomAttribute("data-test")).as("data-test attribute").isEqualTo("login-button");
        assertThat(button.getCssValue("cursor")).as("only the stylesheet turns the pointer into a hand").isEqualTo("pointer");
    }

    @Test(groups = {"ui", "live"}, description = "getDomAttribute versus getDomProperty on a checkbox")
    void attributeStaysPropertyChanges() {
        setUp(PracticePage.CHECKBOX_PROPERTIES.url());

        WebElement checky = element(Locators.id, "checky");
        assertThat(checky.getDomAttribute("checked")).as("not checked in the HTML").isNull();
        assertThat(checky.getDomProperty("checked")).as("not checked yet").isEqualTo("false");
        checky.click();
        assertThat(checky.getDomProperty("checked")).as("the live property changes on click").isEqualTo("true");
        assertThat(checky.getDomAttribute("checked")).as("the attribute is still what the HTML says").isNull();

        WebElement checked = element(Locators.id, "checkedchecky");
        assertThat(checked.getDomAttribute("checked")).as("checked in the HTML").isNotNull();
        checked.click();
        assertThat(checked.getDomProperty("checked")).as("unticked by the click").isEqualTo("false");
    }
}
