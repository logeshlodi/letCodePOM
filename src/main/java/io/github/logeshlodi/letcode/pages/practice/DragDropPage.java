package io.github.logeshlodi.letcode.pages.practice;

import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.BasePage;
import io.github.logeshlodi.letcode.support.Html5DragAndDrop;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * letcode.in/draggable and letcode.in/droppable: the two kinds of drag and drop.
 *
 * <ul>
 *   <li>Draggable is driven by mouse events, so Selenium's {@link Actions} works.</li>
 *   <li>Droppable uses HTML5 drag and drop, which Actions cannot drive in Chrome, so it uses
 *       {@link Html5DragAndDrop}.</li>
 * </ul>
 */
public class DragDropPage extends BasePage {

    private final By box = By.id("sample-box");
    private final By source = By.id("draggable");
    private final By target = By.id("droppable");

    public DragDropPage(WebDriver driver) {
        super(driver);
    }

    public DragDropPage openDraggable() {
        driver.get(PracticePage.DRAGGABLE.url());
        visible(box);
        return this;
    }

    public DragDropPage openDroppable() {
        driver.get(PracticePage.DROPPABLE.url());
        visible(source);
        return this;
    }

    public Point boxLocation() {
        return visible(box).getLocation();
    }

    /** Actions.dragAndDropBy: press on the box, move by (xOffset, yOffset) pixels, release. */
    public DragDropPage dragBoxBy(int xOffset, int yOffset) {
        new Actions(driver).dragAndDropBy(visible(box), xOffset, yOffset).perform();
        return this;
    }

    /** Drops the source item on the target and returns the target's text afterwards. */
    public String dropOnTarget() {
        WebElement item = visible(source);
        WebElement zone = visible(target);
        Html5DragAndDrop.drag(driver, item, zone);
        wait.until(d -> zone.getText().contains("Drag me to my target"));
        return zone.getText();
    }

    public boolean isSourceItemStillInSource() {
        return !driver.findElements(source).isEmpty();
    }
}
