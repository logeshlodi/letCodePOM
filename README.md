# project-pom-letcode

[![CI](https://github.com/logeshlodi/project-pom-letcode/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/project-pom-letcode/actions/workflows/ci.yml)
[![Selenium Grid](https://github.com/logeshlodi/project-pom-letcode/actions/workflows/grid.yml/badge.svg)](https://github.com/logeshlodi/project-pom-letcode/actions/workflows/grid.yml)
[![Live demo sites](https://github.com/logeshlodi/project-pom-letcode/actions/workflows/live-sites.yml/badge.svg)](https://github.com/logeshlodi/project-pom-letcode/actions/workflows/live-sites.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow)

A learning and interview-preparation repository for **Selenium WebDriver with Java, TestNG and the
Page Object Model**, started in 2021 on the [LetCode with Koushik](https://letcode.in) course and
modernized in 2026.

## Documentation

| Read this | For |
| --- | --- |
| [Learning roadmap](docs/learning-roadmap.md) | The 17 modules in order, each with an exercise and a "done when" check |
| [Interview preparation](docs/interview-prep.md) | Questions per module at three levels, scenarios, mistakes and trade-offs |
| [How to explain this repo in an interview](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview) | A two-minute answer, design choices, one problem solved and follow-up questions |
| [Enterprise perspective](docs/enterprise-notes.md) | How each topic shows up in a company framework |
| [Execution and set-up](docs/setup-and-troubleshooting.md) | Every command, how a run flows, IntelliJ and Eclipse, troubleshooting |
| [Modernization report](docs/modernization-report.md) | Scores, validation results, file-by-file review, dependency and risk reports |
| [Migration notes](docs/migration-notes.md) | Every moved, renamed or removed file, and why |
| [Changelog](CHANGELOG.md) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md) | Project housekeeping |

## Project structure

```
project-pom-letcode/
├── docker/docker-compose-grid.yml        Selenium Grid 4: hub, Chrome and Firefox nodes
├── src/main/java/io/github/logeshlodi/letcode/
│   ├── config/        Config (settings), PracticePage (page catalogue), LocalPracticeServer
│   ├── driver/        DriverFactory (builds browsers), DriverManager (one per thread)
│   ├── pages/         BasePage, LoginPage, DashboardPage, StudentRegistrationPage
│   │   └── practice/  one page object per letcode.in practice page
│   ├── base/          the course's wrapper-method framework (SeleniumAPI, SeleniumBase, LetCodeBase)
│   ├── report/        ExtentReports manager and the screenshot-on-failure listener
│   ├── retry/         RetryAnalyzer and the transformer that applies it
│   ├── support/       Html5DragAndDrop
│   └── utils/         Excel and report helpers (ExcelUtils, ExcelDataReader, ManualReportBase)
├── src/test/java/io/github/logeshlodi/letcode/
│   ├── learning/      modules 2 to 22 (lesson02_buttons ... lesson22_browser_features)
│   ├── tests/         LoginDataDrivenTest (data-driven), LoginLogoutTest (page objects), RegisterStudentTest (demoqa)
│   ├── assessment/    module 1 and the course's assessment exercises
│   └── utils/         Excel and report demos
└── src/test/resources/
    ├── practice-site/   local copies of the practice pages, served over http://localhost
    ├── testdata/        Excel files for the data-driven tests
    ├── suites/          TestNG suite XML files
    └── i18n/            property files for the language example
```

## Quick start

You need **JDK 25** and **Chrome**, Firefox or Edge. Maven is not needed: the wrapper (`mvnw`) downloads it.

```bash
./mvnw verify                    # every test, against the local practice pages (no internet)
./mvnw verify -Plive             # the same tests against the real demo websites
./mvnw verify -Dbrowser=firefox  # another browser (chrome | firefox | edge)
./mvnw verify -Dheadless=true    # no browser window (CI does this by itself)
./mvnw verify -Dtest.groups=unit # only the tests that need no browser
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

Reports after a run:

| Report | Where |
| --- | --- |
| Extent report (with a screenshot for each failure) | `target/extent-report/index.html` |
| Allure results (build the HTML with `npx allure generate`) | `target/allure-results/` |
| Surefire XML and text results | `target/surefire-reports/` |
| Log file | `target/logs/test-run.log` |
| Student registration results (PASS or FAIL per row) | `target/test-results/student-data-results.xlsx` |

### Running a TestNG suite XML file

Surefire 3.6 and later runs TestNG on the JUnit Platform, which selects tests by class and group
instead of by suite file. The suite files in `src/test/resources/suites` still work from the IDE
(right-click > Run) and through the TestNG launcher:

```bash
./mvnw test-compile exec:exec                      # regression.xml
./mvnw test-compile exec:exec -Dsuite=login  # login page-object tests
./mvnw test-compile exec:exec -Dsuite=live -Denv=live
```

## Settings

Every setting is in `src/main/resources/config.properties`, and each one can be overridden
by a `-D` system property or an environment variable (`grid.url` is read from `GRID_URL`). Real
secrets belong in environment variables or your CI's secret store, never in a committed file.

| Setting | Default | Meaning |
| --- | --- | --- |
| `env` | `local` | `local` = practice pages inside the repo, `live` = real websites |
| `browser` | `chrome` | `chrome`, `firefox` or `edge` |
| `headless` | `false` | `true` hides the browser; always on when the `CI` variable is set |
| `grid.url` | empty | a Selenium Grid address, for example `http://localhost:4444` |
| `timeout.explicit` | `10` | seconds an explicit wait waits |
| `retry.count` | `0` | extra attempts for a failed test (the live run uses `1`) |
| `parallel` / `threads` | `classes` / `3` | Maven properties: `-Dparallel=methods -Dthreads=4`, or `-Dparallel=none` |
| `practice.bind.address` / `practice.url.host` | `127.0.0.1` / `localhost` | where the local practice pages are served; see Selenium Grid |

## Practice sites

| Example | Live site | Local copy |
| --- | --- | --- |
| Edit fields (basics) | [letcode.in/edit](https://letcode.in/edit) | `practice-site/edit.html` |
| Login page objects | [the-internet.herokuapp.com/login](https://the-internet.herokuapp.com/login) | `practice-site/login.html` |
| Data-driven form | [demoqa.com practice form](https://demoqa.com/automation-practice-form) | `practice-site/student-form.html` |
| Attributes and CSS | [saucedemo.com login button](https://www.saucedemo.com/) and the checkboxes on [Selenium's formPage](https://www.selenium.dev/selenium/web/formPage.html) | `practice-site/css-properties.html`, `practice-site/checkbox-properties.html` |
| Learning modules 2 to 12 | [letcode.in workspace](https://letcode.in/test) | `practice-site/<page>.html` |
| Learning modules 13 to 18 (the rest of the workspace) | [letcode.in workspace](https://letcode.in/test): elements, sortable, selectable, slider, advancedtable, calendar, forms | none (live only) |
| Learning modules 17, 19 to 22 (controls letcode.in has no page for) | [the-internet.herokuapp.com](https://the-internet.herokuapp.com/), [Test Pages](https://testpages.eviltester.com/), [jQuery UI demos](https://jqueryui.com/resources/demos/) | none (live only) |

The local copies keep the element ids and behaviour of the real pages, so one page object works
against both, and the default build never depends on someone else's website being up. A tiny web
server built into the JDK serves them on `http://localhost` (a free port) the first time a test
asks for a page, so downloads, frames and windows behave as they do on a real site.

Modules 13 to 22 (Dec 2026) have no local copy: their pages always open the live site, and their
tests are also in the TestNG group `live-only`, which `./mvnw verify` leaves out so the offline build
stays offline. `./mvnw verify -Plive` and the "Live demo sites" workflow run them. Run one with
`./mvnw verify -Plive -Dtest=SliderTest`. [docs/controls.md](docs/controls.md) lists every control and
the module and site that covers it.

## Learning modules

Each module is a test class in `src/test/java/io/github/logeshlodi/letcode/learning`, with its page
object in `src/main/java/io/github/logeshlodi/letcode/pages/practice`. Run one module with
`./mvnw verify -Dtest=ButtonsTest`, or all of them in order with
`./mvnw test-compile exec:exec -Dsuite=learning`.

| # | Module | What it teaches |
| --- | --- | --- |
| 1 | `assessment.EditFieldTest` | Locators, sendKeys, clear, getDomProperty, isEnabled |
| 2 | `lesson02_buttons` | Navigation commands, getLocation, getSize, getCssValue, Actions click-and-hold |
| 3 | `lesson03_dropdowns` | Select by text, index and value; multiple selection |
| 4 | `lesson04_radio_and_checkbox` | isSelected, isEnabled, and finding a real bug |
| 5 | `lesson05_alerts` | switchTo().alert(): accept, dismiss, prompt; HTML modals |
| 6 | `lesson06_waits` | WebDriverWait and FluentWait instead of Thread.sleep |
| 7 | `lesson07_frames` | switchTo().frame, parentFrame, defaultContent, nested frames |
| 8 | `lesson08_windows` | Window handles, switching, close versus quit |
| 9 | `lesson09_tables` | Reading cells, summing a column, acting on a row, checking sorting |
| 10 | `lesson10_drag_and_drop` | Actions.dragAndDropBy, and HTML5 drag and drop through JavaScript |
| 11 | `lesson11_files` | Upload with sendKeys(path), download to a known folder |
| 12 | `lesson12_shadow_dom` | getShadowRoot for open roots; what closed roots mean |
| 13 | `lesson13_find_elements` | findElements, a list of links, an image that must have loaded |
| 14 | `lesson14_sortable_and_selectable` | HTML5 drag between two lists; Ctrl + click to select several |
| 15 | `lesson15_slider` | A range slider moved with the keyboard |
| 16 | `lesson16_advanced_table` | A paginated table: every page, page size, sorting, search |
| 17 | `lesson17_date_pickers` | A native date field (typed, or set with JavaScript) and a calendar widget |
| 18 | `lesson18_forms` | A whole form from Excel (form-data.xlsx), checked by the browser's own validation |
| 19 | `lesson19_mouse_and_keyboard` | Hover, right-click, double-click, special keys, scrolling and infinite scroll |
| 20 | `lesson20_custom_widgets` | A custom dropdown, an autocomplete and a tooltip (no Select class) |
| 21 | `lesson21_dynamic_content` | Waits for added, removed and enabled elements, and a pop-up modal |
| 22 | `lesson22_browser_features` | Basic auth, cookies, local storage, screenshots, broken links and images, location, notifications |

## Running at scale

### Parallel runs

Every test class gets its own browser on its own thread (`DriverManager` keeps one driver per
thread in a `ThreadLocal`), so the default build runs three classes at once. Change it with
`-Dparallel=methods|classes|none` and `-Dthreads=N`. The live run uses one browser at a time,
to be kind to the shared demo sites.

### Retry

`RetryTransformer` gives every test `RetryAnalyzer`, which retries a failed test up to
`retry.count` times. The default is 0, because a retry hides a flaky test instead of fixing it.
The live run sets 1, because public sites go slow or down now and then. Every retry is logged and
shows in the reports as a skipped first attempt.

### Allure report

Each run writes Allure results to `target/allure-results`, with the screenshot and page HTML
attached to every failed browser test. Build the report with the Allure 3 command line (Node.js):

```
npx allure generate target/allure-results -o target/allure-report
npx allure open target/allure-report
```

CI publishes it as the `allure-report` artifact. The ExtentReports HTML in `target/extent-report`
is still written too.

### Selenium Grid in Docker

```
docker compose -f docker/docker-compose-grid.yml up -d
./mvnw verify -Dtest.groups=ui -Dgrid.url=http://localhost:4444 -Dpractice.bind.address=0.0.0.0 -Dpractice.url.host=host.docker.internal
docker compose -f docker/docker-compose-grid.yml down
```

Add `-Dbrowser=firefox` for the Firefox node. The Grid console is at http://localhost:4444, and
http://localhost:7900 shows the Chrome node's screen while tests run. The two `practice.*`
settings are needed because a browser inside a container sees its own `localhost`, not yours.
Uploads work through `LocalFileDetector`, and downloads through Grid's managed downloads. The
`Selenium Grid` workflow runs every browser test this way in Chrome and Firefox.

## What changed in 2026

See [docs/migration-notes.md](docs/migration-notes.md) for every moved, renamed or removed file and the reason for each.

## Credits and licence

MIT licence, see [LICENSE](LICENSE). The wrapper-method design (`SeleniumAPI` and `SeleniumBase`)
and the original exercises follow the LetCode with Koushik Selenium course by Koushik Chatterjee.
The practice pages are simplified local copies for offline testing; the real pages belong to
letcode.in, the-internet (Elemental Selenium and Sauce Labs), demoqa.com (ToolsQA), saucedemo.com
(Sauce Labs) and the Selenium project's test pages (selenium.dev, Apache 2.0).
