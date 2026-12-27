package io.github.logeshlodi.letcode.pages.practice;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * letcode.in/window: one button opens a new window, the other opens two.
 *
 * <p>Every window or tab has a handle (an id string). {@code getWindowHandles()} returns a Set
 * (a LinkedHashSet, so it keeps the order the windows were opened in) and
 * {@code switchTo().window(handle)} moves the driver to one. {@code close()} closes the current
 * window; {@code quit()} closes them all and ends the session.
 */
public class WindowPage extends BasePage {

    private final By openHome = By.id("home");
    private final By openMultiple = By.id("multi");

    public WindowPage(WebDriver driver) {
        super(driver);
    }

    public WindowPage open() {
        driver.get(PracticePage.WINDOWS.url());
        visible(openHome);
        return this;
    }

    /** Opens the home page window, reads its title, closes it and returns to this window. */
    public String titleOfHomeWindow() {
        String parent = driver.getWindowHandle();
        click(openHome);
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        String child = otherHandles(parent).get(0);

        driver.switchTo().window(child);
        String title = waitForTitle();
        driver.close();
        driver.switchTo().window(parent);
        return title;
    }

    /** Opens two more windows and returns the titles of every window, this one first. */
    public List<String> titlesAfterOpeningMultiple() {
        String parent = driver.getWindowHandle();
        click(openMultiple);
        wait.until(ExpectedConditions.numberOfWindowsToBe(3));

        List<String> titles = new ArrayList<>();
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
            titles.add(waitForTitle());
        }
        for (String handle : otherHandles(parent)) {
            driver.switchTo().window(handle).close();
        }
        driver.switchTo().window(parent);
        return titles;
    }

    public int openWindowCount() {
        return driver.getWindowHandles().size();
    }

    private List<String> otherHandles(String parent) {
        Set<String> handles = driver.getWindowHandles();
        return handles.stream().filter(h -> !h.equals(parent)).toList();
    }

    /** Single-page apps set the title after the page loads, so wait until it has one. */
    private String waitForTitle() {
        wait.until(d -> d.getTitle() != null && d.getTitle().contains("|"));
        return driver.getTitle();
    }
}
