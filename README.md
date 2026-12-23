# letCodePOM

[![CI](https://github.com/logeshlodi/letCodePOM/actions/workflows/ci.yml/badge.svg)](https://github.com/logeshlodi/letCodePOM/actions/workflows/ci.yml)
[![Live demo sites](https://github.com/logeshlodi/letCodePOM/actions/workflows/live-sites.yml/badge.svg)](https://github.com/logeshlodi/letCodePOM/actions/workflows/live-sites.yml)
![Java 25](https://img.shields.io/badge/Java-25-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow)

A learning and interview-preparation repository for **Selenium WebDriver with Java, TestNG and the
Page Object Model**, started in 2021 on the [LetCode with Koushik](https://letcode.in) course and
modernized in 2026.

> The full guide (learning roadmap, every module, interview questions and the validation report)
> arrives in later phases. This page covers setting up and running the project.

## Quick start

You need **JDK 25** and **Chrome**, Firefox or Edge. Maven is not needed: the wrapper (`mvnw`) downloads it.

```bash
cd letCodePOM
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
| Extent report (with a screenshot for each failure) | `letCodePOM/target/extent-report/index.html` |
| Surefire XML and text results | `letCodePOM/target/surefire-reports/` |
| Log file | `letCodePOM/target/logs/test-run.log` |
| Student registration results (PASS or FAIL per row) | `letCodePOM/target/test-results/StudentData-results.xlsx` |

### Running a TestNG suite XML file

Surefire 3.6 and later runs TestNG on the JUnit Platform, which selects tests by class and group
instead of by suite file. The suite files in `src/test/resources/suites` still work from the IDE
(right-click > Run) and through the TestNG launcher:

```bash
./mvnw test-compile exec:exec                      # regression.xml
./mvnw test-compile exec:exec -Dsuite=testng_Main  # login page-object tests
./mvnw test-compile exec:exec -Dsuite=live -Denv=live
```

## Settings

Every setting is in `letCodePOM/src/main/resources/config.properties`, and each one can be overridden
by a `-D` system property or an environment variable (`grid.url` is read from `GRID_URL`). Real
secrets belong in environment variables or your CI's secret store, never in a committed file.

| Setting | Default | Meaning |
| --- | --- | --- |
| `env` | `local` | `local` = practice pages inside the repo, `live` = real websites |
| `browser` | `chrome` | `chrome`, `firefox` or `edge` |
| `headless` | `false` | `true` hides the browser; always on when the `CI` variable is set |
| `grid.url` | empty | a Selenium Grid address, for example `http://localhost:4444` |
| `timeout.explicit` | `10` | seconds an explicit wait waits |

## Practice sites

| Example | Live site | Local copy |
| --- | --- | --- |
| Edit fields (basics) | [letcode.in/edit](https://letcode.in/edit) | `practice-site/edit.html` |
| Login page objects | [the-internet.herokuapp.com/login](https://the-internet.herokuapp.com/login) | `practice-site/login.html` |
| Data-driven form | [demoqa.com practice form](https://demoqa.com/automation-practice-form) | `practice-site/student-form.html` |
| Attributes and CSS | none | `practice-site/css-properties.html` |

The local copies keep the element ids of the real pages, so one page object works against both,
and the default build never depends on someone else's website being up.

## What changed in 2026

See [MIGRATION.md](MIGRATION.md) for every moved, renamed or removed file and the reason for each.

## Credits and licence

MIT licence, see [LICENSE](LICENSE). The wrapper-method design (`SeleniumAPI` and `SeleniumBase`)
and the original exercises follow the LetCode with Koushik Selenium course by Koushik Chatterjee.
The practice pages are simplified local copies for offline testing; the real pages belong to
letcode.in, the-internet (Elemental Selenium and Sauce Labs) and demoqa.com (ToolsQA).
