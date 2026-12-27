package io.github.logeshlodi.letcode.driver;

import java.net.URL;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.logeshlodi.letcode.config.Config;
import io.github.logeshlodi.letcode.base.Browser;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Factory pattern: the only class that knows how to build a WebDriver.
 *
 * <p>Tests and page objects ask for "a driver" and never call {@code new ChromeDriver()}
 * themselves, so adding a browser, a Grid or a cloud provider changes this one class.
 *
 * <p>No driver executables or WebDriverManager are needed: Selenium Manager, built into
 * Selenium 4.6 and later, finds or downloads the right driver (and browser) by itself.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    /** A driver for the browser in the settings. */
    public static WebDriver create() {
        return create(Config.browser(), null);
    }

    /**
     * A driver for the given browser, local or on a Selenium Grid depending on the settings.
     *
     * @param downloadDir where the browser saves downloads without asking, or {@code null} for its default
     */
    public static WebDriver create(Browser browser, Path downloadDir) {
        boolean headless = Config.headless();
        Optional<URL> grid = Config.gridUrl();
        // A folder on this machine means nothing to a browser on a Grid node, so on a Grid the
        // node keeps downloads itself ("managed downloads") and the test fetches them afterwards.
        Capabilities options = options(browser, headless, grid.isPresent() ? null : downloadDir);
        if (grid.isPresent()) {
            options = options.merge(new MutableCapabilities(
                    Map.of("se:downloadsEnabled", true)));
        }

        WebDriver driver;
        if (grid.isPresent()) {
            LOG.info("Starting {} on Selenium Grid {} (headless={})", browser, grid.get(), headless);
            RemoteWebDriver remote = new RemoteWebDriver(grid.get(), options);
            // File uploads: sendKeys(path) on a remote browser needs the file sent to the Grid node.
            // LocalFileDetector does that transparently. Without it, uploads fail on a Grid.
            remote.setFileDetector(new LocalFileDetector());
            driver = remote;
        } else {
            LOG.info("Starting {} locally (headless={})", browser, headless);
            driver = switch (browser) {
                case CHROME -> new ChromeDriver((ChromeOptions) options);
                case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
                case EDGE -> new EdgeDriver((EdgeOptions) options);
            };
        }
        driver.manage().timeouts().pageLoadTimeout(Config.pageLoadTimeout());
        return driver;
    }

    static Capabilities options(Browser browser, boolean headless, Path downloadDir) {
        return switch (browser) {
            case CHROME -> {
                ChromeOptions chrome = new ChromeOptions();
                chrome.addArguments("--window-size=1920,1080", "--disable-search-engine-choice-screen");
                if (headless) {
                    chrome.addArguments("--headless=new");
                }
                chrome.setExperimentalOption("prefs", chromiumPrefs(downloadDir));
                blockAdverts(chrome);
                yield chrome;
            }
            case EDGE -> {
                EdgeOptions edge = new EdgeOptions();
                edge.addArguments("--window-size=1920,1080");
                if (headless) {
                    edge.addArguments("--headless=new");
                }
                edge.setExperimentalOption("prefs", chromiumPrefs(downloadDir));
                blockAdverts(edge);
                yield edge;
            }
            case FIREFOX -> {
                FirefoxOptions firefox = new FirefoxOptions();
                firefox.addArguments("--width=1920", "--height=1080");
                if (headless) {
                    firefox.addArguments("-headless");
                }
                if (downloadDir != null) {
                    firefox.addPreference("browser.download.folderList", 2); // 2 = use the folder below
                    firefox.addPreference("browser.download.dir", downloadDir.toAbsolutePath().toString());
                    firefox.addPreference("browser.download.useDownloadDir", true);
                    firefox.addPreference("browser.helperApps.neverAsk.saveToDisk",
                            "text/plain,application/pdf,application/octet-stream,"
                                    + "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                    firefox.addPreference("pdfjs.disabled", true);
                }
                yield firefox;
            }
        };
    }

    /**
     * Keeps advert networks out of Chrome and Edge when {@code block.ads=true} (the default).
     *
     * <p>Public demo sites such as letcode.in show Google adverts, which load at random sizes and
     * positions and can sit on top of the element a test clicks (ElementClickInterceptedException).
     * Teams block third-party noise the same way for their own sites: it is not what is under test,
     * and it makes runs faster and repeatable. The rule sends those hosts to an address that refuses
     * connections, so the adverts never load.
     */
    private static void blockAdverts(org.openqa.selenium.chromium.ChromiumOptions<?> options) {
        if (Boolean.parseBoolean(Config.get("block.ads", "true"))) {
            String rules = String.join(", ",
                    "MAP *.doubleclick.net 127.0.0.1",
                    "MAP *.googlesyndication.com 127.0.0.1",
                    "MAP *.googleadservices.com 127.0.0.1",
                    "MAP *.adtrafficquality.google 127.0.0.1",
                    "MAP *.googletagservices.com 127.0.0.1");
            options.addArguments("--host-resolver-rules=" + rules);
        }
    }

    /**
     * Chrome and Edge settings for test runs.
     *
     * <ul>
     *   <li>Password manager off: after a login form is submitted, Chrome can open "Save password?"
     *       or "this password was found in a data breach" dialogs. They are not part of the page, so
     *       Selenium cannot see them, but they swallow the next clicks. Public demo passwords such as
     *       the-internet's are in breach lists, so this happened on every run.</li>
     *   <li>Downloads go straight into {@code downloadDir}, without a "Save as" dialog.</li>
     * </ul>
     */
    private static Map<String, Object> chromiumPrefs(Path downloadDir) {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        if (downloadDir != null) {
            prefs.put("download.default_directory", downloadDir.toAbsolutePath().toString());
            prefs.put("download.prompt_for_download", false);
            prefs.put("download.directory_upgrade", true);
            prefs.put("plugins.always_open_pdf_externally", true);
        }
        return prefs;
    }
}
