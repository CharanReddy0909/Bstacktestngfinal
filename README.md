# BStackDemo TestNG Parallel Maven Project

This is a TestNG-only Java Selenium Maven project for BStackDemo.

## What it contains

- Java Selenium automation
- TestNG-only test cases, no Cucumber feature files
- Parallel execution on Chrome and Edge using `testng.xml`
- Browser-specific driver handled by Selenium Manager
- Real-time pincode lookup through browser-based Postal PIN Code API tab
- Email validation using browser HTML5 validation plus regex
- Failure screenshots saved under `screenshots/`
- TestNG reports generated under `target/testng-reports/`

## Project structure

```text
bstackdemo-testng-parallel
├── pom.xml
├── testng.xml
├── README.md
└── src/test
    ├── java/com/bstackdemo
    │   ├── base
    │   │   ├── BaseTest.java
    │   │   └── DriverFactory.java
    │   ├── listeners
    │   │   └── TestListener.java
    │   ├── tests
    │   │   └── BStackDemoTest.java
    │   └── utils
    │       ├── ConfigReader.java
    │       ├── ElementUtil.java
    │       ├── ScreenshotUtil.java
    │       └── ValidationUtil.java
    └── resources
        └── config.properties
```

## How to run

```bash
mvn clean test
```

This starts Chrome and Edge in parallel because `testng.xml` uses:

```xml
<suite parallel="tests" thread-count="2">
```

## Run from Eclipse

1. Import project as Existing Maven Project.
2. Right-click `pom.xml` → Maven → Update Project.
3. Right-click `testng.xml` → Run As → TestNG Suite.

## Notes

- Chrome and Edge must be installed.
- Selenium Manager downloads/uses drivers automatically.
- Real-time pincode tests need internet access from the browser.
- If Edge driver download is blocked, update Edge or allow Selenium Manager network access.
