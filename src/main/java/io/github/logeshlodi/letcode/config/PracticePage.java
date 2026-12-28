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
    SHADOW_DOM("shadow.html", Live.letcode("shadow")),

    // Dec 2026: the rest of the letcode.in workspace, and pages from other well-known practice
    // sites for the controls letcode.in has no page for (see docs/controls.md). These have no
    // local copy (null): they always open the live site, and their tests are in the "live-only"
    // group, which the offline build leaves out.
    FIND_ELEMENTS(null, Live.letcode("elements")),
    SORTABLE(null, Live.letcode("sortable")),
    SELECTABLE(null, Live.letcode("selectable")),
    SLIDER(null, Live.letcode("slider")),
    ADVANCED_TABLE(null, Live.letcode("advancedtable")),
    CALENDAR(null, Live.letcode("calendar")),
    FORMS(null, Live.letcode("forms")),
    HOVERS(null, Live.site("live.theInternet.url", "hovers")),
    CONTEXT_MENU(null, Live.site("live.theInternet.url", "context_menu")),
    KEY_PRESSES(null, Live.site("live.theInternet.url", "key_presses")),
    INFINITE_SCROLL(null, Live.site("live.theInternet.url", "infinite_scroll")),
    DYNAMIC_LOADING(null, Live.site("live.theInternet.url", "dynamic_loading/2")),
    DYNAMIC_CONTROLS(null, Live.site("live.theInternet.url", "dynamic_controls")),
    ENTRY_AD(null, Live.site("live.theInternet.url", "entry_ad")),
    BASIC_AUTH(null, Live.site("live.theInternet.url", "basic_auth")),
    STATUS_CODES(null, Live.site("live.theInternet.url", "status_codes")),
    BROKEN_IMAGES(null, Live.site("live.theInternet.url", "broken_images")),
    GEOLOCATION(null, Live.site("live.theInternet.url", "geolocation")),
    THE_INTERNET_HOME(null, Live.site("live.theInternet.url", "")),
    MOUSE_EVENTS(null, Live.site("live.testPages.url", "pages/interaction/javascript-events/")),
    CUSTOM_DROPDOWN(null, Live.site("live.jqueryUiDemos.url", "selectmenu/default.html")),
    AUTOCOMPLETE(null, Live.site("live.jqueryUiDemos.url", "autocomplete/default.html")),
    DATE_PICKER(null, Live.site("live.jqueryUiDemos.url", "datepicker/default.html")),
    TOOLTIP(null, Live.site("live.jqueryUiDemos.url", "tooltip/default.html"));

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

    /**
     * The address for the given environment. A page with no live site always opens locally, and a
     * page with no local copy always opens its live site.
     */
    public String url(boolean useLive) {
        if (!hasLocalCopy()) {
            return live.url();
        }
        return useLive && live != Live.NONE ? live.url() : localUrl();
    }

    /** False for the pages that exist only on a live site (Dec 2026 controls pages). */
    public boolean hasLocalCopy() {
        return localFile != null;
    }

    /** The address of the local copy, on the built-in practice server. */
    public String localUrl() {
        if (!hasLocalCopy()) {
            throw new IllegalStateException(name() + " has no local copy; it opens " + live.url());
        }
        return LocalPracticeServer.baseUrl() + localFile;
    }

    /**
     * Where the live copy of a page is: a full address in the settings, a path on letcode.in, or a
     * path on another site whose base address is in the settings.
     */
    private record Live(String configKey, String path) {

        static final Live NONE = new Live(null, null);

        static Live config(String key) {
            return new Live(key, null);
        }

        static Live letcode(String path) {
            return new Live("live.letcode.url", path);
        }

        static Live site(String baseKey, String path) {
            return new Live(baseKey, path);
        }

        String url() {
            String base = Config.get(configKey);
            return path == null ? base : base.replaceAll("/+$", "") + "/" + path;
        }
    }
}
