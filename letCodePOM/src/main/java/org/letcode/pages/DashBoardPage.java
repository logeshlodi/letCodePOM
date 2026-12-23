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

    private static boolean isStale(WebElement e) {
        try { e.isDisplayed(); return false; } catch (org.openqa.selenium.StaleElementReferenceException x) { return true; }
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
        try { Thread.sleep(3000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        System.out.println("PROBE after click url=" + driver.getCurrentUrl() + " stale?" + isStale(link)
                + " active=" + ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("return document.activeElement.outerHTML.slice(0,120) + ' | ' + document.readyState + ' | ' + location.href"));
        if (driver.getCurrentUrl().equals(secureUrl)) {
            Object atPoint = ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "var r=arguments[0].getBoundingClientRect(); var e=document.elementFromPoint(r.x+r.width/2, r.y+r.height/2); return (e?e.outerHTML.slice(0,200):'none') + ' rect=' + JSON.stringify(r)", link);
            System.out.println("PROBE element at link centre: " + atPoint);
            link.sendKeys(org.openqa.selenium.Keys.ENTER);
            try { Thread.sleep(3000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            System.out.println("PROBE after ENTER url=" + driver.getCurrentUrl());
        }
        wait.withMessage(() -> "Still on " + driver.getCurrentUrl() + " after clicking " + clicked)
                .until(d -> !secureUrl.equals(d.getCurrentUrl()));
        return new LoginPage(driver).waitUntilLoaded();
    }
}
