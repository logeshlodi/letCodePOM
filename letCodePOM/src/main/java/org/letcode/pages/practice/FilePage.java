package org.letcode.pages.practice;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.letcode.config.PracticePage;
import org.letcode.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * letcode.in/file: upload by typing a path into the file input, and download into a known folder.
 *
 * <ul>
 *   <li>Upload: never click the "Choose file" button. That opens the operating system's dialog,
 *       which WebDriver cannot reach. {@code sendKeys(absolutePath)} on the input does the same job.
 *       On a Selenium Grid the file lives on your machine, not the node: DriverFactory sets a
 *       LocalFileDetector so Selenium sends it across.</li>
 *   <li>Download: DriverFactory tells the browser to save into a folder of its own without
 *       asking, so the test can wait for the file to appear there.</li>
 * </ul>
 */
public class FilePage extends BasePage {

    private final By upload = By.id("resume");
    private final By selectedFile = By.xpath("//p[starts-with(normalize-space(),'Selected File:')]");

    public FilePage(WebDriver driver) {
        super(driver);
    }

    public FilePage open() {
        driver.get(PracticePage.FILES.url());
        wait.until(d -> !d.findElements(upload).isEmpty());
        return this;
    }

    public String upload(Path file) {
        driver.findElement(upload).sendKeys(file.toAbsolutePath().toString());
        return text(selectedFile);
    }

    /**
     * Clicks a download link (id xls, pdf or txt) and waits until the finished file is in
     * {@code folder}. Chrome first writes "name.crdownload" and renames it when done, so the wait is
     * for the final name and a non-zero size.
     */
    public Path download(String linkId, String fileName, Path folder) {
        click(By.id(linkId));
        Path expected = folder.resolve(fileName);
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .withMessage(() -> "Download did not finish: " + expected + ". Folder holds " + list(folder)
                        + "; the browser is on " + driver.getCurrentUrl())
                .until(d -> isComplete(expected));
        return expected;
    }

    private static String list(Path folder) {
        try (var files = Files.list(folder)) {
            return files.map(f -> f.getFileName().toString()).toList().toString();
        } catch (IOException e) {
            return "(unreadable: " + e.getMessage() + ")";
        }
    }

    private static boolean isComplete(Path file) {
        try {
            return Files.exists(file) && Files.size(file) > 0;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
