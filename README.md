# JetSnack Android Test Automation Framework

End-to-end UI automation for the **JetSnack** sample app (`com.example.jetsnack`), using **Appium**, **Selenium 4**, **TestNG**, **Java 17**, and **Allure**. Five modules (Home, Snack Detail, Filters, Cart, Search) map to `src/test/resources/testdata/jetsnack_final_tc's.csv`.

---

## Reviewer quick start

Five steps to validate the framework without reading the full doc first:

1. **Install JDK 17, Appium 2.x, and Android SDK (`adb`)** — verify with `java -version` and `adb devices`.
2. **Configure the device** — copy [`android-capabilities.properties.template`](src/test/resources/config/android-capabilities.properties.template) to `android-capabilities.properties` (or edit the existing file) and set `udid` from `adb devices`. Add APK at [`src/test/resources/apps/jetsnack.apk`](src/test/resources/apps/jetsnack.apk) if using suite install.
3. **Start Appium** — default URL `http://127.0.0.1:4723`; connect phone/emulator and confirm it appears in `adb devices`.
4. **Run tests (Eclipse)** — import as Maven project → **Maven → Update Project** → right-click [`testng-smoke.xml`](src/test/resources/testng-smoke.xml) → **Run As → TestNG Suite** (~5 tests, one per module). Full regression: [`testng.xml`](src/test/resources/testng.xml).
5. **Open the Allure report** — after the run, confirm `target/allure-results` exists → right-click [`pom.xml`](pom.xml) → **Run As → Maven build...** → Goals: `allure:serve` → **Run** (browser opens with pass/fail summary, steps, and failure screenshots). Optional: TestNG HTML at `test-output/index.html`.

> **Note:** Reviewers may not execute on a physical device; this flow shows the project is runnable and reportable with standard mobile tooling.

---

## Tech stack

| Component | Version / tool |
|-----------|----------------|
| Language | Java 17 |
| Build | Maven 3.8+ (Eclipse m2e works without `mvn` on PATH) |
| Test runner | TestNG 7.10.2 |
| Reporting | Allure 2.29 (`allure-testng`) + TestNG HTML |
| Mobile automation | Appium Java Client 9.4.0 |
| Browser/driver API | Selenium 4.26.0 |
| Android driver | UiAutomator2 |
| Logging | SLF4J 2.0 + Logback 1.5 |

---

## Framework overview

**Thin tests, fat page objects** — tests assert; pages hold locators, actions, and `ReportLog` steps.

```text
TestNG tests → Page objects → BasePage / DriverManager / ConfigReader → Appium → Device
```

| Layer | Role |
|-------|------|
| `tests/` | Assertions, `@Test(description = "JS_...")`, smoke `groups` |
| `pages/` | UI actions and validations |
| `data/` | Module constants (snack names, filters, cart values) |
| `main/` | Driver factory, adb lifecycle, waits, screenshots |

**Suite (optional):** With `app.apk` set, `AppSuiteListener` installs the app before the first test if missing, uninstalls after the suite.

**Per test:** New Appium session → run → failure screenshot + Allure attachment → `driver.quit()` → adb `force-stop`. Implicit wait is **0**; explicit waits default **15s** (poll **500ms**).

---

## Project structure

```text
com.jetsnack.app/
├── pom.xml
├── src/main/java/.../config, driver, pages, utils
└── src/test/
    ├── java/.../base, listeners, pages, report, tests
    └── resources/
        ├── testng.xml              # Full regression
        ├── testng-smoke.xml        # 5 smoke tests
        ├── allure.properties
        ├── config/android-capabilities.properties
        ├── apps/jetsnack.apk       # Add APK to repo (see apps/README.txt)
        └── testdata/jetsnack_final_tc's.csv
```

---

## Test coverage

| Class | Module | Examples |
|-------|--------|----------|
| `HomePageTest` | Home | JS_HOME_001 – 004 |
| `SnackDetailTest` | Detail | JS_DETAIL_001, 002, 006, 007 |
| `FilterTest` | Filters | JS_FILTER_001 – 007 |
| `CartTest` | My Cart | JS_CART_001 – 007 |
| `SearchTest` | Search | JS_SEARCH_001 – 009 |

| Suite | How to run | Scope |
|-------|------------|--------|
| **Smoke** | `testng-smoke.xml` or `mvn test -Dgroups=smoke` | 5 tests (~10–15 min) |
| **Full** | `testng.xml` or `mvn test` | All automated cases |

---

## Setup (detailed)

### Prerequisites

JDK 17 · Appium 2.x · `adb` (Android SDK) · device/emulator · Eclipse + TestNG plugin (optional) · Maven via Eclipse m2e or CLI

### Capabilities

Edit [`android-capabilities.properties`](src/test/resources/config/android-capabilities.properties):

| Key | Purpose |
|-----|---------|
| `udid` | From `adb devices` (required) |
| `appPackage` / `appActivity` | `com.example.jetsnack` / `com.example.jetsnack.ui.MainActivity` |
| `appium.server.url` | Default `http://127.0.0.1:4723` |
| `noReset` | `true` — data kept; app force-stopped between tests |
| `app.apk` | e.g. `apps/jetsnack.apk` — suite adb install/uninstall |
| `app.uninstall.after.suite` | `true` — remove app after suite |

Override at runtime: `-Dudid=...`, `-Dappium.server.url=...`, etc. (see `ConfigReader`).

### APK and app lifecycle

1. Add APK: `src/test/resources/apps/jetsnack.apk`
2. Keep `app.apk=apps/jetsnack.apk` in properties
3. Suite start: install if package absent · Suite end: uninstall (disable with `app.uninstall.after.suite=false`)

Comment out `app.apk` to use a pre-installed app only.

---

## Running tests

### Eclipse

1. **Maven → Update Project**
2. Set `udid` in capabilities; add APK if using suite install
3. Start Appium; verify `adb devices`
4. **Run As → TestNG Suite** on `testng-smoke.xml` (quick) or `testng.xml` (full)
5. Single module: **Run As → TestNG Test** on e.g. `CartTest`

### Maven CLI

```bash
mvn clean test              # full suite (testng.xml)
mvn test -Dgroups=smoke     # smoke only
mvn test -Dtest=CartTest    # one class
```

---

## Reporting

| Output | Location |
|--------|----------|
| **Allure (primary)** | `target/allure-results/` → serve as HTML |
| TestNG HTML | `test-output/index.html` |
| Failure PNGs | `test-output/screenshots/` + Allure **Attachments** |
| Steps | `ReportLog` → Allure test body (PASS/FAIL lines) |

Failed tests: `ScreenshotUtils` saves a PNG before session quit; `AllureReporter` embeds it as **Failure screenshot**. Test names in Allure come from `@Test(description = "JS_...")`.

### Allure report in Eclipse (no `mvn` on PATH)

**After** a TestNG suite run:

1. Refresh project (**F5**) — check `target/allure-results` has files.
2. Right-click **`pom.xml`** → **Run As → Maven build...**
3. **Goals:** `allure:serve` → **Run**
4. Browser opens the dashboard (**Overview** = totals; failed test → **Attachments** → screenshot).
5. Stop the server: red **Terminate** in Console or Ctrl+C in Terminal.

Save the configuration as **Allure Serve** under **Run → Run Configurations → Maven Build** for reuse.

**CLI (if Maven is on PATH):** `mvn allure:serve` or `allure serve target/allure-results`

---

## Locator strategy

| Strategy | Use |
|----------|-----|
| UiAutomator `text` / `textContains` | Labels, snack names, prices |
| UiAutomator `description` | Bottom nav (HOME, SEARCH, MY CART, PROFILE) |
| `accessibilityId` | Icons (Filters, Close, +/-) |
| XPath | Rare (e.g. search bar) |
| `instance(n)` | Last resort (documented in pages) |

---

## Design notes

| Goal | Approach |
|------|----------|
| Robust | Explicit waits only; scroll before off-screen checks |
| Isolated | New session per test; adb force-stop after quit |
| Maintainable | POM + module data classes |
| Traceable | CSV-aligned `@Test` descriptions; smoke group |
| Reportable | Allure suite view + step logs + failure screenshots |

**Known app limits (documented in tests):** Add to Cart and Checkout do not change navigation in this sample build; tests assert visibility/tap and no crash.

---

## Troubleshooting

| Issue | Fix |
|-------|-----|
| Missing `udid` | Set in properties or `-Dudid=...` |
| Appium / session errors | Appium running; URL matches; device in `adb devices` |
| APK not found | File at `src/test/resources/apps/jetsnack.apk`; check `app.apk` path |
| Empty Allure report | Run suite first; open `target/allure-results` |
| `mvn` not recognized | Use Eclipse **Maven build** with goal `allure:serve` (see above) |
| Stale state | Ensure tearDown runs; try `noReset=false` temporarily |
| Element not found | UI/locator drift or slow device — adjust page waits/locators |

---

## Extending

Add pages under `pages/`, data under `data/`, tests with `JS_*` descriptions, register classes in `testng.xml`, tag smoke with `groups = "smoke"` where appropriate.

---

## Before sharing (zip / Git)

### Source zip (code review only)

Include: `src/`, `pom.xml`, `README.md`, `.gitignore`, Eclipse `.classpath` / `.project` (optional).  
Omit: `target/`, `test-output/` (regenerated on the reviewer’s machine).

### Demo zip (second-round interview — include run results)

Keeping **`target/`** and **`test-output/`** is fine to show a real run. Suggested layout:

| Include | Purpose |
|---------|---------|
| `target/allure-results/` | Raw Allure data — reviewer runs `allure:serve` or you pre-generate HTML (below) |
| `target/site/allure-maven-plugin/` | **Best for interview** — static Allure HTML after `mvn allure:report` (Eclipse: Maven goal `allure:report`); open `index.html` in a browser, no server |
| `test-output/index.html` | TestNG report |
| `test-output/screenshots/` | Failure PNGs (if any) |
| `test-output/emailable-report.html` | One-page pass/fail summary |

Optional trim (reduces noise, avoids one Maven metadata leak): omit `target/classes/`, `target/test-classes/`, `target/surefire-reports/` — not needed to view reports.

**Privacy note:** TestNG HTML may show your PC path (e.g. `C:\Users\...`). That is usually acceptable for a live demo; for anonymous share, use the static Allure site folder only or re-run and zip on a neutral path.

**Git:** `.gitignore` still excludes `target/` and `test-output/` so local runs are not committed by mistake. Your **zip** can include them even when using Git.

**Secrets:** `android-capabilities.properties` in `src/` must stay placeholder-only. Never zip real `udid` values — use `<your-device-udid-from-adb-devices>` or a local override file (gitignored).

---

## License & attribution

Educational / assignment use. Adjust package, capabilities, and locators for other JetSnack builds or forks.
