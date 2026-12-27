package io.github.logeshlodi.letcode.pages.practice;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * letcode.in/alert: the browser's own alert, confirm and prompt boxes, and a "modern" alert
 * that is really an HTML modal.
 *
 * <p>Browser dialogs are not part of the page, so findElement cannot see them:
 * {@code driver.switchTo().alert()} reaches them. An HTML modal is part of the page, so it is
 * handled with normal locators. Telling the two apart is a classic interview question.
 */
public class AlertPage extends BasePage {

    private final By simple = By.id("accept");
    private final By confirm = By.id("confirm");
    private final By prompt = By.id("prompt");
    private final By modern = By.id("modern");
    private final By confirmResult = By.xpath("//div[starts-with(normalize-space(text()[1]),'User selected:')]");
    private final By myName = By.id("myName");
    private final By modalText = By.xpath("//p[starts-with(normalize-space(),'Modern Alert')]");
    private final By modalClose = By.cssSelector("button[aria-label='close']");

    public AlertPage(WebDriver driver) {
        super(driver);
    }

    public AlertPage open() {
        driver.get(PracticePage.ALERTS.url());
        visible(simple);
        return this;
    }

    /** Opens the simple alert, reads its text and presses OK. */
    public String acceptSimpleAlert() {
        click(simple);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.accept();
        return text;
    }

    /** Opens the confirm box, reads its text and presses Cancel. */
    public String dismissConfirm() {
        click(confirm);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String text = alert.getText();
        alert.dismiss();
        return text;
    }

    public String confirmResult() {
        return text(confirmResult);
    }

    /** Types a name into the prompt box and presses OK. */
    public AlertPage answerPrompt(String name) {
        click(prompt);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.sendKeys(name);
        alert.accept();
        return this;
    }

    public String promptResult() {
        return text(myName);
    }

    public String openModernAlert() {
        click(modern);
        return text(modalText);
    }

    /** Closes the modal and returns whether it has gone. */
    public boolean closeModernAlert() {
        click(modalClose);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(modalText));
    }
}
