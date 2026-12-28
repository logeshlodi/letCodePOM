package io.github.logeshlodi.letcode.pages.practice;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/**
 * letcode.in/advancedtable: a data table with pages, a page-size choice, a search box and
 * sortable columns. Only one page of rows is in the HTML at a time, so reading every row means
 * pressing "Next" until it is disabled. Dec 2026: added with the controls lessons.
 */
public class AdvancedTablePage extends BasePage {

    private final By rows = By.cssSelector("#advancedtable tbody tr");
    private final By names = By.cssSelector("#advancedtable tbody tr td:nth-child(2)");
    private final By next = By.xpath("//button[normalize-space()='Next']");
    private final By info = By.xpath("//div[starts-with(normalize-space(),'Showing ')]");

    public AdvancedTablePage(WebDriver driver) {
        super(driver);
    }

    public AdvancedTablePage open() {
        driver.get(PracticePage.ADVANCED_TABLE.url());
        visible(rows);
        return this;
    }

    public int rowsOnThisPage() {
        return driver.findElements(rows).size();
    }

    /** The total from "Showing 1 to 5 of 47 entries". */
    public int totalEntries() {
        // Only the line itself: its parent also holds the page buttons ("... 9 10 Next").
        java.util.regex.Matcher total = java.util.regex.Pattern.compile("of (\\d+) entries").matcher(text(info));
        if (!total.find()) {
            throw new IllegalStateException("No total in the table's info line");
        }
        return Integer.parseInt(total.group(1));
    }

    public List<String> namesOnThisPage() {
        return driver.findElements(names).stream().map(WebElement::getText).map(String::trim).toList();
    }

    /** Every university name, page by page. */
    public List<String> allNames() {
        List<String> all = new ArrayList<>(namesOnThisPage());
        for (int guard = 0; guard < 100 && driver.findElement(next).isEnabled(); guard++) {
            String firstBefore = namesOnThisPage().get(0);
            click(next);
            wait.until(d -> !namesOnThisPage().isEmpty() && !namesOnThisPage().get(0).equals(firstBefore));
            all.addAll(namesOnThisPage());
        }
        return all;
    }

    public AdvancedTablePage sortByName() {
        String firstBefore = namesOnThisPage().get(0);
        click(By.xpath("//table[@id='advancedtable']//th[starts-with(normalize-space(),'UNIVERSITY NAME')]"));
        wait.until(d -> !namesOnThisPage().get(0).equals(firstBefore));
        return this;
    }

    public AdvancedTablePage search(String text) {
        type(By.cssSelector("input[type='search']"), text);
        String lower = text.toLowerCase(Locale.ROOT);
        wait.until(d -> rowTexts().stream().allMatch(row -> row.toLowerCase(Locale.ROOT).contains(lower)));
        return this;
    }

    public List<String> rowTexts() {
        return driver.findElements(rows).stream().map(WebElement::getText).toList();
    }

    public AdvancedTablePage showEntries(String size) {
        new Select(visible(By.xpath("//span[normalize-space()='Show']/following-sibling::select"))).selectByValue(size);
        wait.until(d -> rowsOnThisPage() == Integer.parseInt(size));
        return this;
    }
}
