package io.github.logeshlodi.letcode.pages.practice;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * HTTP basic authentication (the-internet.herokuapp.com/basic_auth; its home page prints the
 * practice login, admin / admin).
 *
 * <p>The browser's own login box is not part of the page, so no locator reaches it. Put the user
 * and password in the address ({@code https://user:password@host/path}); Chrome, Edge and Firefox
 * then send them without asking. Dec 2026: added with the controls lessons (no local copy).
 */
public class BasicAuthPage extends BasePage {

    public BasicAuthPage(WebDriver driver) {
        super(driver);
    }

    public BasicAuthPage openAs(String user, String password) {
        String url = PracticePage.BASIC_AUTH.url().replaceFirst("^(https?://)", "$1" + user + ":" + password + "@");
        driver.get(url);
        return this;
    }

    /** "Congratulations! You must have the proper credentials." once the browser got in. */
    public String message() {
        return text(By.cssSelector("#content p"));
    }
}
