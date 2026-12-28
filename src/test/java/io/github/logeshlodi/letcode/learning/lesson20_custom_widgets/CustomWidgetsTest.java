package io.github.logeshlodi.letcode.learning.lesson20_custom_widgets;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.pages.practice.AutocompletePage;
import io.github.logeshlodi.letcode.pages.practice.CustomDropdownPage;
import io.github.logeshlodi.letcode.pages.practice.TooltipPage;
import org.testng.annotations.Test;

/**
 * Module 20: widgets built from divs and spans, where Selenium's Select class cannot help: a
 * custom dropdown, an autocomplete and a tooltip (jQuery UI's demos, the widgets many sites use).
 * Dec 2026: added ("live-only": no local copy).
 */
public class CustomWidgetsTest extends LetCodeBase {

    @Test(groups = {"ui", "live", "live-only"}, description = "Pick an item in a custom dropdown")
    public void customDropdown() {
        CustomDropdownPage page = new CustomDropdownPage(driver()).open();
        assertThat(page.selectedSpeed()).isEqualTo("Medium");

        page.chooseSpeed("Slow");

        assertThat(page.selectedSpeed()).isEqualTo("Slow");
        assertThat(page.hiddenSelectValue()).isEqualTo("Slow");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Type, wait for suggestions, pick one")
    public void autocomplete() {
        AutocompletePage page = new AutocompletePage(driver()).open();

        assertThat(page.typeAndReadSuggestions("ja")).contains("Java", "JavaScript");
        assertThat(page.pick("Java").value()).isEqualTo("Java");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Read a tooltip shown on hover")
    public void tooltip() {
        assertThat(new TooltipPage(driver()).open().hoverAgeAndReadTooltip())
                .isEqualTo("We ask for your age only for statistical purposes.");
    }
}
