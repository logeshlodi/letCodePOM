package io.github.logeshlodi.letcode.learning.lesson15_slider;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.pages.practice.SliderPage;
import org.testng.annotations.Test;

/** Module 15: a range slider moved with the keyboard. Dec 2026: added ("live-only": no local copy). */
public class SliderTest extends LetCodeBase {

    @Test(groups = {"ui", "live", "live-only"}, description = "Move the slider and get that many countries")
    public void moveTheSlider() {
        SliderPage page = new SliderPage(driver()).open();
        assertThat(page.sliderValue()).isEqualTo("10");

        page.setTo(25);

        assertThat(page.sliderValue()).isEqualTo("25");
        assertThat(page.limitShown()).endsWith("25");
        assertThat(page.getCountries()).isNotBlank();
    }
}
