package io.github.logeshlodi.letcode.learning.lesson05_alerts;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.pages.practice.AlertPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 5: browser dialogs through switchTo().alert(), and an HTML modal that only looks like one. */
public class AlertsTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "Read and accept a simple alert")
    public void simpleAlert() {
        assertThat(new AlertPage(driver()).open().acceptSimpleAlert()).isEqualTo("Hey! Welcome to LetCode");
    }

    @Test(groups = {"ui", "live"}, description = "Dismiss a confirm box")
    public void dismissConfirm() {
        AlertPage page = new AlertPage(driver()).open();
        assertThat(page.dismissConfirm()).isEqualTo("Are you happy with LetCode?");
        assertThat(page.confirmResult()).isEqualTo("User selected: Cancel (False)");
    }

    @Test(groups = {"ui", "live"}, description = "Type into a prompt box")
    public void answerPrompt() {
        assertThat(new AlertPage(driver()).open().answerPrompt("Logesh").promptResult()).isEqualTo("Your name is: Logesh");
    }

    @Test(groups = {"ui", "live"}, description = "An HTML modal is handled with normal locators")
    public void modernAlertIsAModal() {
        AlertPage page = new AlertPage(driver()).open();
        assertThat(page.openModernAlert()).startsWith("Modern Alert");
        assertThat(page.closeModernAlert()).isTrue();
    }
}
