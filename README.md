# BStackDemo Selenium TestNG Automation Framework

## Overview

This project is a Selenium automation framework developed for testing the **BStackDemo e-commerce application**.

It uses:

* Java
* Selenium WebDriver
* TestNG
* Maven
* Page Object Model
* Apache POI
* Log4j 2
* TestNG Listeners
* ThreadLocal WebDriver
* Parallel Cross-Browser Testing

The framework automates major workflows such as login, product validation, cart operations, checkout, and browser compatibility testing.

---

## Project Structure

```text
Bstacktestngfinal/
│
├── src/
│   ├── main/java/com/bstackdemo/
│   │   ├── base/
│   │   │   └── BaseTest.java
│   │   │
│   │   ├── driver/
│   │   │   └── DriverFactory.java
│   │   │
│   │   ├── pages/
│   │   │   ├── HomePage.java
│   │   │   ├── LoginPage.java
│   │   │   ├── ProductPage.java
│   │   │   ├── CartPage.java
│   │   │   └── CheckoutPage.java
│   │   │
│   │   └── utils/
│   │       ├── ConfigReader.java
│   │       ├── ElementUtil.java
│   │       ├── ExcelUtil.java
│   │       ├── ScreenshotUtil.java
│   │       └── ValidationUtil.java
│   │
│   └── test/
│       ├── java/com/bstackdemo/
│       │   ├── dataproviders/
│       │   │   └── TestDataProvider.java
│       │   │
│       │   ├── listeners/
│       │   │   └── TestListener.java
│       │   │
│       │   └── tests/
│       │       ├── LoginTest.java
│       │       ├── ProductTest.java
│       │       ├── CartTest.java
│       │       ├── CheckoutTest.java
│       │       └── CompatibilityTest.java
│       │
│       └── resources/
│           ├── config/
│           ├── testdata/
│           └── log4j2.xml
│
├── screenshots/
├── logs/
├── pom.xml
├── testng.xml
└── README.md
```

---

## Package Description

### `base`

Contains `BaseTest.java`.

Responsible for:

* Browser setup
* Driver initialization
* Page Object initialization
* Test cleanup
* Browser closing

---

### `driver`

Contains `DriverFactory.java`.

Responsible for:

* Chrome, Edge, and Firefox driver creation
* Browser options
* Headless execution
* Timeout configuration
* ThreadLocal WebDriver management

ThreadLocal allows browsers to run safely in parallel.

---

### `pages`

Contains Page Object Model classes.

* `HomePage` – home page and product listing actions
* `LoginPage` – login and logout functionality
* `ProductPage` – product-related actions
* `CartPage` – cart operations
* `CheckoutPage` – checkout workflow

---

### `utils`

Contains reusable framework utilities.

* `ConfigReader` – reads configuration values
* `ElementUtil` – reusable Selenium actions and waits
* `ExcelUtil` – reads Excel test data
* `ScreenshotUtil` – captures screenshots
* `ValidationUtil` – reusable validation methods

---

### `dataproviders`

Contains `TestDataProvider.java`.

Provides test data to TestNG test methods using `@DataProvider`.

---

### `listeners`

Contains `TestListener.java`.

Used for:

* Test start events
* Passed test events
* Failed test events
* Skipped test events
* Failure screenshot handling

---

### `tests`

Contains the main TestNG test classes:

* Login tests
* Product tests
* Cart tests
* Checkout tests
* Browser compatibility tests

---

## Framework Execution Flow

```text
testng.xml
     ↓
BaseTest
     ↓
DriverFactory
     ↓
Browser Launch
     ↓
Test Class
     ↓
Page Object
     ↓
ElementUtil
     ↓
BStackDemo Application
     ↓
Assertion
     ↓
PASS / FAIL
```

---

## Parallel Browser Execution

The project uses TestNG parallel execution.

```xml
parallel="tests"
thread-count="2"
```

Current suite execution:

```text
Thread 1 → Chrome Tests

Thread 2 → Edge Tests
```

Each thread gets its own WebDriver instance using `ThreadLocal<WebDriver>`.

---

## Main Test Areas

The project covers:

* Login validation
* Invalid credential validation
* Logout
* Product listing
* Product sorting
* Product selection
* Add to cart
* Remove from cart
* Quantity validation
* Checkout validation
* Browser compatibility testing

---

## Run the Project

Clone the repository:

```bash
git clone https://github.com/CharanReddy0909/Bstacktestngfinal.git
```

Navigate to the project:

```bash
cd Bstacktestngfinal
```

Run the tests:

```bash
mvn clean test
```

You can also run:

```text
testng.xml
```

as a **TestNG Suite** from Eclipse or IntelliJ IDEA.

---

## Reports and Screenshots

TestNG reports are generated after execution.

Common report location:

```text
test-output/index.html
```

Failure screenshots are stored in:

```text
screenshots/
```

Logs are stored in:

```text
logs/
```

---

## Framework Features

* Page Object Model
* Data-Driven Testing
* Reusable utility methods
* Cross-browser support
* Parallel execution
* Thread-safe WebDriver management
* Logging
* Screenshot capture
* TestNG Listeners
* Maven execution

---

