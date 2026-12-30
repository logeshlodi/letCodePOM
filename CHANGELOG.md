# Changelog

All notable changes to this learning project. Dates are in YYYY-MM-DD.

## Unreleased

### Interview notes (December 29, 2026)

- Added "How to explain this repo in an interview" to `docs/interview-prep.md`: a two-minute
  answer, design choices with their trade-offs, one problem solved (STAR), follow-up questions and
  what to improve next. Linked from the README.

### Added
- Learning modules 13 to 22, one page object and test class each, so every common control has an
  example: the rest of the letcode.in workspace (elements, sortable, selectable, slider, advanced
  table, calendar, forms with `form-data.xlsx`), and from the-internet, Test Pages and jQuery UI's
  demos the controls letcode.in has no page for (hover, right- and double-click, keys, scrolling,
  custom dropdown, autocomplete, date picker widget, tooltip, dynamic content, pop-up modal, basic
  auth, cookies, local storage, screenshots, broken links and images, geolocation, notifications).
  They have no local copy: `PracticePage` opens their live site, and the new `live-only` group keeps
  them out of the offline build. `support/BrowserFeatures` wraps the Chrome DevTools calls.
  [docs/controls.md](docs/controls.md) lists every control with its module and site.

### Restored from the old version
- `assessment/LoginWrapperStyleTest.loginWithEnterKey`: the old `GoogleTest` typed text and pressed
  ENTER in one wrapper call (`type(element, text, Keys.ENTER)`) and the old `Login` found fields by
  `name`. Both ideas run again, on the login page (Google blocks automated browsers).
- `assessment/ReadPropertiesTest.plainPropertiesFile`: the old `ReadProperties` example that reads one
  key with plain `java.util.Properties`, next to the newer ResourceBundle version.

### Changed
- Renamed packages, classes, variables, suites, test data and docs to the naming convention shared by
  all the learning repos: base package `io.github.logeshlodi.letcode` (was `org.letcode` plus loose
  `utils`, `assessment` and `testCases`), `seleniumBase` to `base`, `mNN_topic` lessons to
  `lessonNN_topic`, every test class ending in `Test`, kebab-case docs (`MIGRATION.md` is now
  `docs/migration-notes.md`), and Maven coordinates `io.github.logeshlodi:project-pom-letcode`.
  Behaviour and the set of tests CI runs are unchanged. See `docs/migration-notes.md`.

## Every example runs on a live site (December 2026)

- `assessment/CssPropertiesTest` was the one browser test with no live page, so the live run never
  checked it. It now runs in the "live" group on the saucedemo.com login button (the page the
  original `Transform.java` used; the CSS check reads `cursor`, as saucedemo no longer sets
  `text-transform`) and on the checkboxes of Selenium's own `formPage.html`. Both pages are
  mirrored locally for the offline build.

## Project folder flattened (December 2026)

- The project files moved from the `letCodePOM/` subfolder to the repository root, so a clone opens
  straight into the project. CI, Dependabot, ignore rules and docs now use root paths.

## [2.0.0] - unreleased

The December 2026 modernization, delivered in four pull requests.

### Phase 4: documentation
- Learning roadmap, interview preparation per module, enterprise perspective, execution and IDE
  set-up guide, and a modernization and validation report (`docs/`).
- Issue and pull request templates, CODEOWNERS, security policy, contributing guide and this changelog.
- README: badges, documentation map and project structure.

### Phase 3: running at scale (PR 6)
- Retry analyzer applied to every test by an annotation transformer; off by default, one retry on live runs.
- Allure reports with the screenshot and page HTML attached on failure; CI publishes the HTML.
- Parallel mode and thread count as Maven properties.
- Selenium Grid 4 in Docker, with a workflow that runs every browser test in Chrome and Firefox;
  uploads and downloads work on the Grid.

### Phase 2: learning modules (PR 5)
- Eleven modules on the letcode.in practice pages: buttons, dropdowns, radio and checkbox, alerts,
  waits, frames, windows, tables, drag and drop, files and shadow DOM, each with a page object and
  a local copy of its page.
- Local practice pages are served over HTTP by a server built into the JDK.

### Phase 1: foundation (PR 4)
- Java 1.8 to Java 25; Selenium 4.19.1 to 4.55.0; TestNG 7.9.0 to 7.13.0; Maven wrapper.
- Tests moved to `src/test/java`; run on the JUnit Platform; AssertJ assertions.
- Configuration from system properties, environment variables and a file; a driver factory with one
  browser per thread; Selenium Manager instead of WebDriverManager.
- Explicit waits everywhere; page objects for the-internet login and demoqa's practice form.
- Removed generated reports, IDE files, a browser extension, a committed demo login and unused libraries.
- MIT licence with credits to the LetCode course; CI on Linux and Windows; live-site workflow; Dependabot.

## [0.0.1] - 2021

- First version, written while following the LetCode with Koushik Selenium course.
