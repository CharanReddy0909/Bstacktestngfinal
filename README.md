# BStackDemo Selenium TestNG Automation Framework

## Technologies

- Java 17
- Selenium WebDriver
- TestNG
- Maven
- Page Object Model
- Log4j 2
- Apache POI
- Excel Data-Driven Testing
- TestNG Listeners
- Parallel Browser Execution

## Browsers

- Chrome
- Edge
- Firefox support available in DriverFactory

## Project Design

- BaseTest manages test setup and teardown.
- DriverFactory creates browser instances.
- ThreadLocal supports parallel execution.
- Page classes contain locators and browser actions.
- Test classes contain assertions and test logic.
- ExcelUtil reads test data from Excel.
- Log4j records execution information.
- TestListener captures screenshots for failed tests.

## Run Tests

```bash
mvn clean test