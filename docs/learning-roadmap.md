# Learning roadmap

Work through the stages in order. Each module has a runnable class, something to learn, a small
exercise and a "done when" check. Run one module with
`./mvnw verify -Dtest=<ClassName>` from the `project-pom-letcode` folder.

A habit for every module: run it, then break one expectation on purpose and read the failure. Knowing
what a failure looks like is half of debugging UI tests.

Interview questions for each module are in [interview-prep.md](interview-prep.md), and how each topic
shows up in company projects is in [enterprise-notes.md](enterprise-notes.md).

## Stage 0: Set-up

- Install JDK 25 and Google Chrome, clone the repo, run `./mvnw verify` in `project-pom-letcode`
  (see [setup-and-troubleshooting.md](setup-and-troubleshooting.md) for IntelliJ and Eclipse).
- **Done when:** the build ends with `Tests run: 63, Failures: 0` (one skip is the deliberate retry demo).

## Stage 1: Selenium foundations

### 1. Locators and element basics (`assessment.EditFieldTest`)
- Learn: `findElement`, every `By` strategy, `sendKeys`, `clear`, `getDomProperty("value")`, `isEnabled`, read-only fields.
- Exercise: add a test that finds the "Append" field by CSS and by XPath, and checks both find the same element.
- **Done when:** you can explain why `getText()` returns nothing for an input.

### 2. Buttons, navigation and Actions (`lesson02_buttons.ButtonsTest`)
- Learn: `navigate().back()`, `getLocation`, `getSize`, `getCssValue`, `Actions.clickAndHold`.
- Exercise: read the "What is my color?" button's text colour as well as its background, and assert they differ.
- **Done when:** you can say when `Actions` is needed and when `click()` is enough.

### 3. Dropdowns (`lesson03_dropdowns.DropdownsTest`)
- Learn: `Select` by text, index and value; `isMultiple`; reading all options.
- Exercise: print every language option and assert the list is not empty and has no duplicates.
- **Done when:** you can handle a dropdown that is not a `<select>`.

### 4. Radio buttons and checkboxes (`lesson04_radio_and_checkbox.RadioAndCheckboxTest`)
- Learn: `isSelected`, `isEnabled`, groups by `name`, and writing a test that finds a bug (`findTheBug`).
- Exercise: write a `setChecked(boolean)` helper and use it twice in a row.
- **Done when:** you can explain why the "bug" radios are not one group.

### 5. Alerts and modals (`lesson05_alerts.AlertsTest`)
- Learn: `switchTo().alert()`: accept, dismiss, `sendKeys` to a prompt; HTML modals are not alerts.
- Exercise: assert the confirm dialog's text before dismissing it.
- **Done when:** you can tell a native alert from an HTML modal by looking at the page source.

### 6. Waits (`lesson06_waits.WaitsTest`)
- Learn: `WebDriverWait`, `ExpectedConditions`, `FluentWait`, lambda conditions; why not `Thread.sleep`.
- Exercise: replace the condition in `explicitWait` with a lambda that waits for the alert text.
- **Done when:** you can explain why mixing implicit and explicit waits is a bad idea.

## Stage 2: Harder pages

### 7. Frames (`lesson07_frames.FramesTest`)
- Learn: `switchTo().frame`, `parentFrame`, `defaultContent`, nested frames.
- Exercise: read a value from the inner frame, then type it into the outer frame.
- **Done when:** your page-object methods always leave the driver on the main page.

### 8. Windows and tabs (`lesson08_windows.WindowsTest`)
- Learn: window handles, switching, `close` vs `quit`, `newWindow(WindowType.TAB)`.
- Exercise: open a new tab yourself, load the dropdowns page, close it and return.
- **Done when:** you never rely on the order of `getWindowHandles()`.

### 9. Web tables (`lesson09_tables.TablesTest`)
- Learn: rows and cells, acting on one row, summing a column, checking sorting.
- Exercise: return the table as a `List` of records and assert on it with AssertJ.
- **Done when:** none of your table code uses a fixed row number.

### 10. Drag and drop (`lesson10_drag_and_drop.DragAndDropTest`)
- Learn: `dragAndDropBy`, `dragAndDrop`, and why HTML5 drag and drop needs JavaScript events (`support.Html5DragAndDrop`).
- Exercise: drag the box by an offset and assert its new position changed by about that much.
- **Done when:** you can explain why `Actions` does nothing on an HTML5 drop zone.

### 11. Files (`lesson11_files.FilesTest`)
- Learn: upload with `sendKeys(path)`, downloads into a per-session folder, waiting for the finished file.
- Exercise: download the PDF too and assert its first bytes are `%PDF`.
- **Done when:** your download test passes in parallel runs.

### 12. Shadow DOM (`lesson12_shadow_dom.ShadowDomTest`)
- Learn: `getShadowRoot()`, CSS-only lookups inside a root, what a closed root means.
- Exercise: read the label text inside the open root and assert it asks for the first name.
- **Done when:** you can explain why Selenium cannot open a closed shadow root.

## Stage 3: Framework design

### 13. Page Object Model (`pages.LoginPage`, `pages.DashboardPage`, `LoginLogoutTest`)
- Learn: one class per page, fluent methods returning the next page, waits inside page objects, soft assertions.
- Compare: the course's wrapper style (`base.SeleniumBase`, `assessment.LoginWrapperStyleTest`) with plain page objects (`pages.BasePage`).
- Exercise: add a "wrong password" test that uses `clickLoginExpectingError`.
- **Done when:** your tests contain no `driver.findElement` calls.

### 14. Data-driven testing (`LoginDataDrivenTest`, `tests.RegisterStudentTest`, `utils.ExcelDataReader`)
- Learn: TestNG DataProviders, Excel with Apache POI, records for test data, property files for i18n (`ReadPropertiesTest`).
- Exercise: add a row to `testdata/student-data.xlsx` and watch a fourth registration run.
- **Done when:** you can say why tests must not write back into their input file.

### 15. Configuration and driver management (`config.Config`, `driver.DriverFactory`, `driver.DriverManager`)
- Learn: settings from system properties, environment variables and a file; Selenium Manager; the Factory pattern; one driver per thread.
- Exercise: run the suite with `-Dbrowser=firefox` and with `-Dheadless=true`.
- **Done when:** you can change browser, site or Grid without editing code.

### 16. Reporting (`report.ExtentTestListener`, Allure)
- Learn: TestNG listeners, screenshots on failure, ExtentReports, Allure results and attachments.
- Exercise: break a test, then find its screenshot in `target/failures` and in the Allure report.
- **Done when:** you can explain why the screenshot is taken in `afterInvocation`, before the browser closes.

## Stage 4: Running at scale

### 17. Parallel runs, retry, Selenium Grid and CI (`retry.*`, `docker/docker-compose-grid.yml`, `.github/workflows`)
- Learn: TestNG parallel modes, `IRetryAnalyzer` and annotation transformers, Grid 4 in Docker, managed downloads, GitHub Actions matrices.
- Exercise: start the Grid, run the browser tests in Firefox on it, and watch them at http://localhost:7901.
- **Done when:** you can explain which workflow blocks a pull request and which only informs.

## Real-world projects to try next

1. Write a full purchase journey (search, cart, checkout) on a practice shop with page objects only.
2. Add an API call to create test data before a UI test, and delete it afterwards.
3. Add visual checks or accessibility checks (for example axe-core) to one page.
4. Port two modules to Playwright and compare the code, speed and waits.
