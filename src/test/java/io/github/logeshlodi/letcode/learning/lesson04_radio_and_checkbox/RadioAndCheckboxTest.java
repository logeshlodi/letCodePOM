package io.github.logeshlodi.letcode.learning.lesson04_radio_and_checkbox;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.pages.practice.RadioPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 4: radio buttons and checkboxes with isSelected() and isEnabled(), and finding a real bug. */
public class RadioAndCheckboxTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "Only one radio button of a group can be selected")
    public void onlyOneInAGroup() {
        RadioPage page = new RadioPage(driver()).open().choose("one").choose("two");
        assertThat(page.isSelected("two")).isTrue();
        assertThat(page.isSelected("one")).isFalse();
    }

    /**
     * The page has a deliberate bug: the two buttons have different name attributes, so they are
     * not one group and both stay selected. A test that checks behaviour, not just clicks, finds it.
     */
    @Test(groups = {"ui", "live"}, description = "Find the bug: two radio buttons that are not one group")
    public void findTheBug() {
        RadioPage page = new RadioPage(driver()).open().choose("nobug").choose("bug");
        assertThat(page.isSelected("nobug") && page.isSelected("bug"))
                .as("both selected at once, which radio buttons in one group must never allow")
                .isTrue();
    }

    @Test(groups = {"ui", "live"}, description = "Which one is selected, and a disabled option")
    public void selectedAndDisabled() {
        RadioPage page = new RadioPage(driver()).open();
        assertThat(page.isSelected("notfoo")).as("Bar is selected by default").isTrue();
        assertThat(page.isSelected("foo")).isFalse();
        assertThat(page.isEnabled("maybe")).as("Maybe is disabled").isFalse();
    }

    @Test(groups = {"ui", "live"}, description = "Checkboxes")
    public void checkboxes() {
        RadioPage page = new RadioPage(driver()).open();
        assertThat(page.isRememberMeChecked()).isTrue();
        assertThat(page.acceptTerms().areTermsAccepted()).isTrue();
    }
}
