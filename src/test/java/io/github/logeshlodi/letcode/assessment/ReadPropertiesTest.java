package io.github.logeshlodi.letcode.assessment;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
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
}
