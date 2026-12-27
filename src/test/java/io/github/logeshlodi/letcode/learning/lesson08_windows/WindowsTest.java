package io.github.logeshlodi.letcode.learning.lesson08_windows;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import io.github.logeshlodi.letcode.pages.practice.WindowPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 8: window handles, switching, close() versus quit(). */
public class WindowsTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "Switch to a new window, read its title, close it")
    public void singleNewWindow() {
        WindowPage page = new WindowPage(driver()).open();
        assertThat(page.titleOfHomeWindow()).startsWith("Workspace");
        assertThat(page.openWindowCount()).as("only the first window is left").isEqualTo(1);
    }

    @Test(groups = {"ui", "live"}, description = "Handle several new windows at once")
    public void multipleWindows() {
        WindowPage page = new WindowPage(driver()).open();
        List<String> titles = page.titlesAfterOpeningMultiple();
        assertThat(titles).hasSize(3);
        assertThat(titles).anySatisfy(t -> assertThat(t).startsWith("Alert"));
        assertThat(titles).anySatisfy(t -> assertThat(t).startsWith("Dropdowns"));
        assertThat(page.openWindowCount()).isEqualTo(1);
    }
}
