package io.github.logeshlodi.letcode.learning.lesson09_tables;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;
import java.util.List;

import io.github.logeshlodi.letcode.pages.practice.TablePage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 9: web tables: read and add up a column, act on a matching row, verify sorting. */
public class TablesTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "The prices add up to the total shown")
    public void totalIsCorrect() {
        TablePage page = new TablePage(driver()).open();
        assertThat(page.sumOfPrices()).isEqualTo(page.totalShown()).isEqualTo(858);
    }

    @Test(groups = {"ui", "live"}, description = "Find the row by a cell value and tick its checkbox")
    public void markRajPresent() {
        assertThat(new TablePage(driver()).open().markPresent("Raj")).isTrue();
    }

    @Test(groups = {"ui", "live"}, description = "Sorting by a number column orders the rows")
    public void sortByCalories() {
        TablePage page = new TablePage(driver()).open().sortBy("Calories");
        List<Integer> ascending = page.sortableColumn(2).stream().map(Integer::parseInt).toList();
        assertThat(ascending).isSorted();

        List<Integer> descending = page.sortBy("Calories").sortableColumn(2).stream().map(Integer::parseInt).toList();
        assertThat(descending).isSortedAccordingTo(Comparator.reverseOrder());
    }
}
