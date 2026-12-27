# Enterprise perspective

How each topic in this repo shows up in a company test framework, what changes at scale, and
where this repo makes the same choice a team would.

| Module | In a real project | This repo |
| --- | --- | --- |
| 1. Locators | Teams agree on `data-test` attributes with developers, and review locators like code. | Ids first, short CSS; every locator in a page object. |
| 2. Buttons and Actions | Overlays (cookie banners, chat widgets, adverts) are the main cause of click failures. | Fixed window size; advert hosts blocked (`block.ads`); one JS click, documented. |
| 3. Dropdowns | Most design systems use custom dropdowns, not `<select>`. | Native `Select` taught first; the custom-widget approach is in the interview notes. |
| 4. Radio and checkbox | Form rules (required, enabled after consent) matter more than the click. | Tests assert state, and one test exists to find a bug. |
| 5. Alerts | Native alerts are rare in modern apps; HTML modals are everywhere. | Both are covered, side by side. |
| 6. Waits | Flaky tests cost more trust than they save time; most flakes are wait problems. | Explicit waits only, inside page objects; no `Thread.sleep`. |
| 7. Frames | Payment forms, editors and embedded reports live in iframes. | Page objects switch in and back out within one method. |
| 8. Windows | SSO, help pages and document previews open new tabs. | Handles are chosen by difference, never by order. |
| 9. Tables | Data grids are virtualised and paged; data checks move to the API or database. | Tables are read into records; sorting and totals are checked. |
| 10. Drag and drop | Kanban boards and upload zones use HTML5 events. | A small, named JS helper, and the result is asserted. |
| 11. Files | Exports are checked by parsing them; Grid runs need managed downloads. | Per-session download folders; Grid downloads through `HasDownloads`. |
| 12. Shadow DOM | Design systems built on web components put controls in shadow roots. | `getShadowRoot()` for open roots; keyboard for closed ones. |
| 13. Page objects | Shared page libraries, code review, and a rule that tests contain no Selenium calls. | Plain page objects next to the course's wrapper style, for comparison. |
| 14. Test data | Data is created through APIs, isolated per test, and never real customer data. | Neutral sample data on the classpath; inputs are read-only. |
| 15. Configuration | The same suite runs locally, in CI and on a cloud grid; secrets come from a vault. | System property, then environment variable, then file; one driver factory. |
| 16. Reporting | Reports are published per build, with trends, retries and attachments. | Allure and ExtentReports; screenshot and HTML on every failure. |
| 17. Scale and CI | Pull requests run a fast, reliable subset; full regression runs on a Grid on a schedule. | Offline tests block a PR; live sites run weekly and on PRs for information; Grid runs Chrome and Firefox. |

## What a company framework would add next

- **API-driven test data:** create users and orders through the API before a UI test, clean up after.
- **Cloud grids:** BrowserStack, Sauce Labs or LambdaTest for real devices and old browsers; the same `grid.url` setting works.
- **Test management links:** Allure's `@Issue` and `@TmsLink` connect tests to tickets and test cases.
- **Quality gates:** static analysis (Checkstyle, SpotBugs), dependency scanning and code review rules.
- **Observability:** test duration and flake trends over time, so the slowest and least reliable tests get fixed first.
- **Accessibility and visual checks:** axe-core and screenshot comparison on the most important pages.
