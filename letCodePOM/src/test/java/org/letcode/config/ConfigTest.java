package org.letcode.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.letcode.seleniumBase.Browser;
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

    @Test(groups = "unit", description = "Local pages resolve to file URLs; live pages to the real sites")
    public void practicePageUrls() {
        assertThat(PracticePage.LOGIN.url(false)).startsWith("file:").endsWith("practice-site/login.html");
        assertThat(PracticePage.LOGIN.url(true)).isEqualTo("https://the-internet.herokuapp.com/login");
        assertThat(PracticePage.CSS_PROPERTIES.url(true)).as("local-only page stays local").startsWith("file:");
    }
}
