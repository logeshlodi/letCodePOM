package io.github.logeshlodi.letcode.pages.practice;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** letcode.in/radio: isSelected(), isEnabled() and a deliberate bug to find. */
public class RadioPage extends BasePage {

    private final By rememberMe = By.xpath("//input[@type='checkbox'][following-sibling::span[normalize-space()='Remember me']]");
    private final By terms = By.xpath("//input[@type='checkbox'][following-sibling::span[contains(normalize-space(),'I agree')]]");

    public RadioPage(WebDriver driver) {
        super(driver);
    }

    public RadioPage open() {
        driver.get(PracticePage.RADIO.url());
        visible(By.id("yes"));
        return this;
    }

    /** Clicks the radio button or checkbox with this id. */
    public RadioPage choose(String id) {
        click(By.id(id));
        return this;
    }

    public boolean isSelected(String id) {
        return driver.findElement(By.id(id)).isSelected();
    }

    public boolean isEnabled(String id) {
        return driver.findElement(By.id(id)).isEnabled();
    }

    public boolean isRememberMeChecked() {
        return driver.findElement(rememberMe).isSelected();
    }

    public RadioPage acceptTerms() {
        click(terms);
        return this;
    }

    public boolean areTermsAccepted() {
        return driver.findElement(terms).isSelected();
    }
}
