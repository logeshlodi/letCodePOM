package io.github.logeshlodi.letcode.support;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Drag and drop for pages that use the HTML5 drag-and-drop API (draggable="true" with
 * dragstart, dragover and drop events).
 *
 * <p>Why this exists: Selenium's {@code Actions.dragAndDrop()} moves the real mouse. That fires
 * mousedown, mousemove and mouseup, which is what a mouse-driven widget listens for (see the
 * draggable lesson). HTML5 drag and drop is a separate set of events that ChromeDriver does not
 * produce from mouse moves, so on such pages the Actions call "passes" and nothing moves. This
 * helper fires the HTML5 events itself, with one shared DataTransfer, through JavascriptExecutor.
 *
 * <p>Trade-off: a script-driven drag skips the browser's own checks, so a real user might still
 * be unable to drag. Keep it for HTML5 drag and drop, and prefer Actions everywhere else.
 */
public final class Html5DragAndDrop {

    private static final String SCRIPT = """
            const [source, target] = arguments;
            const data = new DataTransfer();
            const fire = (element, type) => element.dispatchEvent(
                new DragEvent(type, {bubbles: true, cancelable: true, dataTransfer: data}));
            fire(source, 'dragstart');
            fire(target, 'dragenter');
            fire(target, 'dragover');
            fire(target, 'drop');
            fire(source, 'dragend');
            """;

    private Html5DragAndDrop() {
    }

    public static void drag(WebDriver driver, WebElement source, WebElement target) {
        ((JavascriptExecutor) driver).executeScript(SCRIPT, source, target);
    }
}
