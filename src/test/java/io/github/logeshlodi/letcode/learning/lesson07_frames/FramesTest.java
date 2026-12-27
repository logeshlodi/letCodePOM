package io.github.logeshlodi.letcode.learning.lesson07_frames;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.pages.practice.FramePage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 7: switchTo().frame(), parentFrame() and defaultContent(), one and two frames deep. */
public class FramesTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "Fill a form inside a frame")
    public void formInsideFrame() {
        assertThat(new FramePage(driver()).open().enterNames("Logesh", "V")).isEqualTo("You have entered Logesh V");
    }

    @Test(groups = {"ui", "live"}, description = "Reach a frame inside a frame, then climb back out")
    public void nestedFrame() {
        assertThat(new FramePage(driver()).open().enterEmailInInnerFrame("logesh@example.com"))
                .isEqualTo("logesh@example.com");
    }
}
