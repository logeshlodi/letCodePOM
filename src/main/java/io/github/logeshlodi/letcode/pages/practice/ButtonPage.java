package io.github.logeshlodi.letcode.pages.practice;

import java.time.Duration;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * letcode.in/button: navigation, position, size, colour, disabled state, click and hold.
 */
public class ButtonPage extends BasePage {

    private final By home = By.id("home");
    private final By position = By.id("position");
    private final By color = By.id("color");
    private final By property = By.id("property");
    /** Two buttons share this id on the real page; findElements(...).get(n) picks one. */
    private final By sharedId = By.id("isDisabled");

    public ButtonPage(WebDriver driver) {
        super(driver);
    }

    public ButtonPage open() {
        driver.get(PracticePage.BUTTONS.url());
        visible(position);
        return this;
    }

    /** Clicks "Goto Home", then uses the browser's Back button: driver.navigate().back(). */
    public String goHomeAndComeBack() {
        String start = driver.getCurrentUrl();
        click(home);
        wait.until(d -> !start.equals(d.getCurrentUrl()));
        driver.navigate().back();
        wait.until(ExpectedConditions.urlToBe(start));
        visible(position);
        return driver.getCurrentUrl();
    }

    /** Where the button's top-left corner is on the page, in pixels. */
    public Point findLocation() {
        return visible(position).getLocation();
    }

    /** The button's background colour as the browser computes it, for example "rgba(13, 148, 136, 1)". */
    public String buttonColor() {
        return visible(color).getCssValue("background-color");
    }

    public Dimension buttonSize() {
        return visible(property).getSize();
    }

    public boolean isDisabledButtonEnabled() {
        return driver.findElements(sharedId).get(0).isEnabled();
    }

    /**
     * Actions: press the mouse button on an element, hold it, then release. The page changes
     * the label after half a second of holding.
     */
    public String clickAndHold(Duration holdFor) {
        WebElement holdButton = driver.findElements(sharedId).get(1);
        new Actions(driver).clickAndHold(holdButton).pause(holdFor).release().perform();
        WebElement label = holdButton.findElement(By.tagName("h2"));
        wait.until(d -> label.getText().contains("long pressed"));
        return label.getText().trim();
    }
}
