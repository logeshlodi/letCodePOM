package io.github.logeshlodi.letcode.pages.practice;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * letcode.in/frame: a form inside a frame, and an email field inside a frame inside that frame.
 *
 * <p>The driver looks at one document at a time. Elements inside an iframe are invisible to it
 * until it switches into that frame; afterwards {@code parentFrame()} goes up one level and
 * {@code defaultContent()} goes back to the top page.
 */
public class FramePage extends BasePage {

    private final By outerFrame = By.id("firstFr");
    private final By firstName = By.name("fname");
    private final By lastName = By.name("lname");
    private final By entered = By.xpath("//p[starts-with(normalize-space(),'You have entered')]");
    private final By innerFrame = By.cssSelector("iframe");
    private final By email = By.name("email");

    public FramePage(WebDriver driver) {
        super(driver);
    }

    public FramePage open() {
        driver.get(PracticePage.FRAMES.url());
        visible(outerFrame);
        return this;
    }

    /** Switches into the outer frame (by locator; by name, index or element also work), fills the names and reads the result. */
    public String enterNames(String first, String last) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(outerFrame));
        type(firstName, first);
        type(lastName, last);
        String result = text(entered);
        driver.switchTo().defaultContent();
        return result;
    }

    /** Goes two frames deep, types the email, comes back up one level, then to the top page. */
    public String enterEmailInInnerFrame(String value) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(outerFrame));
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(innerFrame));
        type(email, value);
        String typed = visible(email).getDomProperty("value");

        driver.switchTo().parentFrame();   // back in the outer frame: its own fields are reachable again
        visible(firstName);
        driver.switchTo().defaultContent(); // back on the top page
        visible(outerFrame);
        return typed;
    }
}
