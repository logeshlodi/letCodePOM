package org.letcode.seleniumBase;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.letcode.config.Config;
import org.letcode.driver.DriverManager;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Wrapper-method style: a test class extends this and calls {@code setUp}, {@code type},
 * {@code click} and so on. Compare it with the Page Object style in {@code org.letcode.pages},
 * where each page gets its own class.
 *
 * <p>Changes from the original version, and why:
 * <ul>
 *   <li>Explicit waits only. The old code set a 10-second implicit wait and also used
 *       WebDriverWait; Selenium's documentation warns that mixing the two gives unpredictable
 *       wait times.</li>
 *   <li>{@code element()} waits for the element and throws a clear error instead of printing
 *       a message and returning {@code null}, which used to surface later as a
 *       NullPointerException far from the real problem.</li>
 *   <li>The driver comes from {@link DriverManager}, so tests can run in parallel safely.</li>
 * </ul>
 */
public class SeleniumBase implements SeleniumAPI {

    private static final Logger LOG = LogManager.getLogger(SeleniumBase.class);

    protected WebDriver driver;
    protected WebDriverWait wait;

    @Override
    public void setUp(String url) {
        setUp(Config.browser(), url);
    }

    @Override
    public void setUp(Browser browserName, String url) {
        driver = DriverManager.start(browserName);
        wait = new WebDriverWait(driver, Config.explicitWait());
        LOG.info("Opening {}", url);
        driver.get(url);
    }

    @Override
    public void close() {
        driver.close();
    }

    @Override
    public void quit() {
        DriverManager.quit();
    }

    @Override
    public WebElement element(Locators type, String value) {
        return wait.withMessage(() -> "Element not found by " + type + " = '" + value + "'")
                .until(ExpectedConditions.presenceOfElementLocated(type.by(value)));
    }

    @Override
    public void switchToWindow(int i) {
        List<String> handles = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(handles.get(i));
    }

    @Override
    public void selectValue(WebElement ele, String value) {
        new Select(visible(ele)).selectByValue(value);
    }

    @Override
    public void selectText(WebElement ele, String text) {
        new Select(visible(ele)).selectByVisibleText(text);
    }

    @Override
    public void selectIndex(WebElement ele, int position) {
        new Select(visible(ele)).selectByIndex(position);
    }

    @Override
    public void click(WebElement ele) {
        wait.withMessage("Element is not clickable")
                .until(ExpectedConditions.elementToBeClickable(ele))
                .click();
    }

    @Override
    public void type(WebElement ele, String testData) {
        WebElement element = visible(ele);
        element.clear();
        element.sendKeys(testData);
    }

    @Override
    public void type(WebElement ele, String testData, Keys keys) {
        WebElement element = visible(ele);
        element.clear();
        element.sendKeys(testData, keys);
    }

    @Override
    public void appendText(WebElement ele, String testData) {
        visible(ele).sendKeys(testData);
    }

    @Override
    public String getTitle() {
        return driver.getTitle();
    }

    @Override
    public String getURL() {
        return driver.getCurrentUrl();
    }

    @Override
    public boolean isDisplayed(WebElement ele) {
        return ele.isDisplayed();
    }

    private WebElement visible(WebElement ele) {
        return wait.withMessage("Element is not visible")
                .until(ExpectedConditions.visibilityOf(ele));
    }
}
