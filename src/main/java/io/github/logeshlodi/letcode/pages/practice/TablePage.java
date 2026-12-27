package io.github.logeshlodi.letcode.pages.practice;

import java.util.List;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * letcode.in/table: read cells, add up a column, act on the row that matches a value, and check
 * that sorting works.
 *
 * <p>Chaining locators (find the table, then rows inside it, then cells inside each row) keeps
 * every lookup inside the right table, which matters on pages with several tables.
 */
public class TablePage extends BasePage {

    private final By shopping = By.id("shopping");
    private final By attendance = By.id("simpletable");
    private final By sortable = By.xpath("//h2[normalize-space()='Sortable Tables']/following::table[1]");

    public TablePage(WebDriver driver) {
        super(driver);
    }

    public TablePage open() {
        driver.get(PracticePage.TABLES.url());
        visible(shopping);
        return this;
    }

    public int sumOfPrices() {
        return visible(shopping).findElements(By.cssSelector("tbody tr td:nth-child(2)")).stream()
                .mapToInt(cell -> Integer.parseInt(cell.getText().trim()))
                .sum();
    }

    public int totalShown() {
        return Integer.parseInt(visible(shopping).findElement(By.cssSelector("tfoot td:nth-child(2)")).getText().trim());
    }

    /** Ticks "present" on the row whose last name matches, and returns whether it is ticked. */
    public boolean markPresent(String lastName) {
        for (WebElement row : visible(attendance).findElements(By.cssSelector("tbody tr"))) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.get(1).getText().trim().equals(lastName)) {
                WebElement checkbox = cells.get(3).findElement(By.cssSelector("input[type='checkbox']"));
                click(checkbox);
                return checkbox.isSelected();
            }
        }
        throw new IllegalArgumentException("No row with last name " + lastName);
    }

    /** Clicks a column header of the sortable table, for example "Calories". */
    public TablePage sortBy(String header) {
        click(visible(sortable).findElement(By.xpath(".//th[starts-with(normalize-space(),'" + header + "')]")));
        return this;
    }

    /** The values of one column (1 = first) of the sortable table, top to bottom. */
    public List<String> sortableColumn(int column) {
        return visible(sortable).findElements(By.cssSelector("tbody tr td:nth-child(" + column + ")")).stream()
                .map(cell -> cell.getText().trim())
                .toList();
    }
}
