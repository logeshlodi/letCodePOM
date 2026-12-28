package io.github.logeshlodi.letcode.pages.practice;

import java.util.List;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import io.github.logeshlodi.letcode.support.Html5DragAndDrop;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * letcode.in/sortable: two lists, "To do" and "Done"; move an item from one to the other.
 * The items use the HTML5 drag-and-drop API (draggable="true"), so the move is done with
 * {@link Html5DragAndDrop}, as on the droppable page. Dec 2026: added with the controls lessons.
 */
public class SortablePage extends BasePage {

    public SortablePage(WebDriver driver) {
        super(driver);
    }

    public SortablePage open() {
        driver.get(PracticePage.SORTABLE.url());
        visible(column("To do"));
        return this;
    }

    /** The list under a heading ("To do" or "Done"). */
    private static By column(String heading) {
        return By.xpath("//h2[normalize-space()='" + heading + "']/following-sibling::div[1]");
    }

    public List<String> items(String heading) {
        return driver.findElement(column(heading)).findElements(By.cssSelector("[draggable='true']")).stream()
                .map(WebElement::getText).map(String::trim).toList();
    }

    /** Drags the item onto the first item of the other list. */
    public SortablePage moveToDone(String item) {
        WebElement source = driver.findElement(By.xpath("//div[@draggable='true'][normalize-space()='" + item + "']"));
        WebElement target = driver.findElement(column("Done")).findElements(By.cssSelector("[draggable='true']")).get(0);
        Html5DragAndDrop.drag(driver, source, target);
        wait.until(d -> items("Done").contains(item));
        return this;
    }
}
