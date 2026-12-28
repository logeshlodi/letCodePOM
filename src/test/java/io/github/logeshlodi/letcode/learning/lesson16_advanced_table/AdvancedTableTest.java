package io.github.logeshlodi.letcode.learning.lesson16_advanced_table;

import static org.assertj.core.api.Assertions.assertThat;

import java.text.Collator;
import java.util.List;
import java.util.Locale;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.pages.practice.AdvancedTablePage;
import org.testng.annotations.Test;

/**
 * Module 16: a data table with pages, page size, search and sorting (letcode.in/advancedtable).
 * Dec 2026: added with the controls lessons ("live-only": no local copy).
 */
public class AdvancedTableTest extends LetCodeBase {

    @Test(groups = {"ui", "live", "live-only"}, description = "Read every page of a paginated table")
    public void readEveryPage() {
        AdvancedTablePage page = new AdvancedTablePage(driver()).open();
        int total = page.totalEntries();

        assertThat(page.allNames()).hasSize(total).doesNotHaveDuplicates();
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Page size, sorting and search")
    public void pageSizeSortAndSearch() {
        AdvancedTablePage page = new AdvancedTablePage(driver()).open();

        assertThat(page.showEntries("10").rowsOnThisPage()).isEqualTo(10);
        List<String> sorted = page.sortByName().namesOnThisPage();
        Collator collator = Collator.getInstance(Locale.ENGLISH);
        assertThat(sorted).satisfiesAnyOf(
                names -> assertThat(names).isSortedAccordingTo(collator),
                names -> assertThat(names).isSortedAccordingTo(collator.reversed()));
        assertThat(page.search("London").rowsOnThisPage()).isPositive();
        assertThat(page.rowTexts()).allMatch(row -> row.toLowerCase(Locale.ROOT).contains("london"));
    }
}
