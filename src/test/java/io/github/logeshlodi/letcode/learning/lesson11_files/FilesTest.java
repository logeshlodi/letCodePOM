package io.github.logeshlodi.letcode.learning.lesson11_files;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.github.logeshlodi.letcode.driver.DriverManager;
import io.github.logeshlodi.letcode.pages.practice.FilePage;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

/** Module 11: upload with sendKeys(path), download into a folder the browser was told to use. */
public class FilesTest extends LetCodeBase {

    @Test(groups = {"ui", "live"}, description = "Upload a file through the file input")
    public void upload() throws IOException {
        Path file = Files.createDirectories(Path.of("target", "uploads")).resolve("resume.txt");
        Files.writeString(file, "A practice resume for the upload lesson.");

        assertThat(new FilePage(driver()).open().upload(file)).isEqualTo("Selected File: resume.txt");
    }

    @Test(groups = {"ui", "live"}, description = "Download a file and check it arrived")
    public void download() throws IOException {
        Path folder = DriverManager.downloadDirectory();
        Path downloaded = new FilePage(driver()).open().download("txt", "sample.txt", folder);
        assertThat(Files.readString(downloaded)).isNotBlank();
    }
}
