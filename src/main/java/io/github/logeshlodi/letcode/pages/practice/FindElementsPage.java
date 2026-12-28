package io.github.logeshlodi.letcode.pages.practice;

import java.util.List;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * letcode.in/elements: search a GitHub user, then work with lists of elements: findElements, an
 * image that must have loaded, and a count that must match the number of links.
 * Dec 2026: added with the controls lessons (the page has no local copy).
 */
public class FindElementsPage extends BasePage {

    private final By username = By.name("username");
    private final By search = By.id("search");

    public FindElementsPage(WebDriver driver) {
        super(driver);
    }

    public FindElementsPage open() {
        driver.get(PracticePage.FIND_ELEMENTS.url());
        visible(username);
        return this;
    }

    /** Types the user name and presses Search; waits until the profile picture is shown. */
    public FindElementsPage searchUser(String user) {
        type(username, user);
        click(search);
        wait.until(ExpectedConditions.visibilityOfElementLocated(avatar()));
        return this;
    }

    private static By avatar() {
        return By.cssSelector("img[src*='avatars.githubusercontent.com']");
    }

    /** True when the picture really loaded: the browser knows its width. */
    public boolean avatarLoaded() {
        WebElement image = driver.findElement(avatar());
        wait.until(d -> Boolean.TRUE.equals(((JavascriptExecutor) d).executeScript("return arguments[0].complete;", image)));
        Number width = (Number) ((JavascriptExecutor) driver).executeScript("return arguments[0].naturalWidth;", image);
        return width.intValue() > 0;
    }

    /** Every link to one of the user's repositories, found with findElements. */
    public List<String> repositoryLinks() {
        return driver.findElements(By.cssSelector("a[href^='https://github.com/'][href*='/']")).stream()
                .map(link -> link.getDomProperty("href"))
                .filter(href -> href.split("/").length >= 5)   // github.com/user/repo, not github.com/user
                .distinct()
                .toList();
    }

    /** The number the page shows next to "Public Repos". */
    public int publicReposShown() {
        String text = text(By.xpath("//*[normalize-space()='Public Repos']/following-sibling::*[1] | "
                + "//*[normalize-space()='Public Repos']/preceding-sibling::*[1]"));
        return Integer.parseInt(text.replaceAll("\\D", ""));
    }
}
