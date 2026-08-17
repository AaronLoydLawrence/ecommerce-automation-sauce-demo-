# E-Commerce Automation Framework BAT/IT/2324/F/035 A.L.Lawrence

A production-grade Selenium + TestNG automation framework targeting
**[Sauce Demo](https://www.saucedemo.com)** — a public e-commerce demo application.

---

## Table of Contents
1. [Framework Overview](#1-framework-overview)
2. [Technology Stack](#2-technology-stack)
3. [Project Structure](#3-project-structure)
4. [Prerequisites](#4-prerequisites)
5. [Project Setup Steps](#5-project-setup-steps)
6. [Configuration](#6-configuration)
7. [How to Execute Tests](#7-how-to-execute-tests)
8. [Framework Architecture](#8-framework-architecture)
9. [Test Coverage](#9-test-coverage)
10. [Reporting](#10-reporting)
11. [Dependencies Used](#11-dependencies-used)

---

## 1. Framework Overview

| Feature | Implementation |
|---|---|
| Design Pattern | **Page Object Model (POM)** |
| Test Framework | **TestNG** |
| Build Tool | **Apache Maven** |
| Browser Automation | **Selenium WebDriver 4** |
| Driver Management | **WebDriverManager** (auto-downloads drivers) |
| Reporting | **ExtentReports 5** (dark-themed HTML) |
| Logging | **Log4j 2** (console + rolling file) |
| Assertions | **TestNG Assert** (wrapped with report logging) |
| Screenshots | Auto-captured on test failure |
| Base Configuration | `config.properties` — single source of truth |

---

## 2. Technology Stack

| Area | Tool / Library | Version |
|---|---|---|
| Language | Java | 11+ |
| Browser Automation | Selenium WebDriver | 4.18.1 |
| Test Framework | TestNG | 7.9.0 |
| Driver Management | WebDriverManager | 5.7.0 |
| Reporting | ExtentReports | 5.1.1 |
| Logging | Log4j 2 | 2.23.0 |
| Build Tool | Apache Maven | 3.8+ |
| IDE (recommended) | IntelliJ IDEA | Any recent |

---

## 3. Project Structure

```
ecommerce-automation/
│
├── pom.xml                             # Maven build file & all dependencies
├── README.md                           # This file
├── TestCases.md                        # Formal test case document
│
├── src/
│   ├── main/java/com/automation/
│   │   ├── base/
│   │   │   └── BasePage.java           # Superclass for all Page Objects
│   │   ├── pages/
│   │   │   ├── LoginPage.java          # Login screen POM
│   │   │   ├── InventoryPage.java      # Product listing POM
│   │   │   ├── ProductDetailPage.java  # Product detail POM
│   │   │   ├── CartPage.java           # Shopping cart POM
│   │   │   └── CheckoutPage.java       # Checkout (all 3 steps) POM
│   │   ├── listeners/
│   │   │   └── TestListener.java       # TestNG → ExtentReports bridge
│   │   └── utils/
│   │       ├── ConfigReader.java       # Reads config.properties (singleton)
│   │       ├── DriverManager.java      # ThreadLocal WebDriver factory
│   │       ├── ExtentReportManager.java# Singleton report manager
│   │       ├── ScreenshotUtil.java     # On-failure screenshot capture
│   │       └── WaitUtils.java          # Explicit wait helpers
│   │
│   └── test/
│       ├── java/com/automation/
│       │   ├── base/
│       │   │   └── BaseTest.java       # @BeforeMethod / @AfterMethod + assertion helpers
│       │   └── tests/
│       │       ├── LoginTests.java     # TC01–TC04
│       │       ├── InventoryTests.java # TC05–TC08
│       │       ├── CartTests.java      # TC09–TC12
│       │       ├── CheckoutTests.java  # TC13–TC15
│       │       └── E2ETests.java       # TC16–TC18 (full E2E)
│       └── resources/
│           ├── config.properties       # All test data & settings
│           ├── log4j2.xml              # Log4j 2 configuration
│           └── testng.xml              # TestNG suite file
│
└── test-output/                        # Auto-created at runtime
    ├── reports/                        # ExtentReport HTML files
    ├── screenshots/                    # Failure screenshots
    └── logs/                           # automation.log
```

---

## 4. Prerequisites

Ensure the following are installed before running the project:

| Tool | Minimum Version | Check Command |
|---|---|---|
| **Java JDK** | 11 | `java -version` |
| **Apache Maven** | 3.8 | `mvn -version` |
| **Google Chrome** | Latest stable | Open Chrome → `chrome://version` |
| **IntelliJ IDEA** | Any recent | — |

> **Note:** You do **not** need to manually download ChromeDriver — WebDriverManager handles that automatically at runtime.

---

## 5. Project Setup Steps

### Step 1 — Extract the Project

Locate the downloaded `ecommerce-automation.zip` file and extract it.

You can extract it by right-clicking the ZIP file and selecting **"Extract All"**.

After extracting, you will see a folder called `ecommerce-automation` containing `pom.xml` and the `src` folder.

---

### Step 2 — Open the Project in IntelliJ IDEA

1. Open **IntelliJ IDEA**
2. Click **File → Open**
3. Browse to the extracted folder and select the **`ecommerce-automation`** folder (the one that contains `pom.xml`)
4. Click **OK**
5. When prompted **"Trust and Open Project?"** → click **Trust Project**

---

### Step 3 — Load Maven Dependencies

When the project opens, a popup appears at the bottom right:

> *"Maven build scripts found"*

Click **"Load Maven Project"**

If the popup does not appear, do it manually:
- Right-click `pom.xml` in the left panel → **Maven → Reload Project**

Wait for the progress bar at the bottom of IntelliJ to finish. This downloads all required libraries (Selenium, TestNG, ExtentReports, etc.) automatically from the internet.

---

### Step 4 — Set the Java SDK to Java 11

1. Go to **File → Project Structure** (or press `Ctrl + Alt + Shift + S`)
2. Under **Project**, set:
   - **SDK** → Java 11
   - **Language Level** → 11
3. Click **Apply → OK**

> If Java 11 is not listed, click **"Add SDK → Download JDK"**, select version **11**, and download it.

---

### Step 5 — Verify the Project Compiles

In the IntelliJ terminal (**View → Tool Windows → Terminal**), run:

```bash
cd "path\to\ecommerce-automation"
mvn compile
```

You should see:
```
[INFO] BUILD SUCCESS
```

If you see `BUILD SUCCESS`, the project is fully set up and ready to run.

---

### Step 6 — Install the TestNG Plugin (if not already installed)

1. Go to **File → Settings** (or `Ctrl + Alt + S`)
2. Click **Plugins** on the left
3. Search for **"TestNG"**
4. If it shows **Install**, click it and restart IntelliJ
5. If it shows **Installed** (with a tick), you are good to go

---

## 6. Configuration

All settings live in one place:

**`src/test/resources/config.properties`**

```properties
# Browser: chrome | firefox | edge
browser=chrome
headless=false

# Application URL
url=https://www.saucedemo.com

# Credentials
valid.username=standard_user
valid.password=secret_sauce
locked.username=locked_out_user
locked.password=secret_sauce
invalid.username=invalid_user
invalid.password=wrong_password

# Timeouts (seconds)
implicit.wait=10
explicit.wait=15
page.load.timeout=30

# Checkout test data
checkout.firstname=John
checkout.lastname=Doe
checkout.zipcode=10001
```

### Running in headless mode
Set `headless=true` in `config.properties` — browser will not open visually, tests run in the background.

### Switching browsers
Change `browser=firefox` or `browser=edge` — no code changes required.

---

## 7. How to Execute Tests

### Option A — Run Full Suite via Maven (Recommended)

Open the IntelliJ terminal (**View → Tool Windows → Terminal**) and run:

```bash
mvn clean test
```

This runs all 18 test cases in order and generates the ExtentReport automatically.

---

### Option B — Run via IntelliJ Maven Panel

1. Open the **Maven** panel on the right side of IntelliJ
2. Expand your project → **Lifecycle**
3. Double-click **clean** first
4. Then double-click **test**

---

### Option C — Create a TestNG Run Configuration

1. Go to **Run → Edit Configurations**
2. Click **"+"** → select **TestNG**
3. Fill in:

| Field | Value |
|---|---|
| Name | Full Suite |
| Test kind | Suite |
| Suite | `src/test/resources/testng.xml` |
| Working directory | `$MODULE_WORKING_DIR$` |

4. Click **Apply → OK**
5. Click the green **▶ Run** button at the top right of IntelliJ

---

### Option D — Run a Single Test Class

1. In the left panel navigate to `src/test/java/com/automation/tests/`
2. Right-click any test class (e.g. `LoginTests`) → **Run 'LoginTests'**

Or open the file and press **Ctrl + Shift + F10**

---

### Run Specific Modules via Terminal

```bash
# Login tests only
mvn clean test -Dtest=LoginTests

# Cart tests only
mvn clean test -Dtest=CartTests

# Checkout tests only
mvn clean test -Dtest=CheckoutTests

# End-to-End tests only
mvn clean test -Dtest=E2ETests
```

---

### Troubleshooting Common Run Errors

| Error | Fix |
|---|---|
| `mvn not recognized` | Use IntelliJ terminal, not Windows PowerShell |
| `No POM in this directory` | Run `cd` into the folder that contains `pom.xml` first |
| `ExceptionInInitializerError` | Set Project SDK to Java 11 in File → Project Structure |
| Red underlines in code | Right-click `pom.xml` → Maven → Reload Project |
| Chrome doesn't open | Make sure Google Chrome is installed and `headless=false` in config |

---

## 8. Framework Architecture

### Page Object Model (POM)
Each page of the application has a dedicated class in `com.automation.pages`.
- `BasePage` provides shared helpers (`click`, `type`, `getText`, JS utilities)
- All locators use `@FindBy` annotations (PageFactory pattern)
- Page methods return `this` or the next Page Object for method chaining

### Driver Management (ThreadLocal)
`DriverManager` stores the `WebDriver` in a `ThreadLocal<WebDriver>`.
This allows parallel test execution — each thread has its own isolated browser.

### Configuration Management
`ConfigReader` is a singleton that reads `config.properties` on first access and caches it.
All test data (URLs, credentials, timeouts) is driven from this one file.

### Reporting Pipeline
```
TestNG events
    → TestListener (ITestListener)
        → ExtentReportManager (creates/logs ExtentTest)
            → ScreenshotUtil (on failure)
                → HTML report written to test-output/reports/
```

### Assertion Strategy
`BaseTest` wraps `Assert.*` with step logging so every assertion appears in both the log file and the ExtentReports HTML.

---

## 9. Test Coverage

| TC | Test Name | Type | Module |
|---|---|---|---|
| TC01 | Valid login navigates to inventory | Positive | Login |
| TC02 | Invalid credentials show error | Negative | Login |
| TC03 | Locked-out user shows error | Negative | Login |
| TC04 | Logout redirects to login page | Positive | Login |
| TC05 | Inventory displays 6 products | Validation | Inventory |
| TC06 | Sort by price low to high | Positive | Inventory |
| TC07 | Sort by name Z to A | Positive | Inventory |
| TC08 | Product detail page opens | Positive | Inventory |
| TC09 | Add single product updates badge | Positive | Cart |
| TC10 | Add multiple products all appear | Positive | Cart |
| TC11 | Remove product from cart | Positive | Cart |
| TC12 | Cart persists after navigation | Positive | Cart |
| TC13 | Empty checkout fields show error | Negative | Checkout |
| TC14 | Valid info advances to overview | Positive | Checkout |
| TC15 | Order total positive + completes | Validation | Checkout |
| TC16 | Full purchase journey E2E | E2E | All |
| TC17 | Add from detail page → checkout | E2E | All |
| TC18 | Sort high-low → most expensive → checkout | E2E | All |

**Total: 18 test cases** · 12 Positive · 3 Negative · 3 End-to-End

---

## 10. Reporting

After each run, find the HTML report at:
```
test-output/reports/ExtentReport_<timestamp>.html
```

To open the report in IntelliJ:
1. In the left panel navigate to `test-output/reports/`
2. Right-click the `ExtentReport_<timestamp>.html` file
3. Click **Open In → Browser → Chrome**

If the `test-output` folder is not visible, click the **refresh icon** at the top of the project panel.

The report includes:
- Pass / Fail / Skip status per test
- Step-by-step log with timestamps
- Failure screenshots embedded inline
- System info (OS, browser, Java version, tester name)
- Category tags per module

Log file location:
```
test-output/logs/automation.log
```

---

## 11. Dependencies Used

| Dependency | Purpose |
|---|---|
| `selenium-java 4.18.1` | Browser automation |
| `webdrivermanager 5.7.0` | Auto-downloads browser drivers |
| `testng 7.9.0` | Test framework, annotations, assertions |
| `extentreports 5.1.1` | Rich HTML test reports |
| `log4j-api / log4j-core 2.23.0` | Structured logging |
| `commons-io 2.15.1` | File utilities for screenshot saving |

All dependencies are declared in `pom.xml` and fetched automatically by Maven on first run.
