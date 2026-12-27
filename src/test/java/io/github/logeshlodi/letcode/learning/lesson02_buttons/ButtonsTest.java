package io.github.logeshlodi.letcode.learning.lesson02_buttons;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import io.github.logeshlodi.letcode.pages.practice.ButtonPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 2: buttons, navigation commands, location, size, CSS values and click-and-hold. */
public class ButtonsTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "navigate().back() returns to the page")
    public void navigateAwayAndBack() {
        String url = new ButtonPage(driver()).open().goHomeAndComeBack();
        assertThat(url).contains("button");
    }

    @Test(groups = {"ui", "live"}, description = "getLocation, getSize and getCssValue")
    public void positionSizeAndColour() {
        ButtonPage page = new ButtonPage(driver()).open();
        assertThat(page.findLocation().getX()).isPositive();
        assertThat(page.findLocation().getY()).isPositive();
        assertThat(page.buttonSize().getWidth()).isPositive();
        assertThat(page.buttonSize().getHeight()).isPositive();
        // Browsers report colours as rgb() or rgba(); a transparent button would be rgba(0, 0, 0, 0).
        assertThat(page.buttonColor()).startsWith("rgb").isNotEqualTo("rgba(0, 0, 0, 0)");
    }

    @Test(groups = {"ui", "live"}, description = "isEnabled on a disabled button")
    public void disabledButton() {
        assertThat(new ButtonPage(driver()).open().isDisabledButtonEnabled()).isFalse();
    }

    @Test(groups = {"ui", "live"}, description = "Actions clickAndHold")
    public void clickAndHold() {
        String label = new ButtonPage(driver()).open().clickAndHold(Duration.ofSeconds(1));
        assertThat(label).isEqualTo("Button has been long pressed");
    }
}
