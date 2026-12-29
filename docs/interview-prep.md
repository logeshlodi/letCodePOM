# Interview preparation

Questions are grouped by module, in the same order as the [learning roadmap](learning-roadmap.md).
Answers are short on purpose: say them in your own words, then point to the class in this repo
where you did it. An interviewer trusts "here is where I used it" more than a definition.

Each module has beginner, intermediate and advanced questions, one real-world scenario, common
mistakes, a best practice, a trade-off, and a link to the official documentation.

---

## How to explain this repo in an interview

**Two-minute answer**

"This is my Selenium practice project. I started it in 2021 on the LetCode with Koushik course and
modernized it in December 2026. It is a learning repo, built the way a company framework is built.
The stack is Java 25, Selenium 4.55.0, TestNG 7.13.0, Apache POI 6.0.1 for Excel data, ExtentReports
and Allure 3.2.0 for reports, and the Maven wrapper, so nobody needs Maven installed. Under
`src/main/java` sit the config, a driver factory, page objects, the course's wrapper-method
framework, reporting and retry. Under `src/test/java` sit the learning modules, one per control
type, plus login, data-driven and registration tests. `./mvnw verify` runs every test against local
copies of the practice pages, so it needs no internet. `-Plive` runs the same tests on the real demo
sites. On GitHub Actions the build runs on Ubuntu and Windows, a second workflow runs the browser
tests on a Selenium Grid in Docker in Chrome and Firefox, and a third checks the live sites. It
shows that I can take an old project that no longer ran and make it reliable, documented and easy
for the next person to pick up."

**Design choices and why**

- **Offline practice pages** (`config.LocalPracticeServer`, `src/test/resources/practice-site/`): the
  JDK's built-in web server serves the pages over localhost, so a demo site going down never breaks
  the build. The trade-off: a copy can drift from the real page, and the live workflow catches that.
- **One browser per thread** (`driver.DriverManager`): a `ThreadLocal<WebDriver>` keeps parallel runs
  safe while the code stays as simple as a static field.
- **Settings from one place** (`config.Config`): a system property wins, then an environment
  variable, then the defaults file. CI can change the browser or Grid URL without code changes.
- **Two styles side by side**: the course's wrappers in `base/` and plain page objects in `pages/`.
  I kept the course flow so the lessons still read in order, and added the style most teams use.
- **Retry off by default** (`retry.RetryAnalyzer`, `retry.RetryTransformer`): one retry only on live
  runs, and logged, so a flaky test is still visible instead of hidden.

**One problem I solved**

- **Situation:** the 2021 project no longer ran. `mvn test` failed before any test, because Surefire
  pointed at a `TestNG.xml` that did not exist, and the main demo site now blocks automated browsers.
- **Task:** make every example run again, in CI, without depending on sites I do not control.
- **Action:** I moved tests to `src/test/java`, fixed the suite set-up, added local copies of the pages
  served over localhost, and kept the real sites in a separate `live` profile and workflow.
- **Result:** the modernization report records the offline build passing on Ubuntu and Windows and the
  live run passing with no retries (2026-12-23).

**Follow-up questions to expect**

- *Why not open the local pages with `file:///`?* Browsers lock file pages down; downloads and some
  frame and window behaviour differ. Serving them over http behaves like a real site (`LocalPracticeServer`).
- *How do you run on a Grid?* Start `docker/docker-compose-grid.yml` and set `grid.url`; the `grid.yml`
  workflow does this in CI.
- *How do you stop retries hiding flaky tests?* They are off by default, limited to one, and logged (`RetryAnalyzer`).
- *Where does test data come from?* Excel files in `src/test/resources/testdata/`, read by
  `utils.ExcelDataReader` through the `data` provider in `base.LetCodeBase` (`LoginDataDrivenTest`).
- *What happens when a test fails?* `report.ExtentTestListener` attaches a screenshot and the page
  HTML to the Extent and Allure reports.

**If they ask what you would improve**

- Add Checkstyle and SpotBugs to `verify`.
- Create test data through an API before the UI tests.
- Add axe-core accessibility checks to a few pages.

---

## 1. Locators and element basics (`assessment.EditFieldTest`)

**Beginner**
- *Which locator strategies does Selenium have?* id, name, className, tagName, linkText, partialLinkText, cssSelector and xpath (`Locators` lists them all).
- *`findElement` vs `findElements`?* `findElement` returns one element or throws `NoSuchElementException`; `findElements` returns a list, empty when nothing matches.
- *How do you read the text a user typed into a field?* `getDomProperty("value")`; `getText()` is empty for inputs. (`EditFieldTest`)

**Intermediate**
- *Which locator do you prefer and why?* A stable id or a `data-test` attribute, then a short CSS selector. Long absolute XPaths break when the layout changes.
- *`getAttribute` vs `getDomProperty` vs `getDomAttribute`?* The attribute is what the HTML says; the property is the live value. `getAttribute` guesses between them; Selenium 4 added the two explicit methods so you say which one you mean.
- *How do you check a field is read-only?* `getDomAttribute("readonly")` is not null, or typing into it leaves the value unchanged.

**Advanced**
- *When is XPath the right choice?* When you must find an element by its text or walk to a parent or sibling, which CSS cannot do.
- *What is a relative locator?* Selenium 4's `RelativeLocator.with(By.tagName("input")).below(label)`; handy for forms without ids, but slower and layout-dependent.

**Scenario:** a developer renames a CSS class and 40 tests fail. *Answer:* agree on `data-test` attributes with the team and keep every locator in a page object, so one change fixes all tests.
**Common mistakes:** copying the browser's generated XPath; using `getText()` on inputs; locators spread across test methods.
**Best practice:** one locator, defined once, in the page object (`BasePage` subclasses).
**Trade-off:** CSS is faster and shorter; XPath can do more. Pick CSS unless you need text or axes.
**Docs:** [Selenium locators](https://www.selenium.dev/documentation/webdriver/elements/locators/)

---

## 2. Buttons, navigation and Actions (`lesson02_buttons.ButtonsTest`)

**Beginner**
- *How do you go back to the previous page?* `driver.navigate().back()`; `forward()` and `refresh()` also exist. (`navigateAwayAndBack`)
- *How do you read a button's colour?* `getCssValue("background-color")`; it returns `rgba(...)`.

**Intermediate**
- *How do you check a button is disabled?* `isEnabled()` returns false. (`disabledButton`)
- *What does the Actions class do?* It builds low-level input sequences: hover, click-and-hold, double click, right click, key chords. (`clickAndHold`)

**Advanced**
- *Why does `click()` sometimes throw `ElementClickInterceptedException`?* Another element (a banner, an advert, a sticky header) covers the target. Scroll it into view, wait for the overlay to go, or remove the overlay's cause. This repo blocks advert hosts (`block.ads`) for exactly this reason.
- *When is a JavaScript click acceptable?* Only when the real click is impossible for a reason outside the test's scope, because a JS click skips the checks a user would hit (visibility, overlap). `BasePage.jsClick` is used once, for demoqa's Submit button, which an advert or footer can cover.

**Scenario:** a test passes locally and fails in CI with "click intercepted". *Answer:* CI runs headless at a different window size, so a cookie banner covers the button. Set a fixed window size and close the banner in the page object.
**Common mistakes:** JS-clicking everything; reading colours as hex when the browser returns rgba.
**Best practice:** fixed window size for every run (`DriverFactory` uses 1920x1080).
**Trade-off:** Actions give realism; plain `click()` is simpler and enough for most buttons.
**Docs:** [Actions API](https://www.selenium.dev/documentation/webdriver/actions_api/)

---

## 3. Dropdowns (`lesson03_dropdowns.DropdownsTest`)

**Beginner**
- *How do you choose an option?* Wrap the element in `Select` and call `selectByVisibleText`, `selectByIndex` or `selectByValue`.

**Intermediate**
- *How do you know a dropdown allows several choices?* `select.isMultiple()`. (`selectMultiple`)
- *How do you read every option?* `select.getOptions()`, then map each to its text.

**Advanced**
- *The dropdown is a `div`, not a `select`. Now what?* `Select` only works on `<select>`. Click to open it, wait for the option list, click the option by its text, as a user would.

**Scenario:** an option's text changes per language. *Answer:* select by value, which developers keep stable, and check the text separately in an i18n test.
**Common mistakes:** using `Select` on a custom widget; relying on index when options are sorted dynamically.
**Best practice:** a page-object method named after the intent (`chooseFruit("Apple")`), not after `Select`.
**Trade-off:** by visible text reads well and fails if wording changes; by value is stable but less readable.
**Docs:** [Select lists](https://www.selenium.dev/documentation/webdriver/support_features/select_lists/)

---

## 4. Radio buttons and checkboxes (`lesson04_radio_and_checkbox.RadioAndCheckboxTest`)

**Beginner**
- *How do you check a radio button is chosen?* `isSelected()`.

**Intermediate**
- *How do you verify only one radio in a group can be selected?* Click one, then the other, and assert the first is no longer selected. (`onlyOneInAGroup`)
- *Clicking a hidden checkbox fails. Why?* Many designs hide the real input and style a label. Click the label, then assert on the input.

**Advanced**
- *The page has a bug where both radios stay selected. How does your test prove it?* `findTheBug` does exactly this: two inputs with different `name` attributes are not one group. Good tests are written to find bugs, not only to pass.

**Scenario:** a terms checkbox must be ticked before Submit is enabled. *Answer:* assert Submit is disabled, tick, assert enabled. That checks the rule, not just the click.
**Common mistakes:** asserting the click happened instead of the state; clicking a checkbox twice and assuming it is ticked.
**Best practice:** a `setChecked(boolean)` helper that clicks only when the state differs.
**Trade-off:** clicking labels is user-like; clicking inputs is simpler when they are visible.
**Docs:** [Element information](https://www.selenium.dev/documentation/webdriver/elements/information/)

---

## 5. Alerts and modals (`lesson05_alerts.AlertsTest`)

**Beginner**
- *How do you accept a JavaScript alert?* `driver.switchTo().alert().accept()`.

**Intermediate**
- *How do you type into a prompt?* `alert.sendKeys("text")` then `accept()`. (`answerPrompt`)
- *How do you wait for an alert?* `wait.until(ExpectedConditions.alertIsPresent())`.

**Advanced**
- *Why does `switchTo().alert()` fail on a "modern alert"?* It is an HTML modal, part of the page, so you find it with normal locators. (`modernAlertIsAModal`)
- *What is `UnhandledAlertException`?* A command was sent while an alert was open. Handle the alert first, or set the unhandled-prompt behaviour in the options.

**Scenario:** a delete button asks "Are you sure?". *Answer:* test both paths: dismiss keeps the record, accept removes it.
**Common mistakes:** treating HTML modals as alerts; forgetting the alert and getting errors on the next step.
**Best practice:** wait for the alert, read its text, assert it, then accept or dismiss.
**Trade-off:** none really: native alerts must be switched to; modals must not.
**Docs:** [Alerts](https://www.selenium.dev/documentation/webdriver/interactions/alerts/)

---

## 6. Waits (`lesson06_waits.WaitsTest`)

**Beginner**
- *Why not `Thread.sleep`?* It always waits the full time and still fails if the page is slower. A wait polls and stops as soon as the condition is true.

**Intermediate**
- *Implicit vs explicit wait?* Implicit applies to every `findElement`; explicit waits for one condition. Do not mix them: the timeouts add up unpredictably. This repo uses explicit waits only.
- *What is a FluentWait?* An explicit wait where you set the polling interval and which exceptions to ignore. (`fluentWait`)

**Advanced**
- *How do you wait for something `ExpectedConditions` does not cover?* Pass a lambda: `wait.until(d -> table.rows().size() == 10)`.
- *`StaleElementReferenceException`: cause and cure?* The DOM node was replaced after you found it. Find it again inside the wait, or wait for staleness of the old node before continuing.

**Scenario:** a test fails one run in ten with `NoSuchElementException`. *Answer:* it reads the element before an AJAX call finishes. Replace the read with a wait for visibility, then re-run 50 times to prove the flake is gone.
**Common mistakes:** `sleep(5000)`; one huge implicit wait; waiting for presence when you need visibility or clickability.
**Best practice:** waits live in the page object (`BasePage.visible`, `click`), so tests read as steps.
**Trade-off:** long timeouts hide slow pages; short ones cause flakes. Pick per action, configure globally (`timeout.explicit`).
**Docs:** [Waits](https://www.selenium.dev/documentation/webdriver/waits/)

---

## 7. Frames (`lesson07_frames.FramesTest`)

**Beginner**
- *Why can't Selenium find an element that is clearly on the screen?* It may be inside an iframe. Switch into it first.

**Intermediate**
- *`parentFrame()` vs `defaultContent()`?* `parentFrame` goes up one level; `defaultContent` goes back to the top page. (`nestedFrame`)
- *Ways to switch?* By index, by name or id, or by WebElement (most robust).

**Advanced**
- *How do you wait for a frame?* `ExpectedConditions.frameToBeAvailableAndSwitchToIt(locator)`.

**Scenario:** a payment form is in a third-party iframe. *Answer:* switch by element, fill it, switch back; and in a real project prefer the provider's test card numbers and sandbox, never real cards.
**Common mistakes:** forgetting to switch back, so every later locator fails.
**Best practice:** the page object switches in and out inside one method, so tests never know a frame exists.
**Trade-off:** index is quick but breaks when frames are reordered; element is safest.
**Docs:** [Working with iframes](https://www.selenium.dev/documentation/webdriver/interactions/frames/)

---

## 8. Windows and tabs (`lesson08_windows.WindowsTest`)

**Beginner**
- *How do you switch to a new tab?* Read `getWindowHandles()`, pick the handle that is not the original, `switchTo().window(handle)`.

**Intermediate**
- *`close()` vs `quit()`?* `close` shuts the current window; `quit` ends the whole session. (`multipleWindows`)
- *How do you open a new tab yourself?* `driver.switchTo().newWindow(WindowType.TAB)`.

**Advanced**
- *How do you wait for a new window?* `ExpectedConditions.numberOfWindowsToBe(2)` before reading handles.

**Scenario:** "Help" opens in a new tab and the test must return. *Answer:* remember the original handle, switch, assert, close, switch back to the original.
**Common mistakes:** assuming handle order; leaving the driver pointed at a closed window.
**Best practice:** a helper that takes the original handle and returns to it in a `finally`.
**Trade-off:** testing new-window flows is slower; sometimes checking the link's `href` and `target` is enough.
**Docs:** [Windows and tabs](https://www.selenium.dev/documentation/webdriver/interactions/windows/)

---

## 9. Web tables (`lesson09_tables.TablesTest`)

**Beginner**
- *How do you read every row?* `findElements(By.cssSelector("tbody tr"))`, then each row's `td` cells.

**Intermediate**
- *How do you find the row for a given name and tick its checkbox?* Find the row whose cell text matches, then the checkbox inside that row. (`markRajPresent`)
- *How do you check a column total?* Sum the cells and compare with the footer. (`totalIsCorrect`)

**Advanced**
- *How do you check sorting?* Click the header, read the column, compare with a sorted copy. (`sortByCalories`)
- *A table has 10,000 rows with paging. Do you read them all in the UI?* No. Check paging works on a few pages; check the data itself through the API or database.

**Scenario:** "check the report table shows today's orders". *Answer:* create known orders through the API, then check those rows appear, rather than trusting whatever data is there.
**Common mistakes:** fixed row indexes; reading every cell one call at a time (slow over a Grid).
**Best practice:** a table page object that returns records (`List<Row>`), so tests use plain Java.
**Trade-off:** UI checks prove what the user sees; API checks are faster and broader. Use both, for different questions.
**Docs:** [Finding elements](https://www.selenium.dev/documentation/webdriver/elements/finders/)

---

## 10. Drag and drop (`lesson10_drag_and_drop.DragAndDropTest`)

**Beginner**
- *How do you drag one element onto another?* `new Actions(driver).dragAndDrop(source, target).perform()`.

**Intermediate**
- *How do you drag by an offset?* `dragAndDropBy(element, x, y)`. (`dragBoxBy`)

**Advanced**
- *Why does `dragAndDrop` do nothing on some pages?* HTML5 drag and drop uses `dragstart` and `drop` events, which Chrome does not fire for synthetic mouse moves. Dispatch the events through JavaScript (`support.Html5DragAndDrop`), and say clearly in the test that you did.

**Scenario:** a Kanban board's cards will not move in tests. *Answer:* check whether it uses HTML5 drag and drop; use the JS helper, and add an API check that the card's status really changed.
**Common mistakes:** concluding the feature is broken when the tool cannot drive it.
**Best practice:** assert the result (the drop zone's text, the new position), not just that no error was thrown.
**Trade-off:** the JS helper is reliable but less realistic than real mouse input.
**Docs:** [Mouse actions](https://www.selenium.dev/documentation/webdriver/actions_api/mouse/)

---

## 11. File upload and download (`lesson11_files.FilesTest`)

**Beginner**
- *How do you upload a file?* `sendKeys(absolutePath)` on the `<input type="file">`. No dialog is involved.

**Intermediate**
- *How do you test a download?* Tell the browser where to save (`download.default_directory` for Chrome), click, then wait until the file exists with its final name and a size above zero. (`FilePage.download`)
- *Why wait for the final name?* Chrome writes `name.crdownload` first and renames it when done.

**Advanced**
- *How do uploads work on a Selenium Grid?* The file is on your machine, not the node. `LocalFileDetector` sends it over (`DriverFactory`).
- *And downloads on a Grid?* Ask for managed downloads (`se:downloadsEnabled`); the test lists and fetches files from the node with `HasDownloads`. (`FilePage.downloadFromGrid`)

**Scenario:** "check the exported CSV is right". *Answer:* download it to a per-test folder, parse it in Java and compare with the data you created; do not just check the file exists.
**Common mistakes:** a shared download folder in parallel runs; `Thread.sleep` after the click.
**Best practice:** one download folder per browser session (`DriverManager`).
**Trade-off:** checking downloads in the browser is slow; calling the export endpoint directly is faster and often enough.
**Docs:** [File upload](https://www.selenium.dev/documentation/webdriver/elements/file_upload/) · [Grid managed downloads](https://www.selenium.dev/documentation/grid/configuration/cli_options/#node)

---

## 12. Shadow DOM (`lesson12_shadow_dom.ShadowDomTest`)

**Beginner**
- *What is the shadow DOM?* A hidden sub-tree inside a web component, separate from the page's normal DOM.

**Intermediate**
- *How do you reach inside it?* `host.getShadowRoot().findElement(By.cssSelector(...))`. Only CSS selectors work inside a shadow root. (`openShadowRoot`)

**Advanced**
- *What about a closed shadow root?* Selenium cannot open it, by design. Interact the way a user does (focus and the keyboard, `keyboardIntoClosedRoot`) or ask developers for a test hook. (`closedShadowRoots`)

**Scenario:** a design-system button inside a shadow root cannot be found. *Answer:* find its host, get the shadow root, then the button by CSS; wrap it in a page-object method.
**Common mistakes:** XPath inside a shadow root; JS hacks to break into closed roots.
**Best practice:** treat a component as a black box with a page-object API.
**Trade-off:** keyboard workarounds are user-like but fragile; test hooks are cleaner but need developer work.
**Docs:** [Shadow DOM](https://www.selenium.dev/documentation/webdriver/elements/finders/#shadow-dom)

---

## 13. Page Object Model and framework design (`pages`, `base`, `LoginLogoutTest`)

**Beginner**
- *What is the Page Object Model?* One class per page that holds its locators and the actions a user can take there. Tests call those actions instead of Selenium directly.

**Intermediate**
- *What is a fluent page object?* Methods return the next page, so a test reads as a journey: `login.login(user, pass).logout()`. (`LoginPage`, `DashboardPage`)
- *Should page objects contain assertions?* Mostly no. They return state; tests assert. A page object may check it loaded (`waitUntilLoaded`).
- *Why does this repo have both `SeleniumBase` and `BasePage`?* `SeleniumBase` is the course's wrapper-method style (every action logged and reported), kept so the original lessons still run; `BasePage` is the leaner style most teams use today. Compare them.

**Advanced**
- *Which design patterns are in this framework?* Page Object, Factory (`DriverFactory`), a ThreadLocal holder per thread (`DriverManager`), Template Method (`LetCodeBase` set-up and tear-down), and Strategy-like configuration lookup (`Config`).
- *Page Factory (`@FindBy`)?* It still works but hides when elements are looked up and makes waits awkward. Plain `By` fields with explicit waits are clearer.

**Scenario:** the login page changes. *Answer:* only `LoginPage` changes; no test changes. If tests break, the abstraction leaked.
**Common mistakes:** "God" page objects; tests calling `driver.findElement`; static WebDriver fields.
**Best practice:** small pages, intent-named methods, no Selenium types in test code.
**Trade-off:** more classes up front, far less maintenance later.
**Docs:** [Page object models](https://www.selenium.dev/documentation/test_practices/encouraged/page_object_models/)

---

## 14. Data-driven testing (`LoginDataDrivenTest`, `RegisterStudentTest`, `utils.ExcelDataReader`)

**Beginner**
- *What is a TestNG DataProvider?* A method that returns rows of parameters; the test runs once per row. (`LetCodeBase.data`)

**Intermediate**
- *Where should test data live?* Small, readable files on the classpath (`src/test/resources/testdata`), never on someone's desktop path, never with real customer data.
- *How do you read Excel safely?* Apache POI with try-with-resources so the file is closed. (`ExcelDataReader`)

**Advanced**
- *Excel, CSV, JSON or code for data?* Excel suits business-owned data; CSV and JSON diff well in Git; builders in code suit generated data. Many teams move from Excel to JSON for reviewable pull requests.
- *How do you keep data-driven tests independent?* Each row creates what it needs, or uses unique values, so rows can run in parallel and in any order.

**Scenario:** a data sheet has 200 rows and one fails. *Answer:* the report names the row (TestNG shows the parameters); rerun only that row by its index.
**Common mistakes:** tests writing results back into the input file; hard-coded absolute paths.
**Best practice:** results go to reports; input files stay read-only.
**Trade-off:** many rows catch more cases but make runs slow; choose rows by risk, not by count.
**Docs:** [TestNG data providers](https://testng.org/#_parameters_with_dataproviders)

---

## 15. Configuration, browsers and driver management (`config.Config`, `driver.*`)

**Beginner**
- *How do you run the same tests in another browser?* `-Dbrowser=firefox`. The factory builds the right driver.
- *Do you still need WebDriverManager?* No. Selenium Manager (built into Selenium 4.6+) finds or downloads the driver.

**Intermediate**
- *Why ThreadLocal for the driver?* Each test thread gets its own browser; a static driver would be shared and broken in parallel runs.
- *How are secrets handled?* From environment variables or the CI secret store (`Config` reads `LOGIN_PASSWORD` before the file). Only public demo logins are in the repo.

**Advanced**
- *Order of configuration lookup?* System property, then environment variable, then `config.properties`, so CI can override anything without editing files.
- *Headless differences?* Headless Chrome is the same engine; set the window size, because the default headless viewport is small.

**Scenario:** tests pass on your laptop, fail on a colleague's. *Answer:* compare browser and driver versions (Selenium Manager logs them) and settings; make the build self-contained with the Maven wrapper.
**Common mistakes:** `new ChromeDriver()` in tests; secrets in properties files.
**Best practice:** one factory, one place for options, settings overridable from outside.
**Trade-off:** more configuration flexibility, more combinations to keep green; CI tests the combinations that matter.
**Docs:** [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/)

---

## 16. Reporting and evidence (`report.*`, Allure)

**Beginner**
- *What should a failure report contain?* The step that failed, the error, a screenshot and the page URL.

**Intermediate**
- *Why both ExtentReports and Allure here?* Extent is what the course taught; Allure is common in teams because it groups history, retries and attachments. Compare and choose.
- *How are screenshots taken on failure?* A TestNG listener (`ExtentTestListener`) runs after each failed invocation, while the browser is still open.

**Advanced**
- *Why `allure-jupiter` and not `allure-testng`?* Tests run on the JUnit Platform through testng-engine; allure-testng would report each test several times there.
- *How do you keep reports useful at scale?* Trends over time, flaky-test tracking, failure categories, and evidence attached only on failure to keep reports small.

**Scenario:** a manager asks "is the release ready?". *Answer:* share the Allure report link: pass rate, new failures, known flaky tests, and what was not covered.
**Common mistakes:** screenshots after the browser is closed; reports nobody reads.
**Best practice:** one report published by CI for every run.
**Trade-off:** rich reports cost storage and time; attach heavy evidence only on failure.
**Docs:** [Allure Report](https://allurereport.org/docs/)

---

## 17. Parallel runs, retry, Selenium Grid and CI

**Beginner**
- *How do you run tests in parallel with TestNG?* `parallel="classes"` (or methods) and a thread count; here `-Dparallel=classes -Dthreads=3`.

**Intermediate**
- *What breaks in parallel?* Shared state: static drivers, shared files, shared test users. Each thread needs its own.
- *Should failed tests be retried?* Rarely, and visibly. Retries hide flaky tests. This repo retries only on the live sites, and logs every retry.

**Advanced**
- *What is Selenium Grid 4 made of?* Router, distributor, session map, event bus and nodes; in Docker the hub image bundles the first four.
- *Why can't a Grid in Docker open `localhost` pages?* The browser runs in a container, where `localhost` is the container. Serve on all addresses and use `host.docker.internal`.
- *What runs where in CI?* Fast offline tests block the pull request; live-site tests are informational; Grid tests check remote execution.

**Scenario:** the suite takes 90 minutes. *Answer:* run in parallel on a Grid, move data set-up to the API, delete duplicate UI tests, and split smoke from regression.
**Common mistakes:** parallel runs with a static driver; retrying until green.
**Best practice:** tests that are independent and idempotent first, then parallelism.
**Trade-off:** more threads finish sooner but load the app and the Grid; measure, do not guess.
**Docs:** [Selenium Grid](https://www.selenium.dev/documentation/grid/) · [TestNG parallel](https://testng.org/#_parallelism_and_time_outs) · [GitHub Actions](https://docs.github.com/actions)

---

## Real-world scenarios to practise explaining

1. **A flaky test.** How you found the cause (logs, screenshots, 50 reruns), the fix, and how you proved it was gone.
2. **Moving to Selenium 4.** What changed here: Selenium Manager, `getDomProperty`, relative locators, new window API, Grid 4.
3. **Test data.** How you create, isolate and clean up data, and why you never use real customer data.
4. **Speed.** How parallel runs, a Grid and API set-up cut a suite's time.
5. **A bug a test found.** `RadioAndCheckboxTest.findTheBug` is a small example; have a real one from work ready too.
