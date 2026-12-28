package io.github.logeshlodi.letcode.pages.practice;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/**
 * letcode.in/forms: a whole form, with text, e-mail, phone and address fields, two dropdowns,
 * a date, radio buttons and an "I agree" check box, all marked required.
 *
 * <p>The form checks itself in the browser (HTML5 validation: required, type="email", pattern).
 * {@link #isValid()} asks the browser the same question a Submit click would, without sending
 * anything. Dec 2026: added with the controls lessons.
 */
public class FormsPage extends BasePage {

    private final By form = By.cssSelector("form");

    public FormsPage(WebDriver driver) {
        super(driver);
    }

    public FormsPage open() {
        driver.get(PracticePage.FORMS.url());
        visible(By.id("firstname"));
        return this;
    }

    public FormsPage fillName(String first, String last) {
        type(By.id("firstname"), first);
        type(By.id("lasttname"), last);   // the id really is spelled "lasttname" on the page
        return this;
    }

    public FormsPage fillContact(String email, String countryCode, String phone) {
        type(By.id("email"), email);
        new Select(driver.findElement(By.xpath("//label[@id='countrycode']/following-sibling::div//select")))
                .selectByVisibleText(countryCode);
        type(By.id("Phno"), phone);
        return this;
    }

    public FormsPage fillAddress(String line1, String line2, String state, String postalCode, String country) {
        type(By.id("Addl1"), line1);
        type(By.id("Addl2"), line2);
        type(By.id("state"), state);
        type(By.id("postalcode"), postalCode);
        new Select(driver.findElement(By.xpath("//label[@id='country']/following-sibling::div//select")))
                .selectByVisibleText(country);
        return this;
    }

    /** Date of birth as an ISO date (yyyy-MM-dd), set through the field's value. */
    public FormsPage fillDateOfBirth(String isoDate) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                visible(By.id("Date")), isoDate);
        return this;
    }

    /** gender: the radio button id, male, female or trans. */
    public FormsPage chooseGender(String gender) {
        click(By.id(gender));
        return this;
    }

    public FormsPage agreeToTerms() {
        WebElement box = driver.findElement(By.cssSelector("form input[type='checkbox']"));
        if (!box.isSelected()) {
            click(box);
        }
        return this;
    }

    public boolean isGenderSelected(String gender) {
        return driver.findElement(By.id(gender)).isSelected();
    }

    /** The browser's own check of every required field and pattern. */
    public boolean isValid() {
        return Boolean.TRUE.equals(((JavascriptExecutor) driver).executeScript("return arguments[0].checkValidity();",
                driver.findElement(form)));
    }

    /** The browser's message for one field, e.g. for an e-mail without a domain. Empty when it is valid. */
    public String validationMessage(String fieldId) {
        return driver.findElement(By.id(fieldId)).getDomProperty("validationMessage");
    }
}
