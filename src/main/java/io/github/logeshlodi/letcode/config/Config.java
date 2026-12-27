package io.github.logeshlodi.letcode.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

import io.github.logeshlodi.letcode.base.Browser;

/**
 * One place to read every setting the framework needs.
 *
 * <p>Lookup order, first match wins:
 * <ol>
 *   <li>Java system property, for example {@code -Dbrowser=firefox}</li>
 *   <li>Environment variable, with dots turned into underscores and upper-cased:
 *       {@code grid.url} is read from {@code GRID_URL}</li>
 *   <li>{@code config.properties} on the classpath</li>
 * </ol>
 *
 * <p>Why: the same test code runs on a laptop, in CI and on a Selenium Grid without being edited.
 * CI changes behaviour with flags and environment variables, and secrets never have to be
 * written into a file that is committed.
 */
public final class Config {

    private static final String FILE = "config.properties";
    private static final Properties DEFAULTS = load();

    private Config() {
    }

    /** Returns the value for {@code key}, or throws if it is not set anywhere. */
    public static String get(String key) {
        return find(key).orElseThrow(
                () -> new IllegalStateException("Missing setting '" + key + "' in " + FILE
                        + ", in system properties and in the environment"));
    }

    /** Returns the value for {@code key}, or {@code fallback} if it is not set anywhere. */
    public static String get(String key, String fallback) {
        return find(key).orElse(fallback);
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key).trim());
    }

    public static Browser browser() {
        return Browser.from(get("browser", "chrome"));
    }

    /**
     * Headless when asked for, and always in CI. GitHub Actions, Azure Pipelines, GitLab and
     * Jenkins (with most plugins) set the {@code CI} variable, and CI agents have no screen.
     */
    public static boolean headless() {
        return Boolean.parseBoolean(get("headless", "false"))
                || "true".equalsIgnoreCase(System.getenv("CI"));
    }

    public static Duration explicitWait() {
        return Duration.ofSeconds(getInt("timeout.explicit"));
    }

    public static Duration pageLoadTimeout() {
        return Duration.ofSeconds(getInt("timeout.pageLoad"));
    }

    /** The Selenium Grid address, when the tests should run remotely. */
    public static Optional<URL> gridUrl() {
        return find("grid.url").map(Config::toUrl);
    }

    /** {@code true} when the tests target the real demo websites instead of the local pages. */
    public static boolean isLive() {
        return "live".equalsIgnoreCase(get("env", "local"));
    }

    private static Optional<String> find(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(key.replace('.', '_').toUpperCase(Locale.ROOT));
        }
        if (isBlank(value)) {
            value = DEFAULTS.getProperty(key);
        }
        return isBlank(value) ? Optional.empty() : Optional.of(value.trim());
    }

    private static boolean isBlank(String value) {
        // Maven passes an unset ${property} through as the literal text, so treat that as unset too.
        return value == null || value.isBlank() || value.startsWith("${");
    }

    private static URL toUrl(String value) {
        try {
            return new URI(value).toURL();
        } catch (URISyntaxException | IllegalArgumentException | java.net.MalformedURLException e) {
            throw new IllegalStateException("Not a valid URL: " + value, e);
        }
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IllegalStateException(FILE + " was not found on the classpath");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + FILE, e);
        }
        return properties;
    }
}
