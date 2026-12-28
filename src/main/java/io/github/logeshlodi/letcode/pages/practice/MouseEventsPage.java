package io.github.logeshlodi.letcode.pages.practice;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;

/**
 * Double-click and right-click (context click) with {@link Actions}, on Test Pages' JavaScript
 * events page (testpages.eviltester.com/pages/interaction/javascript-events/): each button
 * reacts to one kind of event and writes a status under itself.
 * Dec 2026: added with the controls lessons (no local copy).
 */
public class MouseEventsPage extends BasePage {

    public MouseEventsPage(WebDriver driver) {
        super(driver);
    }

    public MouseEventsPage open() {
        driver.get(PracticePage.MOUSE_EVENTS.url());
        wait.until(ExpectedConditions.elementToBeClickable(By.id("ondoubleclick")));
        return this;
    }

    public MouseEventsPage doubleClickButton() {
        new Actions(driver).doubleClick(driver.findElement(By.id("ondoubleclick"))).perform();
        return this;
    }

    public MouseEventsPage rightClickButton() {
        new Actions(driver).contextClick(driver.findElement(By.id("oncontextmenu"))).perform();
        return this;
    }

    public MouseEventsPage hoverButton() {
        new Actions(driver).moveToElement(driver.findElement(By.id("onmouseover"))).perform();
        return this;
    }

    /** The status under a button, e.g. statusOf("ondoubleclick"); empty until its event fired. */
    public String statusOf(String buttonId) {
        By status = By.id(buttonId + "status");
        wait.until(d -> !d.findElement(status).getText().isBlank());
        return driver.findElement(status).getText().trim();
    }
}
