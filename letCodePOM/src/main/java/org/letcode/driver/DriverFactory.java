package org.letcode.driver;

import java.net.URL;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.letcode.config.Config;
import org.letcode.seleniumBase.Browser;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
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
        return create(Config.browser());
    }

    /** A driver for the given browser, local or on a Selenium Grid depending on the settings. */
    public static WebDriver create(Browser browser) {
        boolean headless = Config.headless();
        Capabilities options = options(browser, headless);
        Optional<URL> grid = Config.gridUrl();

        WebDriver driver;
        if (grid.isPresent()) {
            LOG.info("Starting {} on Selenium Grid {} (headless={})", browser, grid.get(), headless);
            driver = new RemoteWebDriver(grid.get(), options);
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

    static Capabilities options(Browser browser, boolean headless) {
        return switch (browser) {
            case CHROME -> {
                ChromeOptions chrome = new ChromeOptions();
                chrome.addArguments("--window-size=1920,1080", "--disable-search-engine-choice-screen");
                if (headless) {
                    chrome.addArguments("--headless=new");
                }
                yield chrome;
            }
            case EDGE -> {
                EdgeOptions edge = new EdgeOptions();
                edge.addArguments("--window-size=1920,1080");
                if (headless) {
                    edge.addArguments("--headless=new");
                }
                yield edge;
            }
            case FIREFOX -> {
                FirefoxOptions firefox = new FirefoxOptions();
                firefox.addArguments("--width=1920", "--height=1080");
                if (headless) {
                    firefox.addArguments("-headless");
                }
                yield firefox;
            }
        };
    }
}
