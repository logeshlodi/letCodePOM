package io.github.logeshlodi.letcode.pages.practice;

import java.time.Duration;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;

/**
 * letcode.in/waits: the alert appears 4.5 seconds after the click.
 *
 * <p>Thread.sleep(5000) would "work" and waste time on every run, and break the day the page
 * takes 6 seconds. An explicit wait polls until the condition is true, then continues at once.
 */
public class WaitsPage extends BasePage {

    private final By trigger = By.id("accept");

    public WaitsPage(WebDriver driver) {
        super(driver);
    }

    public WaitsPage open() {
        driver.get(PracticePage.WAITS.url());
        visible(trigger);
        return this;
    }

    public WaitsPage clickForDelayedAlert() {
        click(trigger);
        return this;
    }

    /** WebDriverWait (the usual choice): waits up to the configured timeout for the alert. */
    public String acceptAlertWithExplicitWait() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }

    /**
     * FluentWait: the general form of WebDriverWait, with your own timeout, polling interval and
     * exceptions to ignore while polling.
     */
    public String acceptAlertWithFluentWait(Duration timeout, Duration pollEvery) {
        Alert alert = new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(pollEvery)
                .withMessage("the delayed alert did not appear")
                .until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }
}
