package com.bstackdemo.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;


public class ElementUtil {

    private final WebDriver driver;

    private final WebDriverWait wait;


    public ElementUtil(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(
                        ConfigReader.timeout()
                )
        );
    }


    public WebElement visible(By locator) {

        return wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(
                                locator
                        )
        );
    }


    public WebElement clickable(By locator) {

        return wait.until(
                ExpectedConditions
                        .elementToBeClickable(
                                locator
                        )
        );
    }


    public void click(By locator) {

        WebElement element =
                clickable(locator);

        click(element);
    }


    public void click(WebElement element) {

        try {

            wait.until(
                    ExpectedConditions
                            .elementToBeClickable(
                                    element
                            )
            ).click();

        } catch (ElementClickInterceptedException e) {

            ((JavascriptExecutor) driver)
                    .executeScript(
                            "arguments[0].click();",
                            element
                    );
        }
    }


    public void type(
            By locator,
            String value) {

        WebElement element =
                visible(locator);

        element.clear();

        element.sendKeys(
                value == null ? "" : value
        );
    }


    public String text(By locator) {

        return visible(locator)
                .getText()
                .trim();
    }


    public List<WebElement> all(
            By locator) {

        return driver.findElements(locator);
    }


    public boolean exists(By locator) {

        return !driver
                .findElements(locator)
                .isEmpty();
    }


    public boolean isDisplayed(By locator) {

        try {

            return driver
                    .findElement(locator)
                    .isDisplayed();

        } catch (RuntimeException e) {

            return false;
        }
    }


    public void waitForAtLeastOne(
            By locator) {

        wait.until(
                driver ->
                        !driver
                                .findElements(locator)
                                .isEmpty()
        );
    }


    public void waitForPageReady() {

        wait.until(driver -> {

            Object result =
                    ((JavascriptExecutor) driver)
                            .executeScript(
                                    "return document.readyState"
                            );

            return "complete"
                    .equals(result);
        });
    }


    public void clear(By locator) {

        WebElement element =
                visible(locator);

        element.clear();
    }


    public WebDriverWait getWait() {

        return wait;
    }
}