# JetSnack Test Automation — Deep Repository Notes

> **Purpose:** Complete offline reference for interview recall. You will not have the repo open — this document explains every layer, file, test, locator, data value, design decision, and known gap.

**Project:** `com.jetsnack.app` (Maven artifact)  
**App under test:** JetSnack sample app — `com.example.jetsnack`  
**Last known run:** 31 automated tests, 31 passed, 0 failed (~587 seconds / ~10 min on physical device)

---

## Table of Contents

1. [What This Project Is](#1-what-this-project-is)
2. [Repository Tree (Every File Explained)](#2-repository-tree-every-file-explained)
3. [Maven & Dependencies (`pom.xml`)](#3-maven--dependencies-pomxml)
4. [Configuration System](#4-configuration-system)
5. [Execution Flow (End to End)](#5-execution-flow-end-to-end)
6. [Framework Core (`src/main/java`)](#6-framework-core-srcmainjava)
7. [Test Infrastructure (`src/test/java` — base, listeners, report)](#7-test-infrastructure)
8. [Page Objects — Full Breakdown](#8-page-objects--full-breakdown)
9. [Data Classes — Every Constant](#9-data-classes--every-constant)
10. [All 31 Tests — What Each One Does](#10-all-31-tests--what-each-one-does)
11. [CSV Requirements Mapping (42 cases)](#11-csv-requirements-mapping-42-cases)
12. [Locator Inventory](#12-locator-inventory)
13. [Known App Limitations & How You Handled Them](#13-known-app-limitations--how-you-handled-them)
14. [Reporting Pipeline](#14-reporting-pipeline)
15. [Design Tradeoffs You Made](#15-design-tradeoffs-you-made)
16. [How To Run From Scratch (No Repo)](#16-how-to-run-from-scratch-no-repo)
17. [Interview Recall — Mental Model](#17-interview-recall--mental-model)

---

## 1. What This Project Is

### Assignment goal
Build an Android UI test automation framework for the **JetSnack** app and automate test cases from `jetsnack_final_tc's.csv`.

### What you delivered
- A **Maven + Java 17** project using **Appium 2**, **UiAutomator2**, **TestNG**, and **Allure**
- **Page Object Model** with clear separation: tests assert, pages interact, framework manages driver/config
- **31 automated UI tests** across 5 modules, each mapped to a CSV ID via `@Test(description = "JS_...")`
- **Smoke suite** (5 tests, one per module) for quick validation
- **Dual reporting:** Allure (primary) + TestNG HTML with step-level PASS/FAIL logs
- **README** with reviewer quick-start, troubleshooting, and demo packaging guidance

### Architecture in one line
```
TestNG test → Page object method → BasePage (wait/click/scroll) → DriverManager → Appium → Android device
```

### Package root
All code lives under `com.jetsnack.app`:
- `com.jetsnack.app.config` — configuration
- `com.jetsnack.app.driver` — driver lifecycle, adb
- `com.jetsnack.app.pages` — BasePage in main; screen pages in test
- `com.jetsnack.app.utils` — waits, screenshots
- `com.jetsnack.app.base` — BaseTest
- `com.jetsnack.app.tests` — test classes
- `com.jetsnack.app.data` — test constants
- `com.jetsnack.app.listeners` — TestNG hooks
- `com.jetsnack.app.report` — Allure + ReportLog

---

## 2. Repository Tree (Every File Explained)

```
com.jetsnack.app/
├── pom.xml                          # Maven build, dependencies, Surefire, Allure plugin
├── README.md                        # Reviewer guide, setup, run, reporting, troubleshooting
├── .gitignore                       # Ignores target/, test-output/, local config overrides
│
├── docs/
│   ├── JetSnack-Interview-Cheat-Sheet.pdf/html
│   ├── JetSnack-Interview-QA-Cheat-Sheet.pdf/html
│   └── JetSnack-Repo-Deep-Notes.md  # THIS FILE
│
├── src/main/java/com/jetsnack/app/
│   ├── config/
│   │   └── ConfigReader.java        # Load android-capabilities.properties + -D overrides
│   ├── driver/
│   │   ├── AdbLocator.java          # Find adb.exe on PATH or ANDROID_HOME
│   │   ├── AppLifecycle.java        # adb force-stop after each test
│   │   ├── AppPackageManager.java   # adb install/uninstall APK at suite level
│   │   ├── DriverFactory.java       # Build UiAutomator2Options, create AndroidDriver
│   │   └── DriverManager.java       # ThreadLocal driver holder, quit + force-stop
│   ├── pages/
│   │   └── BasePage.java            # Shared waits, click, scroll, UiAutomator helpers
│   └── utils/
│       ├── ScreenshotUtils.java     # Save failure PNG to test-output/screenshots/
│       └── WaitUtils.java           # Explicit wait 15s, poll 500ms
│
├── src/main/resources/
│   └── logback.xml                  # Console logging: INFO for project, WARN for Appium/Selenium
│
├── src/test/java/com/jetsnack/app/
│   ├── base/
│   │   └── BaseTest.java            # @BeforeMethod driver start, @AfterMethod screenshot + quit
│   ├── data/
│   │   ├── CartData.java
│   │   ├── FilterData.java
│   │   ├── HomeFeedData.java
│   │   ├── SearchData.java
│   │   └── SnackDetailData.java
│   ├── listeners/
│   │   ├── AppSuiteListener.java    # Suite start: install APK; suite end: uninstall
│   │   └── TestReportListener.java  # Push @Test description into Allure test name
│   ├── pages/
│   │   ├── CartPage.java
│   │   ├── FiltersPage.java
│   │   ├── HomePage.java
│   │   ├── SearchPage.java
│   │   └── SnackDetailPage.java
│   ├── report/
│   │   ├── AllureReporter.java      # Attach failure screenshot bytes to Allure
│   │   └── ReportLog.java           # PASS/FAIL step lines in TestNG HTML
│   └── tests/
│       ├── CartTest.java            # 7 tests
│       ├── FilterTest.java          # 7 tests
│       ├── HomePageTest.java        # 4 tests
│       ├── SearchTest.java          # 9 tests
│       └── SnackDetailTest.java     # 4 tests
│
└── src/test/resources/
    ├── testng.xml                   # Full regression suite (5 test blocks)
    ├── testng-smoke.xml             # Smoke only (groups=smoke)
    ├── allure.properties            # allure.results.directory=target/allure-results
    ├── config/
    │   ├── android-capabilities.properties          # Active config (placeholder udid in repo)
    │   └── android-capabilities.properties.template
    ├── apps/
    │   ├── jetsnack.apk             # App binary (reviewer adds)
    │   └── README.txt
    └── testdata/
        └── jetsnack_final_tc's.csv  # 42 test case requirements
```

**Generated at runtime (not in git):**
- `target/` — compiled classes, allure-results, surefire reports
- `test-output/` — TestNG HTML, emailable-report.html, failure screenshots

---

## 3. Maven & Dependencies (`pom.xml`)

| Property | Version |
|----------|---------|
| Java | 17 (`maven.compiler.release`) |
| Appium Java Client | 9.4.0 |
| Selenium | 4.26.0 |
| TestNG | 7.10.2 |
| Allure | 2.29.1 |
| SLF4J | 2.0.16 |
| Logback | 1.5.12 |
| Commons Lang3 | 3.17.0 |
| Surefire | 3.5.2 |

**Important pom details:**
- Appium dependency **excludes** Selenium artifacts from Appium's transitive deps, then pulls Selenium 4.26 explicitly — avoids version conflicts
- **Surefire** default suite: `src/test/resources/testng.xml`
- Surefire sets system property `allure.results.directory=target/allure-results`
- **Profile `testng-groups`:** activates when `-Dgroups=smoke` is passed, filters tests by group
- **Allure Maven plugin:** `mvn allure:serve` or `mvn allure:report`

**Maven commands to remember:**
```bash
mvn clean test                  # full 31 tests
mvn test -Dgroups=smoke         # 5 smoke tests
mvn test -Dtest=CartTest        # single class
mvn allure:serve                # open Allure in browser
mvn allure:report               # static HTML in target/site/allure-maven-plugin/
```

---

## 4. Configuration System

### File: `android-capabilities.properties`

| Key | Value (template) | Purpose |
|-----|----------------|---------|
| `platformName` | Android | OS |
| `automationName` | UiAutomator2 | Appium driver |
| `deviceName` | real-device | Label (not critical for real devices) |
| `udid` | `<your-device-udid-from-adb-devices>` | **Required** — from `adb devices` |
| `appPackage` | com.example.jetsnack | App ID |
| `appActivity` | com.example.jetsnack.ui.MainActivity | Launch activity |
| `noReset` | true | Keep app data between sessions |
| `appium.server.url` | http://127.0.0.1:4723 | Appium server |
| `app.apk` | apps/jetsnack.apk | Suite-level install path |
| `app.uninstall.after.suite` | true | Remove app after full suite |

### ConfigReader behavior
1. Loads `config/android-capabilities.properties` from classpath
2. Applies **system property overrides** for: udid, deviceName, appPackage, appActivity, app, app.apk, app.uninstall.after.suite, platformName, automationName, appium.server.url
3. `getRequired(key)` throws if value is blank, starts with `<`, or udid is a known placeholder
4. Default Appium URL if missing: `http://127.0.0.1:4723`

### DriverFactory capabilities built
- All required fields from config
- `newCommandTimeout` = 120 seconds
- `noReset` parsed as boolean if set
- `app` capability set only if path is non-blank and doesn't start with `<` (placeholder)
- **Implicit wait set to 0** immediately after driver creation

---

## 5. Execution Flow (End to End)

### Suite level (once per testng.xml run)

```
1. AppSuiteListener.onStart()
   └─ If app.apk configured → AppPackageManager.installIfMissing(udid, appPackage, apkPath)
      └─ adb pm path <package> to check installed
      └─ If missing → adb install -r <apk>

2. For each <test> block in testng.xml (Home → Detail → Filters → Cart → Search):
   └─ For each @Test method in that class:
      [see test level below]

3. AppSuiteListener.onFinish()
   └─ If app.uninstall.after.suite=true → adb uninstall com.example.jetsnack
```

### Test level (every @Test method)

```
BaseTest.setUp() [@BeforeMethod alwaysRun=true]
├─ new ConfigReader()
├─ DriverFactory.createDriver(config)
│  ├─ Build UiAutomator2Options
│  ├─ new AndroidDriver(serverUrl, options)  → Appium launches app
│  └─ driver.manage().timeouts().implicitlyWait(0)
├─ DriverManager.setDriver(driver)
└─ Log session ID

[Test class @BeforeMethod if any]
├─ HomePageTest: homePage.waitForHomeScreen()
├─ CartTest: cart = CartPage.openFromHome()
├─ FilterTest (filters group only): filters = FiltersPage.openFromHome()
├─ SearchTest: search = SearchPage.openFromHome()
└─ SnackDetailTest: detailPage = SnackDetailPage.openDefaultSnackFromHome()

@Test method
├─ Calls page object methods
├─ Page methods use ReportLog.check/info for step logging
└─ Assert.assertTrue(...) or similar

[Test class @AfterMethod if any]
└─ FilterTest (filters group): close filters panel; extra assert on JS_FILTER_001

BaseTest.tearDown() [@AfterMethod alwaysRun=true]
├─ If test FAILED and driver alive:
│  ├─ ScreenshotUtils.captureFailure() → test-output/screenshots/<Class>_<method>_<timestamp>.png
│  └─ AllureReporter.attachScreenshot(path)
├─ DriverManager.quitDriver(config)
│  ├─ driver.quit()
│  └─ AppLifecycle.forceStopAfterSession(config) → adb shell am force-stop com.example.jetsnack
└─ Clear config and driver references
```

### Listeners during test
- **AllureTestNg** — captures Allure metadata
- **TestReportListener.onTestStart** — sets Allure test name from `@Test(description)`
- **TestReportListener** — logs description to TestNG Reporter

---

## 6. Framework Core (`src/main/java`)

### ConfigReader
- **Single responsibility:** load and validate capabilities
- **Placeholder detection for udid:** rejects values like `<your-device-udid-from-adb-devices>`, `add-your-device-udid`, etc.
- **Runtime override example:** `mvn test -Dudid=RF8M12345AB`

### DriverFactory
- Creates `AndroidDriver` with `UiAutomator2Options`
- Logs connection URL and udid
- Never sets implicit wait > 0

### DriverManager
- `ThreadLocal<AndroidDriver>` — one driver per thread (parallel-ready)
- `getDriver()` throws `IllegalStateException` if not initialized
- `quitDriver(config)` — always removes ThreadLocal entry, then force-stops app

### AppLifecycle
- Runs **only after** `driver.quit()`, never on session start
- Builds adb command: `adb -s <udid> shell am force-stop <appPackage>`
- 15 second timeout; logs success/warn on failure
- Gracefully skips if config is null or appPackage blank

### AppPackageManager
- **isInstalled:** `adb shell pm path <package>` — looks for `package:` in output
- **installIfMissing:** `adb install -r <apk>` with 120s timeout
- **uninstall:** `adb uninstall <package>`
- **resolveApkPath:** tries (1) direct path, (2) project dir + relative path, (3) classpath resource copied to temp file
- Used exclusively by `AppSuiteListener` — independent of Appium sessions

### AdbLocator
- Tries `adb` on PATH first (`adb version`)
- Falls back to: `%ANDROID_HOME%\platform-tools\adb.exe`, `%ANDROID_SDK_ROOT%\...`, `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe`

### BasePage (abstract)
All page objects extend this. Key methods:

| Method | Behavior |
|--------|----------|
| `waitForVisible(By)` | 15s explicit wait for visibility |
| `waitForVisible(By, Duration)` | Custom timeout |
| `click(By)` | Wait clickable, then click |
| `sendKeys(By, text)` | Wait visible, clear, sendKeys |
| `isDisplayed(By)` | 5s wait; returns false on any exception |
| `isTextVisible(String)` | Uses `textLocator(text)` |
| `textLocator(String)` | `UiSelector().text("...")` with escape |
| `textContainsLocator(String)` | `UiSelector().textContains("...")` |
| `scrollToTextContains(String)` | UiScrollable scrollIntoView, 20s wait |
| `scrollToSnackName(String)` | Same but exact text match for snack cards |
| `escapeUiAutomator(String)` | Escape `\` and `"` in selector strings |

### WaitUtils
- `DEFAULT_TIMEOUT` = 15 seconds
- `POLL_INTERVAL` = 500 ms
- `waitForVisible(driver, locator)` — visibilityOfElementLocated
- `waitForClickable(driver, locator)` — elementToBeClickable

### ScreenshotUtils
- Directory: `test-output/screenshots/`
- Filename: `{ClassName}_{methodName}_{yyyyMMdd-HHmmss}.png`
- Uses `driver.getScreenshotAs(OutputType.BYTES)`
- Returns absolute path or null on failure

---

## 7. Test Infrastructure

### BaseTest
- Fields: `protected ConfigReader config`, `protected AndroidDriver driver`
- Every test class extends BaseTest
- Failure screenshot only when `result.getStatus() == ITestResult.FAILURE`

### TestReportListener
```java
onTestStart: if description not blank → Reporter.log + Allure.getLifecycle().updateTestCase(setName)
```

### AppSuiteListener
- Disabled silently if `app.apk` blank or starts with `<`
- Uninstall skipped if `app.uninstall.after.suite=false`

### ReportLog
- `check(message, passed)` → logs `PASS | message` or `FAIL | message` to TestNG HTML
- `info(message)` → plain log line
- Visible in `test-output/index.html` under "Messages" for each test

### AllureReporter
- Reads PNG file from disk, attaches as `"Failure screenshot"` with MIME `image/png`

---

## 8. Page Objects — Full Breakdown

### HomePage
**Screen:** Home / feed tab (bottom nav HOME)

**Locators:**
| Name | Strategy | Value |
|------|----------|-------|
| BOTTOM_NAV_HOME | UiAutomator description | `"HOME"` |
| BOTTOM_NAV_SEARCH | UiAutomator description | `"SEARCH"` |
| BOTTOM_NAV_CART | UiAutomator description | `"MY CART"` |
| BOTTOM_NAV_PROFILE | UiAutomator description | `"PROFILE"` |
| FILTERS_ICON | accessibilityId | `"Filters"` |

**Category headings validated (JS_HOME_003/004):**
1. Android
2. Popular on Jetsnack
3. WFH
4. Newly Added
5. Only on Jetsnack

**Key methods:**
- `waitForHomeScreen()` — waits for HOME in bottom nav
- `isBottomNavigationVisible()` — checks all 4 nav items
- `isHomeTabSelected()` — HOME visible/selected
- `isAnyHomeCategoryTitleVisible()` — any category heading on screen
- `areAllHomeCategoriesVisible()` — scrolls to each heading
- `hasSnackCardsVisibleForCategory(heading)` — uses `HomeFeedData.expectedSnacksFor()` to find correct snack per section (avoids false pass from leftover snack on screen)
- `openSnackByName(name)` — scroll + click text
- `openFiltersPanel()` — click Filters icon
- `openCartTab()` / `openSearchTab()` — bottom nav
- `verifyAndTapHomeFilterShortcuts(labels)` — JS_FILTER_007

**Navigation factory used by other pages:**
- CartPage, SearchPage, FiltersPage all call `HomePage.waitForHomeScreen()` first

---

### SnackDetailPage
**Screen:** Product detail after tapping a snack card

**Locators:**
| Name | Strategy | Value |
|------|----------|-------|
| SEE_MORE | UiAutomator text | `"SEE MORE"` |
| ADD_TO_CART | UiAutomator className+instance | `android.widget.Button` instance(1) |
| INCREASE_QTY | accessibilityId | `"Increase"` |
| DECREASE_QTY | accessibilityId | `"Decrease"` |
| SNACK_IMAGE | className | `android.view.View` (Compose renders as View) |

**Default test snack:** Cupcake (via `SnackDetailData.DEFAULT_SNACK`)

**Key methods:**
- `openDefaultSnackFromHome()` — static factory: Home → tap Cupcake → wait for detail
- `isDetailScreenOpenForSnack(name)` — name visible + (SEE MORE or ADD TO CART)
- `isSnackInformationDisplayed(name, tagline, price)` — name, tagline, price, image
- `isPriceDisplayed(price)` — fallback: split ₹ and amount if full string not found
- `canAdjustQuantity()` — qty 1 → tap + → qty 2 → tap - → qty 1
- `isAddToCartTappableWithNoSideEffect(snackName)` — visible, enabled, tap, verify still on detail, qty still 1
- `scrollToQtySection()` — scrollToTextContains("Qty")
- `scrollToSeeMoreIfNeeded()` — optional scroll for SEE MORE

**Known limitation handling:**
After ADD TO CART tap, verifies: still on detail, quantity unchanged at 1, button still visible. Logs: `KNOWN LIMITATION: ADD TO CART tap does not add items or navigate`

---

### FiltersPage
**Screen:** Filters overlay panel from home

**Locators:**
| Name | Strategy | Value |
|------|----------|-------|
| FILTERS_ICON | accessibilityId | `"Filters"` |
| CLOSE_BUTTON | accessibilityId | `"Close"` |
| PANEL_TITLE | UiAutomator text | `"Filters"` |
| MAX_CALORIES_SLIDER | UiAutomator className | `android.widget.SeekBar` |

**Panel sections (FilterData.PANEL_SECTIONS):** Sort, Price, Category, Max Calories, LifeStyle

**Key methods:**
- `openFromHome()` — Home → tap Filters → waitForPanel
- `isPanelOpenWithAllSections()` — title + scroll to each section label
- `scrollToPanelTop()` — scrollToBeginning + scroll Close into view
- `selectSortOption(label)` / `isSortOptionVisible(label)`
- `selectPill(label)` / `isPillVisible(label)` — scroll + click text
- `adjustMaxCaloriesSlider()` — W3C Actions drag 25%→85% of slider width
- `closePanel()` — click Close
- `isPanelClosed()` — Filters icon visible on home again

**Slider implementation detail:**
Uses `PointerInput` TOUCH + `Sequence`: pointerDown at startX, move over 500ms, pointerUp. Y = vertical center of slider rect.

---

### CartPage
**Screen:** My Cart tab

**Locators:**
| Name | Strategy | Value |
|------|----------|-------|
| INCREASE_QTY | UiAutomator description+instance | `"Increase"` instance(0) — first line item |
| DECREASE_QTY | UiAutomator description+instance | `"Decrease"` instance(0) |
| REMOVE_ITEM_BUTTON | UiAutomator className+instance | `android.widget.Button` instance(0) |
| SHIPPING_AMOUNT | UiAutomator text | `"₹3.69"` |
| CHECKOUT | UiAutomator text | `"Checkout"` |
| MY CART nav | UiAutomator description | `"MY CART"` |

**Preloaded cart (from JetSnack SnackRepo):**
| Item | Initial Qty |
|------|-------------|
| Gingerbread | 2 |
| Ice Cream Sandwich | 3 |
| KitKat | 1 |

**Key methods:**
- `openFromHome()` — Home → MY CART tab → waitForCartScreen
- `isCartScreenOpen()` — "Order" header fragment + MY CART nav
- `isCartStructureComplete()` — items, qty labels, +/- controls, remove, Summary, Subtotal
- `incrementGingerbreadQuantity()` — counts visible `"2"` on screen before; taps Increase up to 6 times until no `"2"` visible (Gingerbread was only item with qty 2)
- `decrementGingerbreadQuantity()` — same pattern
- `tapCartControl(locator)` — click with fallback to W3C tap at element center if click fails
- `didOrderSummaryChangeAfterItemRemoved()` — read subtotal/total before → remove first item (Gingerbread) → verify removed, subtotal changed, total changed, shipping ₹3.69 unchanged
- `summaryAmounts()` — collects all visible ₹ texts, takes **last 3** as subtotal/shipping/total (avoids confusing item line prices)
- `tapCheckoutWithNoNavigationExpected()` — tap Checkout, verify still on cart

**Clever qty validation:**
Uses `countVisibleExactText("2")` across all elements — only Gingerbread has qty 2, so increment/decrement success = zero visible "2" on cart. Retries up to 6 times because sample app sometimes ignores tap.

---

### SearchPage
**Screen:** Search tab

**Locators:**
| Name | Strategy | Value |
|------|----------|-------|
| CATEGORIES_TITLE | UiAutomator text | `"Categories"` |
| SEARCH_BAR | XPath | `//android.widget.EditText/android.view.View` |
| SEARCH_INPUT | className | `android.widget.EditText` |
| BACK_FROM_SEARCH | accessibilityId | `"Back"` |
| EMPTY_STATE_IMAGE | UiAutomator className+instance | `android.view.View` instance(9) |
| NO_MATCHES_TEXT | UiAutomator text | `No matches for "organix"` (curly quotes) |
| NO_MATCHES_SUGGESTED | UiAutomator text | `"Try broadening your search"` |

**Key methods:**
- `openFromHome()` — Home → SEARCH tab
- `isLandingCategoriesAndLifestylesVisible()` — all category tiles + lifestyle tiles
- `tapSearchBar()` — click search bar wrapper
- `typeSearchQuery(query)` — wait EditText, clear, sendKeys
- `searchFor(query)` — tap + type
- `areSearchResultsDisplayedForValidTerm()` — search "Apple Sauce", verify "Apple sauce", tagline, ₹2.99
- `isSearchResultCountCorrect()` — verify `"1 items"` label
- `openSearchResultAndVerifyDetail()` — tap result → SnackDetailPage validations
- `isNoResultsEmptyStateDisplayed()` — search "organix", dismiss keyboard, verify image + message + suggestion
- `dismissKeyboard()` — `driver.hideKeyboard()` with catch

**Note:** Valid search term is `"Apple Sauce"` but displayed snack name is `"Apple sauce"` (case difference — search is case-insensitive).

---

## 9. Data Classes — Every Constant

### SnackDetailData
| Constant | Value |
|----------|-------|
| DEFAULT_SNACK | Cupcake |
| DEFAULT_TAGLINE | A tag line |
| DEFAULT_PRICE | ₹2.99 |

### HomeFeedData
Maps category heading → expected snacks (from JetSnack SnackRepo source logic):

| Category | Expected snacks (any one visible = pass) |
|----------|------------------------------------------|
| Android | Cupcake, Donut, Oreo |
| Popular on Jetsnack | Chips, Pretzels, Smoothies, Popcorn, Almonds |
| WFH | Cupcake, Donut, Gingerbread, Oreo |
| Newly Added | Chips, Pretzels, Smoothies, Popcorn, Almonds |
| Only on Jetsnack | Cupcake, KitKat, Nougat, Oreo |

**Why this matters:** Popular/Newly Added use `snacks.subList(14,19)` in app source; other sections use `subList(0,13)`. Test tries each expected snack until one is found in that section — prevents passing because Cupcake from previous section is still on screen.

### CartData
| Constant | Value |
|----------|-------|
| ORDER_HEADER_FRAGMENT | Order |
| SUMMARY_HEADER | Summary |
| SUBTOTAL_LABEL | Subtotal |
| SHIPPING_LABEL | Shipping |
| SHIPPING_AMOUNT | ₹3.69 |
| CHECKOUT_BUTTON | Checkout |
| QTY_LABEL | Qty |
| PRIMARY_CART_ITEM | Gingerbread |
| GINGERBREAD_QTY_DEFAULT | 2 |

### FilterData
| Constant | Values |
|----------|--------|
| PANEL_SECTIONS | Sort, Price, Category, Max Calories, LifeStyle |
| SORT_OPTIONS | Android's favorite (default), Rating, Alphabetical |
| PRICE_OPTIONS | $, $$, $$$, $$$$ |
| CATEGORY_OPTIONS | Chips & crackers, Fruit snacks, Desserts, Nuts |
| LIFESTYLE_OPTIONS | Organic, Gluten-free, Dairy-free, Sweet, Savory |
| HOME_FILTER_SHORTCUTS | Organic, Gluten-free, Dairy-free |
| MAX_CALORIES_SECTION | Max Calories |

### SearchData
| Constant | Value |
|----------|-------|
| CATEGORY_TILES | Chips & crackers, Fruit snacks, Desserts, Nuts |
| LIFESTYLE_TILES | Organic, Gluten Free, Paleo, Vegan |
| RECENT_SEARCH_TERMS | Cheese, Apple Sauce |
| POPULAR_SEARCH_TERMS | Organic, Gluten Free, Paleo |
| VALID_SEARCH_TERM | Apple Sauce |
| VALID_SEARCH_RESULT_SNACK | Apple sauce |
| VALID_SEARCH_TAGLINE | A tag line |
| VALID_SEARCH_PRICE | ₹2.99 |
| VALID_SEARCH_COUNT_LABEL | 1 items |
| NO_RESULTS_TERM | organix |
| NO_RESULTS_MESSAGE | No matches for "organix" (Unicode curly quotes \u201c \u201d) |
| NO_RESULTS_SUGGESTED_TEXT | Try broadening your search |

---

## 10. All 31 Tests — What Each One Does

### HomePageTest (4 tests) — `@BeforeMethod`: waitForHomeScreen

| ID | Method | Smoke | What it validates |
|----|--------|-------|-------------------|
| JS_HOME_001 | jsHome001_launchAppAndVerifyHomeScreenLoads | ✓ | All 4 bottom nav items visible (HOME, SEARCH, MY CART, PROFILE) |
| JS_HOME_002 | jsHome002_verifyDefaultHomeTabSelected | | HOME selected + at least one category title visible |
| JS_HOME_003 | jsHome003_verifyHomeCategoriesDisplayed | | Scroll to all 5 category headings |
| JS_HOME_004 | jsHome004_verifySnacksVisibleUnderCategories | | Each category has at least one expected snack from HomeFeedData |

### SnackDetailTest (4 tests) — `@BeforeMethod`: open Cupcake detail from home

| ID | Method | Smoke | What it validates |
|----|--------|-------|-------------------|
| JS_DETAIL_001 | jsDetail001_openSnackDetailFromHome | ✓ | Detail open for Cupcake (name + SEE MORE or ADD TO CART) |
| JS_DETAIL_002 | jsDetail002_verifySnackInformationOnDetail | | Name, tagline "A tag line", ₹2.99, image |
| JS_DETAIL_006 | jsDetail006_verifyQuantityIncreaseAndDecrease | | Qty 1→2→1 via +/- buttons |
| JS_DETAIL_007 | jsDetail007_verifyAddToCartButton | | ADD TO CART visible, enabled, tappable, no side effect |

**Not automated from CSV:** JS_DETAIL_003 (Details/Ingredients), 004/005 (See More/Less), 008 (recommendations)

### FilterTest (7 tests)

**Setup:** Tests in group `filters` get `@BeforeMethod openFiltersPanel` and `@AfterMethod closeFiltersPanel`

| ID | Method | Smoke | Groups | What it validates |
|----|--------|-------|--------|-------------------|
| JS_FILTER_001 | jsFilter001_openFiltersPanel | ✓ | filters | Panel title + 5 sections; afterMethod asserts panel closed |
| JS_FILTER_002 | jsFilter002_verifySortSelectionState | | filters | Tap each sort option, still visible |
| JS_FILTER_003 | jsFilter003_verifyPricePillSelection | | filters | Select $$$ pill |
| JS_FILTER_004 | jsFilter004_verifyCategoryPillSelection | | filters | Nuts then Desserts pills |
| JS_FILTER_005 | jsFilter005_adjustMaxCaloriesSlider | | filters | Drag SeekBar slider |
| JS_FILTER_006 | jsFilter006_verifyLifestylePillSelection | | filters | Gluten-free, Dairy-free, Sweet |
| JS_FILTER_007 | jsFilter007_verifyHomeFilterShortcuts | | (none) | Home screen shortcuts Organic, Gluten-free, Dairy-free visible + tappable |

**Note on JS_FILTER_007:** CSV title mentions "filter chips after applying filters"; your implementation tests **home lifestyle shortcut pills** beside the Filters icon — still valid filter UX, different angle than CSV wording.

### CartTest (7 tests) — `@BeforeMethod`: openFromHome → cart screen

| ID | Method | Smoke | What it validates |
|----|--------|-------|-------------------|
| JS_CART_001 | jsCart001_navigateToMyCartTab | ✓ | Order header + MY CART nav |
| JS_CART_002 | jsCart002_verifyCartOrderItems | | 3 preloaded items, qty labels, +/-, remove, Summary, Subtotal |
| JS_CART_003 | jsCart003_incrementCartItemQuantity | | Gingerbread qty 2 → increase (no more visible "2") |
| JS_CART_004 | jsCart004_decrementCartItemQuantity | | Gingerbread qty 2 → decrease |
| JS_CART_005 | jsCart005_verifyOrderSummaryAfterRemove | | Remove Gingerbread → subtotal/total change, shipping unchanged |
| JS_CART_006 | jsCart006_verifyCheckoutButton | | Checkout visible and enabled |
| JS_CART_007 | jsCart007_verifyCheckoutAction | | Tap checkout, stay on cart (known no-op) |

**Note on JS_CART_005:** CSV mentions summary after **quantity change**; your test validates summary after **item remove** — still validates order summary math, different trigger.

### SearchTest (9 tests) — `@BeforeMethod`: openFromHome → search tab

| ID | Method | Smoke | What it validates |
|----|--------|-------|-------------------|
| JS_SEARCH_001 | jsSearch001_navigateToSearchTab | ✓ | Categories title visible |
| JS_SEARCH_002 | jsSearch002_verifySearchLandingContent | | All category + lifestyle tiles |
| JS_SEARCH_003 | jsSearch003_verifySearchBarOpensSuggestions | | Back button, Recent + Popular headers |
| JS_SEARCH_004 | jsSearch004_verifyRecentSearches | | Cheese, Apple Sauce under Recent |
| JS_SEARCH_005 | jsSearch005_verifyPopularSearches | | Organic, Gluten Free, Paleo under Popular |
| JS_SEARCH_006 | jsSearch006_verifyValidSearchResults | | Apple Sauce → Apple sauce + tagline + price |
| JS_SEARCH_007 | jsSearch007_verifySearchResultCount | | "1 items" count label |
| JS_SEARCH_008 | jsSearch008_verifySearchResultOpensDetail | | Tap result → detail page full info + ADD TO CART |
| JS_SEARCH_009 | jsSearch009_verifyNoResultsEmptyState | | "organix" → empty image + message + suggestion |

**Not automated:** JS_SEARCH_010 (back from results), 011/012 (category/lifestyle tile taps — manual per CSV, non-functional in build)

---

## 11. CSV Requirements Mapping (42 cases)

### Automated (31)
All `JS_HOME_001–004`, `JS_DETAIL_001–002, 006–007`, `JS_FILTER_001–007`, `JS_CART_001–007`, `JS_SEARCH_001–009`

### Manual / Not automated (11)

| ID | Reason in CSV / project |
|----|-------------------------|
| JS_HOME_005 | Horizontal swipe within category row — gesture-heavy, manual |
| JS_HOME_006 | Scroll stability/performance — visual/exploratory, manual |
| JS_DETAIL_003 | Details/Ingredients content — visual/manual |
| JS_DETAIL_004 | See More expand — minor UX, manual |
| JS_DETAIL_005 | See Less collapse — manual |
| JS_DETAIL_008 | Related recommendations — secondary, manual |
| JS_FILTER_008 | Close panel without changing filters — low priority, manual |
| JS_CART_008 | "Inspired by your cart" section — low priority, manual |
| JS_SEARCH_010 | Back navigation from results — manual |
| JS_SEARCH_011 | Category tile tap — non-functional in build, manual |
| JS_SEARCH_012 | Lifestyle tile tap — non-functional in build, manual |

**CSV originally marked JS_FILTER_005 as manual** — you automated it with W3C drag gesture (good talking point: "I went beyond the CSV automation plan for the slider").

---

## 12. Locator Inventory

### By strategy (project-wide pattern)

**UiAutomator text (exact):**
- Snack names: Cupcake, Gingerbread, Checkout, Filters (panel title), sort options, pills
- Labels: Qty, Summary, Subtotal, Categories, section headers

**UiAutomator textContains:**
- Order (cart header), category headings, ₹ prices

**UiAutomator description (content-desc):**
- HOME, SEARCH, MY CART, PROFILE
- Increase, Decrease (detail page)
- Increase.instance(0), Decrease.instance(0) (cart first line)
- Filters, Close, Back

**accessibilityId:** Same as content-desc in Appium — Filters, Close, Back, Increase, Decrease

**XPath (only Search):**
- `//android.widget.EditText/android.view.View` — search bar tap target

**className + instance (last resort, documented):**
- ADD_TO_CART: Button instance(1)
- REMOVE_ITEM: Button instance(0)
- EMPTY_STATE_IMAGE: View instance(9)
- MAX_CALORIES: SeekBar

**Compose note:** JetSnack is Jetpack Compose; many elements render as `android.view.View` or `android.widget.Button` without resource-id — why text and content-desc are primary strategies.

---

## 13. Known App Limitations & How You Handled Them

| Limitation | Where | Your test approach |
|------------|-------|-------------------|
| ADD TO CART does nothing | SnackDetailPage | Tap button → assert still on detail, qty=1, button visible; log KNOWN LIMITATION |
| Checkout does nothing | CartPage | Tap Checkout → assert cart still open; log KNOWN LIMITATION |
| Category/lifestyle tiles on Search landing | Search | Not automated (JS_SEARCH_011/012 manual) |
| +/- tap sometimes ignored | CartPage | Retry loop up to 6 attempts with wait for qty count change |
| Sample app incomplete e-commerce flow | Overall | Tests guard presence + stability, not unimplemented navigation |

**Interview line:** "I tested what the build actually does and documented gaps instead of writing failing tests for unimplemented features."

---

## 14. Reporting Pipeline

### During test
1. `ReportLog.check/info` → TestNG `Reporter.log` → appears in `test-output/index.html` per test "Messages"
2. Allure listener captures test lifecycle → `target/allure-results/*.json`

### On failure
1. `ScreenshotUtils` → PNG on disk
2. `AllureReporter.attachScreenshot` → embedded in Allure case
3. `Reporter.log("Failure screenshot: ...")` in TestNG output

### After suite
| Output | Path | Use |
|--------|------|-----|
| Allure raw | target/allure-results/ | mvn allure:serve |
| Allure static | target/site/allure-maven-plugin/ | Open index.html offline |
| TestNG summary | test-output/emailable-report.html | One-page pass/fail |
| TestNG detail | test-output/index.html | Per-test messages |
| Screenshots | test-output/screenshots/ | Failure PNGs |

### Test naming in reports
- TestNG method name: `jsCart003_incrementCartItemQuantity`
- Allure display name: `JS_CART_003: Verify quantity can be incremented for cart items` (from description via TestReportListener)

---

## 15. Design Tradeoffs You Made

| Choice | Alternative | Why you chose this |
|--------|-------------|-------------------|
| New session per test | Reuse one session | Isolation > speed; mobile state is messy |
| noReset=true + force-stop | fullReset each test | Faster; force-stop gives clean launch without reinstall |
| Implicit wait = 0 | 10–30s implicit | Predictable explicit waits only |
| By locators in code | @FindBy Page Factory | Clearer on mobile; explicit wait before every action |
| Data classes | CSV @DataProvider | Simpler for assignment scope; constants easy to read |
| UiAutomator first | XPath everywhere | Android-native, faster, less brittle |
| instance(n) locators | Unique ids (none exist) | Last resort for Compose buttons without ids |
| adb install at suite level | Appium app capability only | Reviewer can install once; also works with pre-installed app |
| FilterTest groups for setup | Setup in every test method | DRY; JS_FILTER_007 doesn't open panel unnecessarily |
| Last 3 ₹ amounts for summary | Fixed element indices | Robust when item prices scroll with content |

---

## 16. How To Run From Scratch (No Repo)

### Prerequisites
1. JDK 17 — `java -version`
2. Appium 2.x — `appium --version`, start server on 4723
3. Android SDK / adb — `adb devices` shows device
4. Maven (or Eclipse with m2e + TestNG plugin)
5. APK at `src/test/resources/apps/jetsnack.apk`

### Steps
1. Copy `android-capabilities.properties.template` → set real `udid`
2. Start Appium: `appium` (default 4723)
3. Connect device, USB debugging on
4. Import Maven project, Maven → Update Project
5. Run `testng-smoke.xml` as TestNG Suite (5 tests) OR `testng.xml` (31 tests)
6. After run: `mvn allure:serve` or Eclipse Maven goal `allure:serve`

### Eclipse-specific
- Right-click testng-smoke.xml → Run As → TestNG Suite
- Right-click CartTest → Run As → TestNG Test (single class)
- F5 refresh after run to see target/allure-results

### Override without editing file
```bash
mvn test -Dudid=YOUR_DEVICE_ID -Dappium.server.url=http://127.0.0.1:4723
```

---

## 17. Interview Recall — Mental Model

### If they say "Explain your project in 2 minutes"
1. **What:** E2E Android automation for JetSnack — 31 tests, 5 modules, CSV-mapped
2. **How:** Java/Maven/TestNG/Appium/Allure, Page Object Model
3. **Architecture:** Thin tests → page objects → BasePage → DriverManager → Appium
4. **Reliability:** New session per test, explicit waits, force-stop, scroll before assert
5. **Result:** 31/31 passed, Allure + TestNG reports, README for reviewers
6. **Maturity:** Documented app limits (Add to Cart, Checkout), smoke suite, adb lifecycle

### If they say "Walk me through one test"
Pick **JS_CART_005** or **JS_SEARCH_009**:
- BeforeMethod opens screen
- Page method does multi-step validation with ReportLog
- Assert at end
- AfterMethod screenshot-on-fail, quit, force-stop

### If they say "Show me a hard problem you solved"
Pick one:
1. **Cart qty increment** — only Gingerbread has qty 2; count all visible "2" on screen instead of fragile instance locators; retry for flaky taps
2. **HomeFeedData** — map snacks to correct category from app source to avoid false positives when scrolling
3. **Filter slider** — W3C Actions drag instead of simple click
4. **Search empty state** — curly quotes in "No matches for "organix"" + dismiss keyboard before assert
5. **Order summary** — take last 3 ₹ amounts from visible list to distinguish summary from line items

### If they say "What would you improve?"
CI/CD, parallel on BrowserStack, CSV data-driven tests, retry listener, remove instance() locators if app adds test tags, visual regression

### Numbers to memorize
- **31** tests automated, **42** in CSV, **11** manual
- **5** modules, **5** smoke tests
- **15s** wait, **500ms** poll, **0** implicit wait
- **120s** newCommandTimeout, **120s** adb install timeout
- App package: **com.example.jetsnack**
- Appium default: **http://127.0.0.1:4723**

---

*End of deep notes. Pair with `JetSnack-Interview-Cheat-Sheet.pdf` for quick glance and `JetSnack-Interview-QA-Cheat-Sheet.pdf` for Q&A drill.*
