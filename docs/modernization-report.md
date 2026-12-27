# Modernization and validation report

**Date:** 2026-12-23 · **Baseline:** `master` at `2615cec` (before PR 4) · **Delivered in:** PR 4, PR 5, PR 6 and the phase 4 documentation PR

Paths and class names in this report are as they were on that date. The later renames to the shared naming convention are listed in [migration-notes.md](migration-notes.md).

## Executive summary

On the baseline the project was a 2021 course exercise that no longer ran. `mvn test` failed
before running a test, because Surefire pointed at a `TestNG.xml` that did not exist. The tests
were in `src/main/java`, the main test site (phptravels.net) now blocks automated browsers,
letcode.in's login page is gone, and the repo held generated reports, Eclipse files, a browser
extension binary and another person's demo login.

The modernization kept the course's learning flow and wrapper-method style, and built around it:
a current toolchain, offline practice pages so every test runs without the internet, eleven new
modules on the letcode.in practice workspace, plain page objects next to the course style, and the
retry, reporting, parallel and Grid features a company framework has.

| Area | Before | After | Main reason |
| --- | --- | --- | --- |
| Learning quality | 45 | 88 | 17 ordered modules with exercises; the original course flow kept |
| Enterprise readiness | 25 | 85 | Config from env, driver factory, ThreadLocal, Grid, retry, Allure, CI on 3 workflows |
| Interview readiness | 20 | 87 | Per-module questions at 3 levels, scenarios, mistakes, trade-offs |
| Code quality | 40 | 84 | Explicit waits, no nulls, no static driver, AssertJ, no Windows-only paths |
| Maintainability | 30 | 86 | Wrapper, Dependabot, no generated or IDE files, offline tests |
| Documentation | 10 | 90 | README, roadmap, interview prep, enterprise notes, set-up guide, changelog |
| **Overall** | **28/100** | **87/100** | |

Scores are a reviewer's judgement against the goals in the modernization brief, not a tool metric.

## Validation results

| Check | Result |
| --- | --- |
| `./mvnw verify` on GitHub Actions, Java 25, Ubuntu and Windows | **63 tests, 0 failures, 1 skip** (the skip is the deliberate first attempt in `RetryTest`) |
| `./mvnw verify -Plive` against letcode.in, the-internet and demoqa | **43 tests, 0 failures**, no retries needed (2026-12-23) |
| Selenium Grid 4.55.0 in Docker, Chrome | **44 browser tests, 0 failures** (the first try stopped on a Maven Central rate limit before any test ran; the re-run passed) |
| Selenium Grid 4.55.0 in Docker, Firefox | **44 browser tests, 0 failures** |
| Allure HTML report | Built by `npx allure@3.34.1` and published as a CI artifact |
| Dependency review | Passed |
| Browser-free tests in the sandbox, JDK 21 | 19 tests pass with `-Dmaven.compiler.release=21`; no Java 22+ language feature is used |
| Browser tests in the sandbox | **Not run here** (no browser or Docker daemon, and the demo sites are unreachable). Every browser result above comes from GitHub Actions. |

External sites (checked 2026-12-23): letcode.in is up, but `/signin` returns 404. phptravels.net
answers automated browsers with a Cloudflare check. Google search answers them with bot checks.
the-internet.herokuapp.com and demoqa.com are up.

## File-by-file review

| File (baseline) | Purpose | Problems found | Change and reason | Breaking? |
| --- | --- | --- | --- | --- |
| `pom.xml` | Build | Java 1.8; Surefire pointed at a missing suite file; 3 unused libraries | Java 25, current versions, JUnit Platform runner, wrapper, profiles | Yes: JDK 25 needed |
| `seleniumBase/SeleniumBase.java` | Course wrapper methods | `element()` returned `null`; mixed implicit and explicit waits | Explicit waits; clear exceptions; logging kept | No |
| `seleniumBase/SeleniumAPI.java` | Wrapper interface | None serious | Kept, with the course credit | No |
| `seleniumBase/LetCodeBase.java` | TestNG base class | Always Firefox on phptravels; static driver | Browser from settings; driver per thread; DataProvider kept | Behaviour |
| `seleniumBase/Browser.java`, `Locators.java` | Enums | Missing locator types | `partialLink`, `tagName` and `by()` added | No |
| `pages/LoginPage.java`, `DashBoardPage.java` | Page objects | Site gone; 300-second implicit waits | Retargeted to the-internet; fluent; explicit waits | Behaviour |
| `pages/ForgotPassWordPage.java` | Page object | Empty | Removed | No |
| `test/TC001Login.java` | Data-driven login | Excel read from a path relative to the working folder; workbook never closed | Classpath data; 3 rows | No |
| `test/TC002Login.java` | Login and logout | Passwords in Excel; never read them | Settings-based login with soft assertions | No |
| `assessment/Login.java` | Wrapper-style login | Another person's real demo login in the code | Public demo login from settings | No |
| `assessment/GoogleTest.java` | Search demo | Google's bot checks | Removed; `EditFieldTest` covers the same basics | No |
| `assessment/Transform.java` | CSS values | No assertions | `CssPropertiesTest` with assertions on a local page | No |
| `assessment/ReadProperties.java` | i18n | Windows path, prints only | `ReadPropertiesTest`, data-driven over 3 languages | No |
| `utils/ReadExcel.java`, `ExcelUtils.java` | Excel I/O | Files left open; Windows paths | try-with-resources; classpath; writes to `target/` | No |
| `utils/Report.java`, `AutomationReport.java` | ExtentReports | `main()` demo | Kept; demo became a test; listener adds screenshots | No |
| `testCases/RegisterStudentTest.java` | demoqa form | Wrote results into the committed file; modal timeouts | Page object, record for data, results to `target/` | No |
| `utilities/Constants.java` | Paths | Windows-only path | Removed | No |
| `testng_Main.xml`, `testng_Test.xml` | Suites | Not used by the build | Moved to `src/test/resources/suites`, runnable with `exec:exec` | No |
| `locators.properties` | Settings | Real email and password | Removed; `config.properties` has no secrets | No |
| `data/*.xlsx`, `testData/TestData.xlsx` | Test data | Passwords; personal details | Regenerated with neutral sample data | No |
| `Extension/AdblockPlus.crx` | Browser extension | Third-party binary | Removed; advert hosts are blocked by a browser flag | No |
| `test-output/`, `TestReport.html`, `.classpath`, `.project`, `.settings/` | Generated and IDE files | Should not be committed | Removed; `.gitignore` added | No |

New since the baseline: `config/` (settings, local server, page catalogue), `driver/` (factory and
per-thread manager), `pages/practice/` (11 page objects), `learning/` (11 modules, 33 tests),
`retry/`, `support/Html5DragAndDrop`, 20 local practice pages, the Grid compose file, three
workflows and Dependabot.

## Dependency report

| Dependency | Before | After | Note |
| --- | --- | --- | --- |
| Java | 1.8 | 25 | Current LTS |
| Selenium | 4.19.1 | 4.55.0 | Selenium Manager replaces WebDriverManager |
| TestNG | 7.9.0 | 7.13.0 | Run through testng-engine 1.1.0 on the JUnit Platform 6.1.3 |
| AssertJ | none | 3.27.7 | TestNG 7.13 deprecates its own `Assert` |
| Apache POI | 5.4.0 | 6.0.1 | |
| ExtentReports | 5.0.8 | 5.1.2 | |
| Log4j | 2.26.1 | 2.26.1 | Already current |
| Allure | none | 3.2.0 | `allure-jupiter` and `allure-java-commons` |
| WebDriverManager | 6.1.0 | removed | Built into Selenium |
| AShot | 1.5.4 | removed | Unused, unmaintained |
| commons-io | 2.18.0 | removed | Unused |
| Surefire | 3.2.5 | 3.7.0 | Suite XML support dropped in 3.6; tests chosen by groups |
| Compiler / Enforcer | 3.13.0 / none | 3.16.0 / 3.7.0 | Enforcer checks Java and Maven versions |
| Maven | any installed | wrapper, 3.10.3 | |

Dependabot checks Maven and GitHub Actions weekly; the dependency-review workflow checks each
pull request.

## Code quality report

- No `Thread.sleep` and no implicit waits; every wait is explicit and named.
- No `null` returns from element lookups; failures say what was being waited for.
- No static WebDriver; one driver per thread, closed in tear-down.
- No hard-coded paths; files come from the classpath or `java.nio.file.Path`.
- AssertJ everywhere, with soft assertions where a journey checks several things.
- The build compiles with `-Xlint:all` and shows no warnings; the one raw-type warning from TestNG's
  own interface is suppressed, with the reason in a comment.
- Not added: Checkstyle or SpotBugs. They are in RestAssuredFramework_Project and are a good next step here.

## Compatibility report

| Area | Status |
| --- | --- |
| Operating systems | Linux and Windows in CI; macOS expected to work (no OS-specific code) |
| Browsers | Chrome (CI), Firefox (Grid CI), Edge (supported by the factory, not run in CI) |
| Java | 25 required by the enforcer; the code also compiles on 21 |
| IDEs | IntelliJ and Eclipse, with the TestNG plugin for suite files |
| Selenium Grid | 4.55.0 in Docker; any Grid 4 or cloud grid through `grid.url` |
| Running suites with `mvn test` | Not possible since Surefire 3.6; use `exec:exec -Dsuite=...` or the IDE |

## Risk report

| Risk | Likelihood | Effect | Mitigation |
| --- | --- | --- | --- |
| A public demo site changes or goes down | High | Live tests fail | Offline copies run in every build; the live workflow is informational and runs weekly |
| Maven Central rate-limits CI | Medium | A job fails before tests run | Re-run the job; the Maven cache reduces downloads |
| Local page copies drift from the real pages | Medium | Offline passes, live fails | The live run on every pull request shows the drift |
| JDK 25 not installed on a learner's machine | Medium | Build stops at the enforcer | Setup guide; error message names the version |
| Old credentials and the extension remain in Git history | Low | Visible to anyone who reads history | The demo login was the course author's public demo; rewriting history is the owner's decision |
| Retries hide a flaky test | Low | Flakes go unnoticed | Retries are off by default and logged when on |

## Future improvements

1. Add modules for the remaining letcode.in pages: calendar, forms, slider, sortable, selectable and the advanced table.
2. Add Checkstyle and SpotBugs to `verify`, as in RestAssuredFramework_Project.
3. Create test data through an API before UI tests.
4. Add axe-core accessibility checks to a few pages.
5. Run Edge in CI, and try a cloud grid through `grid.url`.
6. Port two modules to Playwright for comparison.
