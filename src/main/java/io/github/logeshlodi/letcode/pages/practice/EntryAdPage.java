package io.github.logeshlodi.letcode.pages.practice;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;

/**
 * A pop-up advert as a modal window (the-internet.herokuapp.com/entry_ad): it appears a moment
 * after the page loads. Wait for it, read it, close it. Dec 2026: added with the controls lessons (no local copy).
 */
public class EntryAdPage extends BasePage {

    private static final By MODAL = By.id("modal");

    public EntryAdPage(WebDriver driver) {
        super(driver);
    }

    public EntryAdPage open() {
        driver.get(PracticePage.ENTRY_AD.url());
        return this;
    }

    /** Waits for the modal and returns its title, "This is a modal window". */
    public String waitForModalTitle() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(MODAL));
        return driver.findElement(By.cssSelector("#modal .modal-title")).getText().trim();
    }

    public EntryAdPage closeModal() {
        click(driver.findElement(By.cssSelector("#modal .modal-footer p")));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(MODAL));
        return this;
    }

    public boolean modalIsShown() {
        return driver.findElements(MODAL).stream().anyMatch(org.openqa.selenium.WebElement::isDisplayed);
    }
}
