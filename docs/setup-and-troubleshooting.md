# Execution workflow and set-up

## What you need

| Tool | Version | Notes |
| --- | --- | --- |
| JDK | 25 | Temurin is what CI uses. `java -version` should print 25. |
| Maven | none to install | The Maven wrapper (`mvnw`, `mvnw.cmd`) downloads the right Maven version for you. |
| Browser | Chrome (default), Firefox or Edge | Selenium Manager downloads the matching driver on first run. |
| Docker | any recent | Only for the Selenium Grid. |
| Node.js | 20 or later | Only to build the Allure HTML report with `npx`. |

## Commands

All commands run in the `project-pom-letcode` folder. On Windows use `mvnw.cmd` instead of `./mvnw`.

| What | Command |
| --- | --- |
| Everything, offline, in parallel | `./mvnw verify` |
| Only tests without a browser | `./mvnw verify -Dtest.groups=unit` |
| One class or one method | `./mvnw verify -Dtest=TablesTest` · `./mvnw verify -Dtest=TablesTest#sortByCalories` |
| Another browser, headless | `./mvnw verify -Dbrowser=firefox -Dheadless=true` |
| The real websites | `./mvnw verify -Plive` |
| A suite XML file | `./mvnw test-compile exec:exec -Dsuite=learning` |
| One browser at a time | `./mvnw verify -Dparallel=none` |
| On a Selenium Grid | see "Running at scale" in the README |
| Allure report | `npx allure generate target/allure-results -o target/allure-report` then `npx allure open target/allure-report` |

## How a run flows

```mermaid
flowchart LR
    A[mvnw verify] --> B[Surefire on the JUnit Platform]
    B --> C[testng-engine runs TestNG tests]
    C --> D[RetryTransformer adds RetryAnalyzer]
    C --> E[LetCodeBase or the test starts a browser]
    E --> F[DriverFactory: local or Grid]
    F --> G[Page objects drive the page]
    G --> H[Local practice server or the live site]
    C --> I[ExtentTestListener: screenshot and HTML on failure]
    I --> J[target/extent-report, target/failures]
    C --> K[allure-jupiter writes target/allure-results]
```

## Where the reports are

| Report | Folder |
| --- | --- |
| Surefire (plain text and XML) | `target/surefire-reports` |
| ExtentReports HTML | `target/extent-report` |
| Allure results / HTML | `target/allure-results` / `target/allure-report` |
| Failure screenshots and page HTML | `target/failures` |
| Log file | `target/logs` |

## IntelliJ IDEA

1. **File > Open**, choose the `project-pom-letcode` folder (the one with `pom.xml`), and open it as a Maven project.
2. **File > Project Structure > Project**: SDK 25, language level 25.
3. **Settings > Build, Execution, Deployment > Build Tools > Maven**: choose "Use Maven wrapper".
4. Run a test class with the green arrow. To run a suite, right-click a file in `src/test/resources/suites` and choose **Run**.

## Eclipse

1. Install the TestNG plugin from the Eclipse Marketplace.
2. **File > Import > Maven > Existing Maven Projects**, choose the `project-pom-letcode` folder.
3. **Project > Properties > Java Build Path**: JRE 25.
4. Right-click a test class or a suite XML file and choose **Run As > TestNG Test**.

## Troubleshooting

| Problem | Fix |
| --- | --- |
| `release version 25 not supported` | Maven is using an older JDK. Set `JAVA_HOME` to JDK 25. |
| `SessionNotCreatedException` | The browser updated mid-run, or a company proxy blocks Selenium Manager's download. Re-run, or set `SE_CACHE_PATH` to a folder you can write to. |
| `ElementClickInterceptedException` on a live site | An overlay covers the element. Keep `block.ads=true`, and check the screenshot in `target/failures`. |
| Live tests fail but offline ones pass | The public site changed or is down. The `Live demo sites` workflow shows when this started. |
| Grid tests cannot open the practice pages | Add `-Dpractice.bind.address=0.0.0.0 -Dpractice.url.host=host.docker.internal`. |
| Suite XML ignored by `mvnw verify` | Surefire 3.6 and later no longer read TestNG suite files. Use the `exec:exec` command above, or the IDE. |
