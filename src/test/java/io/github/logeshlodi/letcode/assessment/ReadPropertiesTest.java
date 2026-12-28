package io.github.logeshlodi.letcode.assessment;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;
import java.util.ResourceBundle;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Localised text with ResourceBundle, so one test can check a page in several languages.
 *
 * <p>Formerly ReadProperties.java: a main() method that loaded ./letcodeFrench.properties by
 * file path. ResourceBundle picks the file for a Locale from the classpath
 * (i18n/letcode_fr.properties for French) and falls back to the default file when a language
 * is missing, so no paths are hard-coded.
 */
public class ReadPropertiesTest {

    @DataProvider(name = "languages")
    public Object[][] languages() {
        return new Object[][] {
            {Locale.ENGLISH, "Welcome"},
            {Locale.FRENCH, "Bienvenue"},
            {Locale.GERMAN, "Welcome"}, // no German file, so the default (English) text is used
        };
    }

    @Test(dataProvider = "languages", groups = "unit", description = "Welcome text per language")
    public void welcomeText(Locale locale, String expected) {
        ResourceBundle bundle = ResourceBundle.getBundle("i18n.letcode", locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES));
        assertThat(bundle.getString("welcome")).isEqualTo(expected);
    }

    /**
     * Restored from the old version: ReadProperties.java loaded one file with plain
     * {@link Properties} and read one key. That is the simplest way to read a settings file, and
     * it is still how Config reads config.properties. ResourceBundle (above) adds the choice of
     * file by language on top of it. The file now comes from the classpath instead of "./".
     */
    @Test(groups = "unit", description = "Read one key from one properties file with java.util.Properties")
    public void plainPropertiesFile() throws IOException {
        Properties properties = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("i18n/letcode_fr.properties")) {
            assertThat(in).as("i18n/letcode_fr.properties on the classpath").isNotNull();
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        String welcome = properties.getProperty("welcome");
        System.out.println(welcome);
        assertThat(welcome).isEqualTo("Bienvenue");
    }
}
