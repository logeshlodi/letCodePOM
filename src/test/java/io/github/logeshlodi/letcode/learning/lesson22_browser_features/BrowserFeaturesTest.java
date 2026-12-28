package io.github.logeshlodi.letcode.learning.lesson22_browser_features;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import io.github.logeshlodi.letcode.base.LetCodeBase;
import io.github.logeshlodi.letcode.config.PracticePage;
import io.github.logeshlodi.letcode.pages.practice.BasicAuthPage;
import io.github.logeshlodi.letcode.pages.practice.GeolocationPage;
import io.github.logeshlodi.letcode.pages.practice.LinksAndImagesPage;
import io.github.logeshlodi.letcode.support.BrowserFeatures;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Module 22: what the browser does around the page: HTTP basic authentication, cookies, local
 * storage, screenshots, broken links and images, a made-up location and the notification
 * permission (the-internet.herokuapp.com). Location and permissions use the Chrome DevTools
 * Protocol, so they run in Chrome and Edge and skip in Firefox.
 * Dec 2026: added with the controls lessons ("live-only": no local copy).
 */
public class BrowserFeaturesTest extends LetCodeBase {

    private static final String ORIGIN = "https://the-internet.herokuapp.com";

    @Test(groups = {"ui", "live", "live-only"}, description = "HTTP basic authentication through the address")
    public void basicAuth() {
        // The-internet's home page prints this practice login: admin / admin.
        assertThat(new BasicAuthPage(driver()).openAs("admin", "admin").message())
                .startsWith("Congratulations! You must have the proper credentials.");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Add, read and delete a cookie")
    public void cookies() {
        driver().get(PracticePage.THE_INTERNET_HOME.url());
        driver().manage().addCookie(new Cookie("lesson", "cookies"));

        assertThat(driver().manage().getCookieNamed("lesson").getValue()).isEqualTo("cookies");
        driver().manage().deleteCookieNamed("lesson");
        assertThat(driver().manage().getCookieNamed("lesson")).isNull();
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Local storage survives a reload")
    public void localStorage() {
        driver().get(PracticePage.THE_INTERNET_HOME.url());
        BrowserFeatures.setLocalStorage(driver(), "lesson", "storage");

        driver().navigate().refresh();

        assertThat(BrowserFeatures.localStorage(driver(), "lesson")).isEqualTo("storage");
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Screenshot of the page and of one element")
    public void screenshots() throws IOException {
        driver().get(PracticePage.THE_INTERNET_HOME.url());
        Path folder = Files.createDirectories(Path.of("target", "screenshots"));

        Path page = Files.copy(((TakesScreenshot) driver()).getScreenshotAs(OutputType.FILE).toPath(),
                folder.resolve("lesson22-page.png"), StandardCopyOption.REPLACE_EXISTING);
        Path heading = Files.copy(driver().findElement(By.tagName("h1")).getScreenshotAs(OutputType.FILE).toPath(),
                folder.resolve("lesson22-heading.png"), StandardCopyOption.REPLACE_EXISTING);

        assertThat(Files.size(page)).isPositive();
        assertThat(Files.size(heading)).isPositive().isLessThan(Files.size(page));
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Find the broken links by their HTTP status")
    public void brokenLinks() {
        LinksAndImagesPage page = new LinksAndImagesPage(driver()).open(PracticePage.STATUS_CODES);

        assertThat(page.contentLinkStatuses())
                .containsEntry("200", 200).containsEntry("301", 301).containsEntry("404", 404).containsEntry("500", 500);
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Find the broken images")
    public void brokenImages() {
        LinksAndImagesPage page = new LinksAndImagesPage(driver()).open(PracticePage.BROKEN_IMAGES);

        assertThat(page.imageCount()).isEqualTo(3);
        assertThat(page.brokenImages()).hasSize(2);
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Give the page a made-up location")
    public void geolocation() {
        if (!BrowserFeatures.grantPermissions(driver(), ORIGIN, "geolocation")
                || !BrowserFeatures.fakeLocation(driver(), 12.9716, 77.5946)) {
            throw new SkipException("Location needs Chrome or Edge (CDP); this browser has none");
        }

        GeolocationPage page = new GeolocationPage(driver()).open().whereAmI();

        assertThat(page.latitude()).isEqualTo(12.9716);
        assertThat(page.longitude()).isEqualTo(77.5946);
    }

    @Test(groups = {"ui", "live", "live-only"}, description = "Allow browser notifications for a site")
    public void notificationPermission() {
        driver().get(PracticePage.THE_INTERNET_HOME.url());
        if (!BrowserFeatures.grantPermissions(driver(), ORIGIN, "notifications")) {
            throw new SkipException("Permissions need Chrome or Edge (CDP); this browser has none");
        }

        assertThat(((JavascriptExecutor) driver()).executeScript("return Notification.permission;")).isEqualTo("granted");
    }
}
