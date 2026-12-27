package io.github.logeshlodi.letcode.learning.lesson10_drag_and_drop;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.pages.practice.DragDropPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.openqa.selenium.Point;
import org.testng.annotations.Test;

/** Module 10: Actions for mouse-driven dragging, and a JavaScript helper for HTML5 drag and drop. */
public class DragAndDropTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "Actions.dragAndDropBy moves a mouse-driven box")
    public void dragBoxBy() {
        DragDropPage page = new DragDropPage(driver()).openDraggable();
        Point before = page.boxLocation();
        Point after = page.dragBoxBy(120, 60).boxLocation();
        assertThat(after.getX() - before.getX()).isEqualTo(120);
        assertThat(after.getY() - before.getY()).isEqualTo(60);
    }

    @Test(groups = {"ui", "live"}, description = "HTML5 drag and drop onto a target")
    public void dropOnTarget() {
        DragDropPage page = new DragDropPage(driver()).openDroppable();
        assertThat(page.dropOnTarget()).contains("Drag me to my target");
        assertThat(page.isSourceItemStillInSource()).isFalse();
    }
}
