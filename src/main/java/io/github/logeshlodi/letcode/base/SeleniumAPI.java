package io.github.logeshlodi.letcode.base;

import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

/**
 * The wrapper methods a test can call instead of the raw WebDriver API.
 *
 * <p>Why a wrapper: waiting, logging and error messages are written once here instead of in
 * every test. This interface design comes from the LetCode with Koushik Selenium course.
 */
public interface SeleniumAPI {

    /** Starts the browser from the settings (Chrome by default) and opens {@code url}. */
    void setUp(String url);

    /** Starts the given browser and opens {@code url}. */
    void setUp(Browser browserName, String url);

    /** Closes the current window. The browser keeps running if other windows are open. */
    void close();

    /** Ends the browser session and closes every window. Always call this when a test ends. */
    void quit();

    /**
     * Finds an element, waiting up to the explicit timeout for it to be in the page.
     *
     * @param locatorType  locator strategy, for example {@link Locators#id}
     * @param locatorValue locator value, for example "username"
     * @return the element; never {@code null}
     * @throws org.openqa.selenium.TimeoutException if the element does not appear in time
     */
    WebElement element(Locators locatorType, String locatorValue);

    /** Switches to the browser tab or window at position {@code windowIndex}, counting from 0. */
    void switchToWindow(int windowIndex);

    /** Selects the option of a {@code <select>} whose value attribute is {@code value}. */
    void selectValue(WebElement webElement, String value);

    /** Selects the option of a {@code <select>} whose visible text is {@code text}. */
    void selectText(WebElement webElement, String text);

    /** Selects the option of a {@code <select>} at {@code position}, counting from 0. */
    void selectIndex(WebElement webElement, int position);

    /** Waits until the element is clickable, then clicks it. */
    void click(WebElement webElement);

    /** Waits until the element is visible, clears it and types {@code testData}. */
    void type(WebElement webElement, String testData);

    /** Like {@link #type(WebElement, String)}, then presses {@code keys}, for example Keys.ENTER. */
    void type(WebElement webElement, String testData, Keys keys);

    /** Waits until the element is visible and types {@code testData} after the existing text. */
    void appendText(WebElement webElement, String testData);

    /** The title of the current page. */
    String getTitle();

    /** The address of the current page. */
    String getURL();

    /** {@code true} if the element is shown on the page. */
    boolean isDisplayed(WebElement webElement);
}
