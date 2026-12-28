package io.github.logeshlodi.letcode.pages.practice;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * letcode.in/slider: a range input from 1 to 50 sets a word limit; "Get Countries" then lists
 * that many countries. A slider has no text to type: Home goes to the minimum, each Arrow Right
 * adds one. Dec 2026: added with the controls lessons.
 */
public class SliderPage extends BasePage {

    private final By slider = By.id("generate");
    private final By limit = By.xpath("//h1[starts-with(normalize-space(),'Word limit')]");
    private final By getCountries = By.xpath("//button[normalize-space()='Get Countries']");
    private final By countries = By.xpath("(//button[normalize-space()='Get Countries']/following::p[normalize-space()][not(ancestor::footer)])[1]");

    public SliderPage(WebDriver driver) {
        super(driver);
    }

    public SliderPage open() {
        driver.get(PracticePage.SLIDER.url());
        visible(slider);
        return this;
    }

    public SliderPage setTo(int value) {
        WebElement range = visible(slider);
        range.sendKeys(Keys.HOME);
        for (int i = 1; i < value; i++) {
            range.sendKeys(Keys.ARROW_RIGHT);
        }
        return this;
    }

    public String sliderValue() {
        return driver.findElement(slider).getDomProperty("value");
    }

    /** "Word limit : 10". */
    public String limitShown() {
        return text(limit);
    }

    /** Presses "Get Countries" and returns the text that appears. */
    public String getCountries() {
        click(getCountries);
        return text(countries);
    }
}
