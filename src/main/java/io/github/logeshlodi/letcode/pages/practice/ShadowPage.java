package io.github.logeshlodi.letcode.pages.practice;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * letcode.in/shadow: elements inside shadow roots.
 *
 * <p>A shadow root is a private piece of DOM attached to an element (its "host"). Normal locators
 * stop at the host. For an <b>open</b> root, Selenium 4's {@code getShadowRoot()} returns a
 * SearchContext to search inside it, using CSS selectors (XPath does not work in shadow roots).
 * A <b>closed</b> root is hidden from scripts and from WebDriver on purpose; the only way in is the
 * way a user goes in: focus and the keyboard.
 */
public class ShadowPage extends BasePage {

    private final By openHost = By.id("open-shadow");
    private final By customElementHost = By.tagName("my-web-component");
    private final By closedHost = By.id("close-shadow");

    public ShadowPage(WebDriver driver) {
        super(driver);
    }

    public ShadowPage open() {
        driver.get(PracticePage.SHADOW_DOM.url());
        wait.until(d -> !d.findElements(openHost).isEmpty());
        return this;
    }

    /** Types into the first-name field inside the open shadow root and reads it back. */
    public String typeFirstName(String name) {
        SearchContext root = wait.until(d -> d.findElement(openHost).getShadowRoot());
        WebElement field = root.findElement(By.cssSelector("#fname"));
        field.sendKeys(name);
        return field.getDomProperty("value");
    }

    /** {@code true} when the element's shadow root is closed: scripts see shadowRoot as null. */
    public boolean isShadowRootClosed(By host) {
        Object root = ((JavascriptExecutor) driver).executeScript("return arguments[0].shadowRoot;", driver.findElement(host));
        return root == null;
    }

    public By customElement() {
        return customElementHost;
    }

    public By closedRootHost() {
        return closedHost;
    }

    /**
     * Reaches the last-name field in the custom element's closed root the way a user would:
     * click into the first-name field, press TAB to move focus into the closed root, and type.
     * The browser reports the focused element as the host, because a closed root hides its insides.
     *
     * @return the tag name of the element the page sees as focused
     */
    public String tabIntoClosedRootAndType(String text) {
        SearchContext root = driver.findElement(openHost).getShadowRoot();
        click(root.findElement(By.cssSelector("#fname")));
        new Actions(driver).sendKeys(Keys.TAB).sendKeys(text).perform();
        return (String) ((JavascriptExecutor) driver).executeScript("return document.activeElement.tagName.toLowerCase();");
    }
}
