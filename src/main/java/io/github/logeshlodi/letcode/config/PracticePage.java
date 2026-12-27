package io.github.logeshlodi.letcode.config;

/**
 * Every page the tests open, with a local copy and (where one exists) a live website.
 *
 * <p>The local copies live in {@code src/test/resources/practice-site} and are served by
 * {@link LocalPracticeServer}. They mirror the element ids and behaviour of the real pages, so
 * one page object works against both, and the default build needs no internet. Demo websites
 * change, go down or add bot checks, and a learning repo should still run years later.
 * {@code -Denv=live} (or {@code -Plive}) switches to the real sites.
 *
 * <p>The letcode.in pages were copied from the site's own source, which Koushik Chatterjee
 * publishes under the MIT licence (github.com/ortoniKC/letcode-2025).
 */
public enum PracticePage {

    LOGIN("login.html", Live.config("live.login.url")),
    EDIT("edit.html", Live.config("live.edit.url")),
    STUDENT_FORM("student-form.html", Live.config("live.studentForm.url")),
    /**
     * The saucedemo.com login button, for getDomAttribute, getText and getCssValue. Was local only;
     * it now has its live page again, the one the original Transform.java used.
     */
    CSS_PROPERTIES("css-properties.html", Live.config("live.cssProperties.url")),
    /** Checkboxes on Selenium's own test page, for getDomAttribute versus getDomProperty. */
    CHECKBOX_PROPERTIES("checkbox-properties.html", Live.config("live.checkboxProperties.url")),

    // letcode.in practice workspace, in learning order
    BUTTONS("button.html", Live.letcode("button")),
    DROPDOWNS("dropdowns.html", Live.letcode("dropdowns")),
    RADIO("radio.html", Live.letcode("radio")),
    ALERTS("alert.html", Live.letcode("alert")),
    WAITS("waits.html", Live.letcode("waits")),
    FRAMES("frame.html", Live.letcode("frame")),
    WINDOWS("window.html", Live.letcode("window")),
    TABLES("table.html", Live.letcode("table")),
    DRAGGABLE("draggable.html", Live.letcode("draggable")),
    DROPPABLE("droppable.html", Live.letcode("droppable")),
    FILES("file.html", Live.letcode("file")),
    SHADOW_DOM("shadow.html", Live.letcode("shadow"));

    private final String localFile;
    private final Live live;

    PracticePage(String localFile, Live live) {
        this.localFile = localFile;
        this.live = live;
    }

    /** The address to open for the current environment. */
    public String url() {
        return url(Config.isLive());
    }

    /** The address for the given environment. A page with no live site always opens locally. */
    public String url(boolean useLive) {
        return useLive && live != Live.NONE ? live.url() : localUrl();
    }

    /** The address of the local copy, on the built-in practice server. */
    public String localUrl() {
        return LocalPracticeServer.baseUrl() + localFile;
    }

    /** Where the live copy of a page is: a full address in the settings, or a path on letcode.in. */
    private record Live(String configKey, String letcodePath) {

        static final Live NONE = new Live(null, null);

        static Live config(String key) {
            return new Live(key, null);
        }

        static Live letcode(String path) {
            return new Live(null, path);
        }

        String url() {
            return configKey != null ? Config.get(configKey) : Config.get("live.letcode.url") + "/" + letcodePath;
        }
    }
}
