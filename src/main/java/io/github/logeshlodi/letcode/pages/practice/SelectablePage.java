package io.github.logeshlodi.letcode.pages.practice;

import java.util.List;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * letcode.in/selectable: pick several items with Ctrl + click, as in a file manager. The Actions
 * API holds a key down while it clicks. A selected item gets a different style, so the test
 * compares its class with an item that was not clicked. Dec 2026: added with the controls lessons.
 */
public class SelectablePage extends BasePage {

    public SelectablePage(WebDriver driver) {
        super(driver);
    }

    public SelectablePage open() {
        driver.get(PracticePage.SELECTABLE.url());
        visible(item("Selenium"));
        return this;
    }

    private static By item(String name) {
        return By.xpath("//div[@id='container']//div[normalize-space()='" + name + "'][not(*)]");
    }

    /** Clicks the first item, then Ctrl + clicks the others. */
    public SelectablePage selectWithControl(List<String> names) {
        Actions actions = new Actions(driver).click(driver.findElement(item(names.get(0))));
        actions.keyDown(Keys.CONTROL);
        for (String name : names.subList(1, names.size())) {
            actions.click(driver.findElement(item(name)));
        }
        actions.keyUp(Keys.CONTROL).perform();
        return this;
    }

    public String styleOf(String name) {
        return driver.findElement(item(name)).getDomAttribute("class");
    }
}
