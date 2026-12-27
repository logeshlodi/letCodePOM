package io.github.logeshlodi.letcode.driver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import io.github.logeshlodi.letcode.config.Config;
import io.github.logeshlodi.letcode.base.Browser;
import org.openqa.selenium.WebDriver;

/**
 * Holds one WebDriver per test thread.
 *
 * <p>Why a ThreadLocal: when TestNG runs tests in parallel, each thread needs its own browser.
 * A plain static field would be shared, so one test would type into another test's browser.
 * A ThreadLocal gives every thread its own slot while keeping the code as simple as a static.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<Path> DOWNLOADS = new ThreadLocal<>();

    private DriverManager() {
    }

    /** Starts the browser from the settings for this thread, and returns it. */
    public static WebDriver start() {
        return start(Config.browser());
    }

    /** Starts the given browser for this thread, and returns it. */
    public static WebDriver start(Browser browser) {
        if (DRIVER.get() != null) {
            throw new IllegalStateException("A browser is already running on this thread. Call quit() first.");
        }
        Path downloads = newDownloadFolder();
        WebDriver driver = DriverFactory.create(browser, downloads);
        DRIVER.set(driver);
        DOWNLOADS.set(downloads);
        return driver;
    }

    /** The folder this thread's browser saves downloads into. */
    public static Path downloadDirectory() {
        get(); // fails clearly if no browser is running
        return DOWNLOADS.get();
    }

    private static Path newDownloadFolder() {
        Path folder = Path.of(Config.get("download.dir", "target/downloads"), UUID.randomUUID().toString());
        try {
            return Files.createDirectories(folder).toAbsolutePath();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create download folder " + folder, e);
        }
    }

    /** The browser for this thread. Throws if no browser was started on this thread. */
    public static WebDriver get() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No browser is running on this thread. Call DriverManager.start() first.");
        }
        return driver;
    }

    /** {@code true} when this thread has a running browser. */
    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    /** Closes this thread's browser, if any, and clears the slot so the thread can be reused. */
    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
                DOWNLOADS.remove();
            }
        }
    }
}
