package io.github.logeshlodi.letcode.pages;

import io.github.logeshlodi.letcode.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * What every page object shares: the driver, one explicit wait, and small safe helpers.
 *
 * <p>Page Object Model in one sentence: each page (or reusable part of a page) is a class that
 * keeps its locators private and offers methods named after what a user does there, such as
 * {@code login(user, password)}. Tests then read like the business flow, and when the page
 * changes only its page class has to change.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.explicitWait());
    }

    protected final WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected final void type(By locator, String text) {
        WebElement field = visible(locator);
        field.clear();
        field.sendKeys(text);
    }

    /**
     * Waits until the element is clickable, scrolls it to the middle of the window, then clicks.
     * Scrolling to the middle keeps it clear of sticky headers and of advert bars pinned to the top
     * or bottom of the window, which would otherwise receive the click
     * (ElementClickInterceptedException).
     */
    protected final void click(By locator) {
        click(wait.until(ExpectedConditions.elementToBeClickable(locator)));
    }

    /** Same as {@link #click(By)} for an element already found, for example a cell inside a row. */
    protected final void click(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    protected final String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected final boolean isDisplayed(By locator) {
        return !driver.findElements(locator).isEmpty() && driver.findElement(locator).isDisplayed();
    }

    /**
     * Clicks through JavaScript. Use it only when a real click is blocked by something the test
     * does not care about, such as an advert or a sticky footer over the button. A JavaScript click
     * skips the browser's own checks (visible, enabled, not covered), so it can hide real bugs.
     */
    protected final void jsClick(By locator) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", element);
    }
}
