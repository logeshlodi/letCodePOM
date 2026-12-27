package io.github.logeshlodi.letcode.assessment;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.base.Locators;
import io.github.logeshlodi.letcode.base.SeleniumBase;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Basics on letcode.in/edit (or its local copy): type, append and press TAB, read a value,
 * clear a field, and check disabled and read-only fields.
 *
 * <p>This replaces GoogleTest, which typed into google.com. Google now answers automated
 * browsers with bot checks, so that test could not pass any more. The letcode Edit page is
 * built for exactly these exercises.
 */
public class EditFieldTest extends SeleniumBase {

    @BeforeMethod(alwaysRun = true)
    void launch() {
        setUp(PracticePage.EDIT.url());
    }

    @AfterMethod(alwaysRun = true)
    void cleanUp() {
        quit();
    }

    @Test(groups = {"ui", "live"}, description = "Type into an empty field")
    void typeFullName() {
        WebElement fullName = element(Locators.id, "fullName");
        type(fullName, "Logesh V");
        assertThat(fullName.getDomProperty("value")).isEqualTo("Logesh V");
    }

    @Test(groups = {"ui", "live"}, description = "Append text and leave the field with TAB")
    void appendAndTab() {
        WebElement join = element(Locators.id, "join");
        appendText(join, " at automation");
        join.sendKeys(Keys.TAB);
        assertThat(join.getDomProperty("value")).endsWith(" at automation");
    }

    @Test(groups = {"ui", "live"}, description = "Read what is already in a field")
    void readValue() {
        // getDomProperty("value") reads what is in the box now; getDomAttribute("value") reads the
        // value written in the HTML. getAttribute() mixed the two and is deprecated in Selenium 4.27+.
        assertThat(element(Locators.id, "getMe").getDomProperty("value")).isEqualTo("ortonikc");
    }

    @Test(groups = {"ui", "live"}, description = "Clear a field")
    void clearField() {
        WebElement clearMe = element(Locators.id, "clearMe");
        clearMe.clear();
        assertThat(clearMe.getDomProperty("value")).isEmpty();
    }

    @Test(groups = {"ui", "live"}, description = "Disabled and read-only fields")
    void disabledAndReadOnly() {
        assertThat(element(Locators.id, "noEdit").isEnabled()).as("disabled field").isFalse();
        assertThat(element(Locators.id, "dontwrite").getDomAttribute("readonly")).as("read-only field").isNotNull();
    }
}
