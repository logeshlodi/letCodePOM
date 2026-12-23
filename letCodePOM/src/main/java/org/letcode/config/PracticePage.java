package org.letcode.config;

import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;

/**
 * Every page the tests open, with a local copy and (where one exists) a live website.
 *
 * <p>The local copies live in {@code src/test/resources/practice-site}. They mirror the
 * element ids of the real pages, so one page object works against both, and the default build
 * needs no internet. Demo websites change, go down or add bot checks, and a learning repo
 * should still run years later. {@code -Denv=live} (or {@code -Plive}) switches to the real sites.
 */
public enum PracticePage {

    LOGIN("login.html", "live.login.url"),
    EDIT("edit.html", "live.edit.url"),
    STUDENT_FORM("student-form.html", "live.studentForm.url"),
    /** Local only: a page made to show getDomAttribute, getDomProperty and getCssValue. */
    CSS_PROPERTIES("css-properties.html", null);

    private static final String FOLDER = "practice-site/";

    private final String localFile;
    private final String liveUrlKey;

    PracticePage(String localFile, String liveUrlKey) {
        this.localFile = localFile;
        this.liveUrlKey = liveUrlKey;
    }

    /** The address to open for the current environment. */
    public String url() {
        return url(Config.isLive());
    }

    /** The address for the given environment. A page with no live site always opens locally. */
    public String url(boolean live) {
        return live && liveUrlKey != null ? Config.get(liveUrlKey) : localUrl();
    }

    /**
     * A file:/// address for the local copy. Going through {@link Path} gives the form browsers
     * expect on every OS, for example file:///D:/repo/... on Windows.
     */
    public String localUrl() {
        URL resource = PracticePage.class.getClassLoader().getResource(FOLDER + localFile);
        if (resource == null) {
            throw new IllegalStateException("Local practice page not found on the classpath: " + FOLDER + localFile);
        }
        try {
            return Path.of(resource.toURI()).toUri().toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Bad practice page location: " + resource, e);
        }
    }
}
