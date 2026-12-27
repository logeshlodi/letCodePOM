package io.github.logeshlodi.letcode.learning.lesson12_shadow_dom;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.pages.practice.ShadowPage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 12: open shadow roots with getShadowRoot(), and what a closed root means for a test. */
public class ShadowDomTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "Type into a field inside an open shadow root")
    public void openShadowRoot() {
        assertThat(new ShadowPage(driver()).open().typeFirstName("Logesh")).isEqualTo("Logesh");
    }

    @Test(groups = {"ui", "live"}, description = "Closed shadow roots are hidden from scripts")
    public void closedShadowRoots() {
        ShadowPage page = new ShadowPage(driver()).open();
        assertThat(page.isShadowRootClosed(page.customElement())).isTrue();
        assertThat(page.isShadowRootClosed(page.closedRootHost())).isTrue();
    }

    @Test(groups = {"ui", "live"}, description = "Reach a closed root the way a user does: with the keyboard")
    public void keyboardIntoClosedRoot() {
        String focused = new ShadowPage(driver()).open().tabIntoClosedRootAndType("V");
        assertThat(focused).as("the page only sees the host, never the field inside the closed root")
                .isEqualTo("my-web-component");
    }
}
