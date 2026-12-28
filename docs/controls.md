# Every common control, and where it is practised

December 2026: modules 13 to 22 were added so this project has a working page object and test for
every common web control. Modules 2 to 12 run on the local copies by default and on letcode.in with
`-Plive`; modules 13 to 22 have no local copy and always open their live site (TestNG groups `live`
and `live-only`; `./mvnw verify -Plive`, or one class with `./mvnw verify -Plive -Dtest=SliderTest`).

| Control | Module (test class) | Page object | Site |
| --- | --- | --- | --- |
| Text inputs (type, append, clear, read, disabled, read-only) | 1 `assessment.EditFieldTest` | (wrapper style) | letcode.in/edit |
| Login form, data-driven | `tests.LoginDataDrivenTest`, `LoginLogoutTest` | `LoginPage`, `DashboardPage` | the-internet /login |
| Buttons, position, size, colour, click and hold | 2 `ButtonsTest` | `ButtonPage` | letcode.in/button |
| Native dropdowns, multi-select | 3 `DropdownsTest` | `DropdownPage` | letcode.in/dropdowns |
| Radio buttons, check boxes | 4 `RadioAndCheckboxTest` | `RadioPage` | letcode.in/radio |
| JavaScript alert, confirm, prompt; HTML modal | 5 `AlertsTest` | `AlertPage` | letcode.in/alert |
| Explicit and fluent waits | 6 `WaitsTest` | `WaitsPage` | letcode.in/waits |
| Frames, nested frames, a form in a frame | 7 `FramesTest` | `FramePage` | letcode.in/frame |
| New windows and tabs | 8 `WindowsTest` | `WindowPage` | letcode.in/window |
| Static and sortable tables | 9 `TablesTest` | `TablePage` | letcode.in/table |
| Drag and drop (mouse and HTML5) | 10 `DragAndDropTest` | `DragDropPage` | letcode.in/draggable, /droppable |
| File upload and download | 11 `FilesTest` | `FilePage` | letcode.in/file |
| Shadow DOM (open and closed) | 12 `ShadowDomTest` | `ShadowPage` | letcode.in/shadow |
| findElements, lists, loaded image | 13 `FindElementsTest` | `FindElementsPage` | letcode.in/elements |
| Move between lists (HTML5), Ctrl + click select | 14 `SortableAndSelectableTest` | `SortablePage`, `SelectablePage` | letcode.in/sortable, /selectable |
| Range slider | 15 `SliderTest` | `SliderPage` | letcode.in/slider |
| Paginated table, page size, sort, search | 16 `AdvancedTableTest` | `AdvancedTablePage` | letcode.in/advancedtable |
| Native date field; calendar widget | 17 `DatePickersTest` | `CalendarPage`, `DatePickerWidgetPage` | letcode.in/calendar; jQuery UI datepicker demo |
| Whole form (text, e-mail, phone, dropdowns, date, radio, check box) from Excel; HTML5 validation | 18 `FormsTest` | `FormsPage` | letcode.in/forms |
| Hover, right-click, double-click, keys, scrolling, infinite scroll | 19 `MouseAndKeyboardTest` | `HoversPage`, `ContextMenuPage`, `MouseEventsPage`, `KeyPressesPage`, `InfiniteScrollPage` | the-internet /hovers, /context_menu, /key_presses, /infinite_scroll; Test Pages JavaScript events |
| Custom dropdown, autocomplete, tooltip | 20 `CustomWidgetsTest` | `CustomDropdownPage`, `AutocompletePage`, `TooltipPage` | jQuery UI selectmenu, autocomplete and tooltip demos |
| Added, removed and enabled elements; pop-up modal | 21 `DynamicContentTest` | `DynamicContentPage`, `EntryAdPage` | the-internet /dynamic_loading/2, /dynamic_controls, /entry_ad |
| Basic auth, cookies, local storage, screenshots, broken links and images, geolocation, notifications | 22 `BrowserFeaturesTest` | `BasicAuthPage`, `LinksAndImagesPage`, `GeolocationPage`, `support/BrowserFeatures` | the-internet /basic_auth, /status_codes, /broken_images, /geolocation, home page |

Why these sites: letcode.in is the project's own practice site and comes first. For the controls it
has no page for, the examples use the best-known public practice sites that each have a page for
that control and show CI browsers no bot check: the-internet.herokuapp.com (Sauce Labs), Alan
Richardson's Test Pages and jQuery UI's own demo pages. Logins in the tests are only the practice
logins those sites print themselves (the-internet: tomsmith, and admin / admin for basic auth).

Geolocation and the notification permission use the Chrome DevTools Protocol, so they run in Chrome
and Edge and skip, with that reason, in Firefox. The live workflow uses Chrome, so nothing skips there.

Not covered on purpose: network stubbing (a Playwright or Cypress lesson; Selenium can do it
through CDP or BiDi, see learn-selenium-java).
