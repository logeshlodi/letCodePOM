package io.github.logeshlodi.letcode.learning.lesson19_mouse_and_keyboard;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.pages.practice.ContextMenuPage;
import io.github.logeshlodi.letcode.pages.practice.HoversPage;
import io.github.logeshlodi.letcode.pages.practice.InfiniteScrollPage;
import io.github.logeshlodi.letcode.pages.practice.KeyPressesPage;
import io.github.logeshlodi.letcode.pages.practice.MouseEventsPage;
import org.openqa.selenium.Keys;
import org.testng.annotations.Test;

/**
 * Module 19: the Actions API beyond drag and drop: hover, right-click, double-click, special keys
 * and scrolling. letcode.in has no page for these, so they use the-internet.herokuapp.com and
 * Test Pages (testpages.eviltester.com). Dec 2026: added ("live-only": no local copy).
 */
public class MouseAndKeyboardTest extends LetCodeBase {

    @Test(groups = {"ui", "live", "live-only"}, description = "Hover shows a hidden caption")
    public void hover() {
        HoversPage page = new HoversPage(driver()).open();
        assertThat(page.captionIsShown(1)).isFalse();

        assertThat(page.hoverAndReadCaption(1)).isEqualTo("name: user1");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Right-click opens a custom menu")
    public void rightClick() {
        assertThat(new ContextMenuPage(driver()).open().rightClickBox()).isEqualTo("You selected a context menu");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Double-click and context-click events")
    public void doubleClickAndContextClick() {
        MouseEventsPage page = new MouseEventsPage(driver()).open();

        assertThat(page.doubleClickButton().statusOf("ondoubleclick")).isNotBlank();
        assertThat(page.rightClickButton().statusOf("oncontextmenu")).isNotBlank();
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Special keys sent to a field and with Actions")
    public void specialKeys() {
        KeyPressesPage page = new KeyPressesPage(driver()).open();

        // Not ENTER here: the box is in a form, so ENTER submits it and the page reloads.
        assertThat(page.pressInBox(Keys.TAB).result()).isEqualTo("You entered: TAB");
        assertThat(page.pressWithActions(Keys.SPACE).result()).isEqualTo("You entered: SPACE");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Scrolling to the bottom loads more")
    public void infiniteScroll() {
        InfiniteScrollPage page = new InfiniteScrollPage(driver()).open();
        int before = page.paragraphs();

        page.scrollToBottomAndWaitForMore().scrollToLastParagraph();

        assertThat(page.paragraphs()).isGreaterThan(before);
        assertThat(page.scrollY()).isPositive();
    }
}
