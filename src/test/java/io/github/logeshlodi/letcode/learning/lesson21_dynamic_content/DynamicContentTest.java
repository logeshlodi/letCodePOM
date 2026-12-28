package io.github.logeshlodi.letcode.learning.lesson21_dynamic_content;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.practice.DynamicContentPage;
import io.github.logeshlodi.letcode.pages.practice.EntryAdPage;
import org.testng.annotations.Test;

/**
 * Module 21: content that comes and goes. Module 6 waited for an alert; here the waits are for an
 * element added after loading, one that disappears, a field enabled later and a pop-up modal
 * (the-internet.herokuapp.com). Dec 2026: added ("live-only": no local copy).
 */
public class DynamicContentTest extends LetCodeBase {

    @Test(groups = {"ui", "live", "live-only"}, description = "Wait for an element added after loading")
    public void elementAddedAfterLoading() {
        assertThat(new DynamicContentPage(driver()).open(PracticePage.DYNAMIC_LOADING).startAndWaitForText())
                .isEqualTo("Hello World!");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Wait for an element to disappear")
    public void disappearingElement() {
        assertThat(new DynamicContentPage(driver()).open(PracticePage.DYNAMIC_CONTROLS).removeCheckboxAndWait())
                .isEqualTo("It's gone!");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Wait for a field to be enabled")
    public void fieldEnabledLater() {
        DynamicContentPage page = new DynamicContentPage(driver()).open(PracticePage.DYNAMIC_CONTROLS).enableInputAndType("ready");

        assertThat(page.inputMessage()).isEqualTo("It's enabled!");
        assertThat(page.inputValue()).isEqualTo("ready");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "A pop-up modal that appears after the page loads")
    public void popUpModal() {
        EntryAdPage page = new EntryAdPage(driver()).open();

        assertThat(page.waitForModalTitle()).isEqualToIgnoringCase("This is a modal window");
        assertThat(page.closeModal().modalIsShown()).isFalse();
    }
}
