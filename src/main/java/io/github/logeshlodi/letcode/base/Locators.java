package io.github.logeshlodi.letcode.base;

import org.openqa.selenium.By;

/**
 * The locator strategies {@link SeleniumBase#element(Locators, String)} understands.
 *
 * <p>Preference order in real projects: id, name, a stable data-test attribute (css),
 * then link text, and xpath last because it breaks most easily when the page changes.
 */
public enum Locators {

    id, name, xpath, link, partialLink, className, tagName, css;

    /** Turns this strategy and a value into a Selenium {@link By}. */
    public By by(String value) {
        return switch (this) {
            case id -> By.id(value);
            case name -> By.name(value);
            case xpath -> By.xpath(value);
            case link -> By.linkText(value);
            case partialLink -> By.partialLinkText(value);
            case className -> By.className(value);
            case tagName -> By.tagName(value);
            case css -> By.cssSelector(value);
        };
    }
}
