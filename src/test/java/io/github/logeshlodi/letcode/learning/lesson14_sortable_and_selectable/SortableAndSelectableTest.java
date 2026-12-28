package io.github.logeshlodi.letcode.learning.lesson14_sortable_and_selectable;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.pages.practice.SelectablePage;
import io.github.logeshlodi.letcode.pages.practice.SortablePage;
import org.testng.annotations.Test;

/**
 * Module 14: move an item between two lists (HTML5 drag and drop), and select several items with
 * Ctrl + click. Dec 2026: added with the controls lessons ("live-only": no local copy).
 */
public class SortableAndSelectableTest extends LetCodeBase {

    @Test(groups = {"ui", "live", "live-only"}, description = "Move a to-do item to the Done list")
    public void moveAnItemToDone() {
        SortablePage page = new SortablePage(driver()).open();
        assertThat(page.items("To do")).contains("Go home");

        page.moveToDone("Go home");

        assertThat(page.items("Done")).contains("Go home");
        assertThat(page.items("To do")).doesNotContain("Go home");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Ctrl + click selects several items")
    public void selectSeveralItems() {
        SelectablePage page = new SelectablePage(driver()).open();
        String unselected = page.styleOf("Postman");

        page.selectWithControl(List.of("Selenium", "Appium", "Cypress"));

        assertThat(page.styleOf("Selenium")).isNotEqualTo(unselected);
        assertThat(page.styleOf("Appium")).isEqualTo(page.styleOf("Selenium"));
        assertThat(page.styleOf("Cypress")).isEqualTo(page.styleOf("Selenium"));
        assertThat(page.styleOf("Postman")).as("not clicked, still unselected").isEqualTo(unselected);
    }
}
