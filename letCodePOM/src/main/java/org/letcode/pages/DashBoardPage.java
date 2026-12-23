package org.letcode.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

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
     *
     * <p>It waits for the address to change rather than for the old link to go stale: sites that
     * update the page in place (Turbo, React, morphing) can keep the same element alive, so
     * staleness never comes. The address always changes.
     */
    public LoginPage logout() {
        String secureUrl = driver.getCurrentUrl();
        WebElement link = visible(logoutButton);
        String clicked = link.getDomProperty("outerHTML");
        link.click();
        wait.withMessage(() -> "Still on " + driver.getCurrentUrl() + " after clicking " + clicked)
                .until(d -> !secureUrl.equals(d.getCurrentUrl()));
        return new LoginPage(driver).waitUntilLoaded();
    }
}
