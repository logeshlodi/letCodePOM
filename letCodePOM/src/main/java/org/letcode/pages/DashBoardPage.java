package org.letcode.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The page after a successful login (the "Secure Area" on the-internet).
 * It was an empty placeholder before; now it holds what a test needs to check the login worked.
 */
public class DashBoardPage extends BasePage {

    private final By heading = By.tagName("h2");
    private final By flash = By.id("flash");
    private final By logoutButton = By.cssSelector("a[href$='logout'], a.logout");

    public DashBoardPage(WebDriver driver) {
        super(driver);
        visible(logoutButton); // only on this page, so it proves the login finished
    }

    public String getHeading() {
        return text(heading);
    }

    public String getFlashMessage() {
        return text(flash).replace("×", "").trim();
    }

    /**
     * Logs out and waits until the browser has really left this page. Both pages have a #flash
     * banner, so reading it straight after the click could read this page's old message.
     * Waiting for the clicked link to go stale (removed from the page) proves the page changed.
     */
    public LoginPage logout() {
        WebElement link = visible(logoutButton);
        link.click();
        wait.until(ExpectedConditions.stalenessOf(link));
        return new LoginPage(driver);
    }
}
