package io.github.logeshlodi.letcode.config;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.logeshlodi.letcode.base.Browser;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/**
 * Checks the settings lookup order without starting a browser.
 *
 * <p>Tests run in parallel, so these tests never change a setting that other tests read (such as
 * env or browser). They use a key of their own instead.
 */
public class ConfigTest {

    private static final String KEY = "configtest.only";

    @AfterMethod(alwaysRun = true)
    void clear() {
        System.clearProperty(KEY);
    }

    @Test(groups = "unit", description = "Values come from config.properties by default")
    public void readsTheFile() {
        assertThat(Config.get("live.edit.url")).isEqualTo("https://letcode.in/edit");
    }

    @Test(groups = "unit", description = "A system property overrides the file")
    public void systemPropertyWins() {
        assertThat(Config.get(KEY, "not set")).isEqualTo("not set");
        System.setProperty(KEY, "from -D");
        assertThat(Config.get(KEY)).isEqualTo("from -D");
    }

    @Test(groups = "unit", description = "An unknown key with a fallback returns the fallback")
    public void fallback() {
        assertThat(Config.get("no.such.key", "x")).isEqualTo("x");
    }

    @Test(groups = "unit", expectedExceptions = IllegalStateException.class,
            description = "An unknown key without a fallback fails loudly")
    public void missingKeyFails() {
        Config.get("no.such.key");
    }

    @Test(groups = "unit", description = "Browser names are case-insensitive")
    public void browserName() {
        assertThat(Browser.from(" Firefox ")).isEqualTo(Browser.FIREFOX);
    }

    @Test(groups = "unit", expectedExceptions = IllegalArgumentException.class,
            description = "A typo in the browser name gives a clear error")
    public void badBrowserName() {
        Browser.from("chorme");
    }

    @Test(groups = "unit", description = "Local pages are served on localhost; live pages are the real sites")
    public void practicePageUrls() {
        assertThat(PracticePage.LOGIN.url(false)).startsWith("http://" + Config.get("practice.url.host", "localhost") + ":").endsWith("/login.html");
        assertThat(PracticePage.LOGIN.url(true)).isEqualTo("https://the-internet.herokuapp.com/login");
        assertThat(PracticePage.BUTTONS.url(true)).isEqualTo("https://letcode.in/button");
        assertThat(PracticePage.CSS_PROPERTIES.url(true)).isEqualTo("https://www.saucedemo.com/");
        assertThat(PracticePage.CHECKBOX_PROPERTIES.url(true)).isEqualTo("https://www.selenium.dev/selenium/web/formPage.html");
    }

    @Test(groups = "unit", description = "A page with no local copy opens its live site in both environments")
    public void liveOnlyPages() {
        assertThat(PracticePage.SLIDER.hasLocalCopy()).isFalse();
        assertThat(PracticePage.SLIDER.url(false)).isEqualTo("https://letcode.in/slider");
        assertThat(PracticePage.HOVERS.url(false)).isEqualTo("https://the-internet.herokuapp.com/hovers");
        assertThat(PracticePage.THE_INTERNET_HOME.url(true)).isEqualTo("https://the-internet.herokuapp.com/");
        assertThat(PracticePage.TOOLTIP.url(true)).isEqualTo("https://jqueryui.com/resources/demos/tooltip/default.html");
    }

    @Test(groups = "unit", description = "The local practice server serves every page and file")
    public void localServerServesPages() throws Exception {
        for (PracticePage page : PracticePage.values()) {
            if (!page.hasLocalCopy()) {
                continue; // Dec 2026 controls pages: live site only
            }
            var connection = (java.net.HttpURLConnection) java.net.URI.create(page.localUrl()).toURL()
                    .openConnection(java.net.Proxy.NO_PROXY);
            assertThat(connection.getResponseCode()).as(page.name()).isEqualTo(200);
        }
    }
}
