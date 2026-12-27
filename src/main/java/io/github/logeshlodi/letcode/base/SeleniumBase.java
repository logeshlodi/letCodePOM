package io.github.logeshlodi.letcode.base;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.logeshlodi.letcode.config.Config;
import io.github.logeshlodi.letcode.driver.DriverManager;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Wrapper-method style: a test class extends this and calls {@code setUp}, {@code type},
 * {@code click} and so on. Compare it with the Page Object style in {@code io.github.logeshlodi.letcode.pages},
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
    public WebElement element(Locators locatorType, String locatorValue) {
        return wait.withMessage(() -> "Element not found by " + locatorType + " = '" + locatorValue + "'")
                .until(ExpectedConditions.presenceOfElementLocated(locatorType.by(locatorValue)));
    }

    @Override
    public void switchToWindow(int windowIndex) {
        List<String> handles = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(handles.get(windowIndex));
    }

    @Override
    public void selectValue(WebElement webElement, String value) {
        new Select(visible(webElement)).selectByValue(value);
    }

    @Override
    public void selectText(WebElement webElement, String text) {
        new Select(visible(webElement)).selectByVisibleText(text);
    }

    @Override
    public void selectIndex(WebElement webElement, int position) {
        new Select(visible(webElement)).selectByIndex(position);
    }

    @Override
    public void click(WebElement webElement) {
        wait.withMessage("Element is not clickable")
                .until(ExpectedConditions.elementToBeClickable(webElement))
                .click();
    }

    @Override
    public void type(WebElement webElement, String testData) {
        WebElement visibleElement = visible(webElement);
        visibleElement.clear();
        visibleElement.sendKeys(testData);
    }

    @Override
    public void type(WebElement webElement, String testData, Keys keys) {
        WebElement visibleElement = visible(webElement);
        visibleElement.clear();
        visibleElement.sendKeys(testData, keys);
    }

    @Override
    public void appendText(WebElement webElement, String testData) {
        visible(webElement).sendKeys(testData);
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
    public boolean isDisplayed(WebElement webElement) {
        return webElement.isDisplayed();
    }

    private WebElement visible(WebElement webElement) {
        return wait.withMessage("Element is not visible")
                .until(ExpectedConditions.visibilityOf(webElement));
    }
}
