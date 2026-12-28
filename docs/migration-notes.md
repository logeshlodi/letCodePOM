# Migration notes: phase 1 (foundation)

What changed when the 2021–2024 project was modernized, and why. Paths are relative to the repository root (the project sat in a `letCodePOM/` subfolder until December 2026).

## Build

| Before | After | Why |
| --- | --- | --- |
| Java 1.8 | Java 25 (current LTS) | Java 8 is long past free public updates; records, switch expressions and `var` make examples shorter |
| No Maven wrapper | `mvnw` / `mvnw.cmd` (Maven 3.10.3) | Everyone builds with the same Maven version, no install needed |
| Selenium 4.19.1 | 4.55.0 | Current release |
| TestNG 7.9.0 | 7.13.0 | Current release |
| TestNG `Assert` | AssertJ 3.27.7 | TestNG 7.13 deprecates `org.testng.Assert` and points to AssertJ |
| Apache POI 5.4.0 | 6.0.1 | Current release, same as the other learning repos |
| ExtentReports 5.0.8 | 5.1.2 | Current release |
| WebDriverManager 6.1.0 | removed | Selenium Manager (built into Selenium since 4.6) downloads drivers by itself |
| AShot 1.5.4 | removed | Unused, and unmaintained since 2018; Selenium takes element screenshots itself |
| commons-io 2.18.0 | removed | Unused |
| Surefire 3.2.5 pointing at a missing `TestNG.xml` | Surefire 3.7.0 on the JUnit Platform | `mvn test` used to fail before running anything |

## Files moved

| Before | After | Why |
| --- | --- | --- |
| `src/main/java/org/letcode/test/*` | `src/test/java/org/letcode/test/*` | Tests belong in the test source folder; the framework stays in `src/main/java` |
| `src/main/java/assessment/*` | `src/test/java/assessment/*` | Same |
| `src/main/java/utils/MyTest.java`, `AutomationReport.java` | `src/test/java/utils/MyTest.java`, `AutomationReportDemoTest.java` | Same; the `main()` method became a TestNG test |
| `src/test/java/utilities/ExcelUtils.java` | `src/main/java/utils/ExcelUtils.java` | Framework utility, next to `ReadExcel` |
| `data/TC001.xlsx`, `src/test/java/testData/TestData.xlsx` | `src/test/resources/testdata/TC001.xlsx`, `StudentData.xlsx` | Test data is a resource, read from the classpath on any OS |
| `letcodeEng.properties`, `letcodeFrench.properties` | `src/test/resources/i18n/letcode.properties`, `letcode_fr.properties` | Standard `ResourceBundle` names, so Java picks the language file itself |
| `testng_Main.xml`, `testng_Test.xml` | `src/test/resources/suites/` (plus `regression.xml`, `live.xml`) | All suite files in one place |
| `assessment/Transform.java` | `assessment/CssPropertiesTest.java` | Now a real test with assertions, on saucedemo.com and Selenium's formPage (local copies for the offline build) |
| `assessment/ReadProperties.java` | `assessment/ReadPropertiesTest.java` | Now a data-driven test over three languages |

## Files removed

| File | Why |
| --- | --- |
| `test-output/`, `TestReport.html` | Generated reports; they are rebuilt on every run and now go to `target/` |
| `.classpath`, `.project`, `.settings/` | Eclipse files; Eclipse, IntelliJ and VS Code all rebuild them from `pom.xml` |
| `Extension/AdblockPlus.crx` | A 2.7 MB third-party browser extension; the page object now clicks around adverts instead |
| `locators.properties` | Held another person's real email address and password (the LetCode author's demo login) |
| `data/TC002.xlsx` | Held passwords and was never actually read by TC002Login |
| `assessment/GoogleTest.java` | Google answers automated browsers with bot checks; replaced by `EditFieldTest` on letcode.in |
| `utilities/Constants.java` | Only held a Windows-only path, now read from the classpath |
| `pages/ForgotPassWordPage.java` | An empty class; the new login site has no forgotten-password link |

The removed credentials and binaries still exist in the repository's git history. Removing them
from history means rewriting it, which is a separate decision.

## Behaviour

| Before | After | Why |
| --- | --- | --- |
| `LetCodeBase` always started Firefox on phptravels.net | The browser comes from settings; each page object opens its own page | phptravels.net now blocks automated browsers (Cloudflare) |
| `assessment/Login.java` logged in to letcode.in | Logs in to the-internet's login page | letcode.in's login page no longer exists (404) |
| Implicit wait plus explicit waits; 300-second implicit waits set inside page methods | Explicit waits only | Mixing the two makes wait times unpredictable |
| `element()` printed an error and returned `null` | Waits, then throws a clear `TimeoutException` | The old `null` caused NullPointerExceptions far from the real problem |
| One static `driver` field | One driver per thread (`DriverManager`) | Safe parallel runs |
| `RegisterStudentTest` wrote PASS/FAIL into the committed workbook | Writes to `target/test-results/` | The committed file no longer changes on every run |
| Windows-only paths (`src\\test\\java\\...`) | Classpath resources and `java.nio.file.Path` | Runs on Linux, macOS and Windows |

# Migration notes: phase 2 (learning modules)

| Change | Why |
| --- | --- |
| Local practice pages are served on `http://localhost:<free port>` instead of opened as `file:///` | Browsers lock file pages down: download links are ignored and frames and windows behave differently. The JDK's built-in HTTP server needs no install |
| Eleven new modules under `org.letcode.learning` (buttons to shadow DOM), each with a page object and a local copy of its letcode.in page | Follows the learning order of the letcode.in workspace |
| `DriverFactory` sets a per-browser download folder, and `LocalFileDetector` on a Grid | File download and upload lessons; uploads to a remote browser need the file sent to the node |
| New `support.Html5DragAndDrop` | Selenium's Actions cannot drive HTML5 drag and drop in Chrome |
| New suite `learning.xml` | Runs the modules in order from the IDE or the TestNG launcher |

The letcode.in page copies follow the site's own source, which Koushik Chatterjee publishes under
the MIT licence (github.com/ortoniKC/letcode-2025). The sample download files were written for
this repo, not copied.

# Migration notes: phase 3 (running at scale)

| Change | Why |
| --- | --- |
| New `retry.RetryAnalyzer` and `retry.RetryTransformer`, registered with the other listener | One place to switch retries on; off by default so failures stay real, one retry on the live run |
| Allure results from `allure-jupiter`, with screenshot and page HTML attached on failure | allure-testng would report each test several times under the JUnit Platform engine |
| Parallel mode and thread count are Maven properties (`parallel`, `threads`) | Tune or switch off parallel runs without editing the POM |
| New `docker/docker-compose-grid.yml` and `Selenium Grid` workflow | Runs every browser test on Grid 4 in Chrome and Firefox |
| `DriverFactory` asks a Grid for managed downloads, and `FilePage` fetches the file from the node | A download folder on the test machine means nothing to a browser on a node |
| Local practice server address is configurable (`practice.bind.address`, `practice.url.host`) | Browsers in containers cannot reach the test machine's `localhost` |


# Migration notes: shared naming convention (December 2026)

Every package, class, suite and document now follows the naming convention shared by all of
Logesh's learning repos. Paths in the sections above are as they were at the time. Behaviour,
URLs, locators and assertions did not change, and CI runs the same set of tests.

| Before | After | Why |
| --- | --- | --- |
| `org.letcode.*` (LetCode's own name) | `io.github.logeshlodi.letcode.*` | Every repo now lives under the owner's base package; the LetCode credit stays in the README and LICENSE |
| `org.letcode.seleniumBase` | `io.github.logeshlodi.letcode.base` | Packages are all lowercase |
| `utils` (main and test), `assessment` | `io.github.logeshlodi.letcode.utils`, `...letcode.assessment` | No loose top-level packages |
| `org.letcode.test` and `testCases` | `io.github.logeshlodi.letcode.tests` | Two folders with one purpose merged into one |
| `org.letcode.learning.m02_buttons` ... `m12_shadow_dom` | `...letcode.learning.lesson02_buttons` ... `lesson12_shadow_dom` | Lesson packages are `lessonNN_topic` in every repo |
| `TC001Login`, `TC002Login` | `LoginDataDrivenTest`, `LoginLogoutTest` | Class names say what they test and end in `Test`, so Surefire needs no special includes |
| `assessment.Login` | `assessment.LoginWrapperStyleTest` | Same |
| `DashBoardPage` | `DashboardPage` | "Dashboard" is one word |
| `utils.ReadExcel`, `utils.ReadExcelTest` | `utils.ExcelDataReader`, `utils.ExcelDataReaderTest` | A class name is a noun for what it is |
| `utils.Report`, `utils.MyTest` | `utils.ManualReportBase`, `utils.ManualReportTest` | Says it is the hand-written report base class and the test that uses it |
| `testdata/TC001.xlsx`, `testdata/StudentData.xlsx` | `testdata/login-data.xlsx`, `testdata/student-data.xlsx` | Data files are lowercase kebab-case; the code reads the new names |
| `suites/testng_Main.xml`, `suites/testng_Test.xml` | `suites/login.xml`, `suites/student-registration.xml` | Suite files are named for what they run |
| `MIGRATION.md`, `docs/LEARNING-ROADMAP.md`, `docs/INTERVIEW-PREP.md`, `docs/ENTERPRISE-PERSPECTIVE.md`, `docs/EXECUTION-AND-SETUP.md`, `docs/MODERNIZATION-REPORT.md` | `docs/migration-notes.md`, `docs/learning-roadmap.md`, `docs/interview-prep.md`, `docs/enterprise-notes.md`, `docs/setup-and-troubleshooting.md`, `docs/modernization-report.md` | Docs are lowercase kebab-case with the same names in every repo |
| Parameters such as `ele`, `i`, `type`, `value`, `x`, `y`, `c`, `desc` | `webElement`, `windowIndex`, `locatorType`, `locatorValue`, `xOffset`, `yOffset`, `column`, `testName` | Variable names say what they hold |
| groupId `org.letcode`, artifactId `letcode-pom` | groupId `io.github.logeshlodi`, artifactId `project-pom-letcode` | The artifactId is the repo's planned new name |

# Restored from the old version (December 2026)

A file-by-file check of the last pre-modernization commit (28114b1) and the `laptop-files` branch
against `main` found two small examples that the rewrite had dropped. They are back, in the current
layout, and run in CI with the other tests.

| Old example | Now | What it teaches |
| --- | --- | --- |
| `assessment/GoogleTest.java` (type a search, press ENTER) and `assessment/Login.java` (fields found by `name`) | `assessment/LoginWrapperStyleTest.loginWithEnterKey` | `type(element, text, Keys.ENTER)` and `Locators.name`; submitting a form from the keyboard |
| `assessment/ReadProperties.java` (plain `Properties.load` + `getProperty`) | `assessment/ReadPropertiesTest.plainPropertiesFile` | The simplest way to read a properties file, before ResourceBundle |

Deliberately not restored: the committed demo logins (`locators.properties`, `data/TC002.xlsx`,
the typed email and password in `Login.java`), the Adblock Plus extension file, generated reports
(`test-output/`, `TestReport.html`), Eclipse files, and the phptravels.net and google.com targets,
which now block automated browsers. Every other old test, suite, data file and helper is on `main`
under the names in the tables above.

