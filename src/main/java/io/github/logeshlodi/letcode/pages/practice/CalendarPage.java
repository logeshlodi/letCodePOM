package io.github.logeshlodi.letcode.pages.practice;

import java.time.LocalDate;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * letcode.in/calendar: a native date field ({@code <input type="date">}). The browser draws its
 * calendar, which Selenium cannot click, so type the date the way the field shows it: in an
 * English (US) browser month, day, year with no separators. The value the page reads is always
 * ISO, yyyy-MM-dd, whatever the browser's language. Dec 2026: added with the controls lessons.
 */
public class CalendarPage extends BasePage {

    private final By birthday = By.id("birthday");

    public CalendarPage(WebDriver driver) {
        super(driver);
    }

    public CalendarPage open() {
        driver.get(PracticePage.CALENDAR.url());
        visible(birthday);
        return this;
    }

    /** Types the date as MMddyyyy, the order of a US-English browser. */
    public CalendarPage typeDate(LocalDate date) {
        WebElement field = visible(birthday);
        field.sendKeys(String.format("%02d%02d%04d", date.getMonthValue(), date.getDayOfMonth(), date.getYear()));
        return this;
    }

    /**
     * Sets the date through JavaScript and fires the events a framework listens to. Useful when
     * the browser's language changes the typing order; it skips the user's way, so use it knowingly.
     */
    public CalendarPage setDateWithScript(LocalDate date) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                visible(birthday), date.toString());
        return this;
    }

    /** The field's value, yyyy-MM-dd. */
    public String value() {
        return driver.findElement(birthday).getDomProperty("value");
    }
}
