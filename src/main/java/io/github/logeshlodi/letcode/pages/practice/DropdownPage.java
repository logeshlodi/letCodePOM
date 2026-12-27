package io.github.logeshlodi.letcode.pages.practice;

import java.util.List;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/**
 * letcode.in/dropdowns: Selenium's {@link Select} helper for single and multiple selects.
 * Select works only on real {@code <select>} elements; custom dropdowns built from divs need clicks.
 */
public class DropdownPage extends BasePage {

    private final By fruits = By.id("fruits");
    private final By heroes = By.id("superheros");
    private final By languages = By.id("lang");
    private final By country = By.id("country");

    public DropdownPage(WebDriver driver) {
        super(driver);
    }

    public DropdownPage open() {
        driver.get(PracticePage.DROPDOWNS.url());
        visible(fruits);
        return this;
    }

    public DropdownPage selectFruitByVisibleText(String fruit) {
        new Select(visible(fruits)).selectByVisibleText(fruit);
        return this;
    }

    public boolean isHeroListMultiple() {
        return new Select(visible(heroes)).isMultiple();
    }

    public DropdownPage selectHeroes(String... names) {
        Select select = new Select(visible(heroes));
        for (String name : names) {
            select.selectByVisibleText(name);
        }
        return this;
    }

    public List<String> selectedHeroes() {
        return texts(new Select(visible(heroes)).getAllSelectedOptions());
    }

    public List<String> allLanguages() {
        return texts(new Select(visible(languages)).getOptions());
    }

    /** Picks the last option, whatever it is, by its position. */
    public DropdownPage selectLastLanguage() {
        Select select = new Select(visible(languages));
        select.selectByIndex(select.getOptions().size() - 1);
        return this;
    }

    public DropdownPage selectCountryByValue(String value) {
        new Select(visible(country)).selectByValue(value);
        return this;
    }

    public String selectedCountry() {
        return new Select(visible(country)).getFirstSelectedOption().getText().trim();
    }

    /** The "You have selected ..." line under the given select (id fruits, superheros or lang). */
    public String messageUnder(String selectId) {
        return text(By.xpath("//select[@id='" + selectId + "']/following::p[1]"));
    }

    private static List<String> texts(List<WebElement> options) {
        return options.stream().map(o -> o.getText().trim()).toList();
    }
}
