package io.github.logeshlodi.letcode.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * The page after a successful login (the "Secure Area" on the-internet).
 * It was an empty placeholder before; now it holds what a test needs to check the login worked.
 */
public class DashboardPage extends BasePage {

    private final By heading = By.tagName("h2");
    private final By flash = By.id("flash");
    private final By logoutButton = By.cssSelector("a[href$='logout'], a.logout");

    public DashboardPage(WebDriver driver) {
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
     * Waiting for the address to change proves the browser has moved on, and the failure message
     * names the clicked element if it never does.
     */
    public LoginPage logout() {
        String secureUrl = driver.getCurrentUrl();
        WebElement link = visible(logoutButton);
        String clicked = link.getDomProperty("outerHTML");
        click(link);
        wait.withMessage(() -> "Still on " + driver.getCurrentUrl() + " after clicking " + clicked)
                .until(d -> !secureUrl.equals(d.getCurrentUrl()));
        return new LoginPage(driver).waitUntilLoaded();
    }
}
