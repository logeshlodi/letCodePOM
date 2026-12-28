package io.github.logeshlodi.letcode.pages.practice;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;

/**
 * An autocomplete (type-ahead) box: jQuery UI's demo (jqueryui.com/resources/demos/autocomplete/default.html).
 * Type a few letters, wait for the suggestion list, pick one. Dec 2026: added with the controls lessons (no local copy).
 */
public class AutocompletePage extends BasePage {

    private static final By TAGS = By.id("tags");
    private static final By SUGGESTIONS = By.cssSelector("ul.ui-autocomplete li .ui-menu-item-wrapper");

    public AutocompletePage(WebDriver driver) {
        super(driver);
    }

    public AutocompletePage open() {
        driver.get(PracticePage.AUTOCOMPLETE.url());
        wait.until(ExpectedConditions.visibilityOfElementLocated(TAGS));
        return this;
    }

    /** Types the letters and returns the suggestions that appear. */
    public List<String> typeAndReadSuggestions(String letters) {
        WebElement box = driver.findElement(TAGS);
        box.clear();
        box.sendKeys(letters);
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(SUGGESTIONS))
                .stream().map(WebElement::getText).map(String::trim).toList();
    }

    /** Clicks the suggestion with this text; the box then holds it. */
    public AutocompletePage pick(String suggestion) {
        By item = By.xpath("//ul[contains(@class,'ui-autocomplete')]//div[normalize-space()='" + suggestion + "']");
        click(wait.until(ExpectedConditions.visibilityOfElementLocated(item)));
        return this;
    }

    public String value() {
        return driver.findElement(TAGS).getDomProperty("value");
    }
}
