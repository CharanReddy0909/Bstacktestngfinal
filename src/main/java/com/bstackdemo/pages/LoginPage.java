package com.bstackdemo.pages;

import com.bstackdemo.utils.ConfigReader;
import com.bstackdemo.utils.ElementUtil;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Locale;


public class LoginPage {

    private static final Logger logger =
            LogManager.getLogger(LoginPage.class);


    private final WebDriver driver;
    private final ElementUtil elementUtil;
    private final WebDriverWait wait;


    private final By signInLink =
            By.id("signin");

    private final By logoutLink =
            By.id("logout");

    private final By usernameInput =
            By.id("react-select-2-input");

    private final By passwordInput =
            By.id("react-select-3-input");

    private final By loginButton =
            By.id("login-btn");

    private final By dropdownOptions =
            By.xpath(
                    "//*[contains(@id,'react-select') "
                            + "and contains(@id,'option')]"
            );


    public LoginPage(WebDriver driver) {

        this.driver = driver;

        this.elementUtil =
                new ElementUtil(driver);

        this.wait =
                new WebDriverWait(
                        driver,
                        Duration.ofSeconds(
                                ConfigReader.timeout()
                        )
                );
    }


    public void openSignInPage() {

        logger.info("Opening sign-in page");


        if (!elementUtil.exists(usernameInput)
                && elementUtil.exists(signInLink)) {

            elementUtil.click(signInLink);
        }


        wait.until(driver ->

                elementUtil.exists(usernameInput)

                        ||

                        elementUtil.exists(loginButton)
        );
    }


    public boolean isLoginFormDisplayed() {

        return elementUtil.exists(usernameInput)

                &&

                elementUtil.exists(passwordInput)

                &&

                elementUtil.exists(loginButton);
    }


    public void login(
            String username,
            String password) {


        logger.info(
                "Attempting login for username: {}",
                username
        );


        openSignInPage();


        selectReactDropdown(
                usernameInput,
                username
        );


        selectReactDropdown(
                passwordInput,
                password
        );


        WebElement button =
                elementUtil.visible(loginButton);


        clickWithJsFallback(button);


        waitForLoginProcessing();
    }


    private void selectReactDropdown(
            By inputLocator,
            String value) {


        String optionValue =
                value == null
                        ? ""
                        : value.trim();


        WebElement input =
                elementUtil.visible(
                        inputLocator
                );


        // Click the complete React Select control,
        // not the tiny inner input.
        WebElement control =
                getReactSelectControl(input);


        clickWithJsFallback(control);


        pause(300);


        // Find input again after opening dropdown.
        input =
                elementUtil.visible(
                        inputLocator
                );


        // Focus input directly.
        ((JavascriptExecutor) driver)
                .executeScript(
                        "arguments[0].focus();",
                        input
                );


        input.sendKeys(
                Keys.chord(
                        Keys.CONTROL,
                        "a"
                )
        );


        input.sendKeys(
                Keys.BACK_SPACE
        );


        if (!optionValue.isBlank()) {

            input.sendKeys(
                    optionValue
            );
        }


        pause(700);


        List<WebElement> options =
                driver.findElements(
                        dropdownOptions
                );


        for (WebElement option : options) {

            try {

                String optionText =
                        option.getText().trim();


                if (option.isDisplayed()

                        &&

                        optionText.equalsIgnoreCase(
                                optionValue
                        )) {


                    clickWithJsFallback(
                            option
                    );


                    pause(400);

                    return;
                }

            } catch (WebDriverException ignored) {

                // Continue checking available options.
            }
        }


        /*
         * For negative test data such as:
         * invalid_user
         * wrong_password
         *
         * There may be no matching dropdown option.
         */
        input =
                elementUtil.visible(
                        inputLocator
                );


        input.sendKeys(
                Keys.ENTER
        );


        pause(400);
    }


    private WebElement getReactSelectControl(
            WebElement input) {


        try {

            return input.findElement(

                    By.xpath(
                            "./ancestor::div"
                                    + "[contains(@class,'control')]"
                                    + "[1]"
                    )
            );

        } catch (NoSuchElementException e) {

            return input;
        }
    }


    private void clickWithJsFallback(
            WebElement element) {


        try {

            ((JavascriptExecutor) driver)
                    .executeScript(

                            "arguments[0].scrollIntoView("
                                    + "{block:'center'}"
                                    + ");",

                            element
                    );


            element.click();


        } catch (WebDriverException e) {


            ((JavascriptExecutor) driver)
                    .executeScript(

                            "arguments[0].click();",

                            element
                    );
        }
    }


    private void waitForLoginProcessing() {


        try {

            wait.until(driver -> {

                String source =
                        driver.getPageSource()
                                .toLowerCase(
                                        Locale.ROOT
                                );


                return elementUtil.exists(logoutLink)

                        ||

                        !elementUtil.exists(loginButton)

                        ||

                        source.contains("invalid")

                        ||

                        source.contains("locked")

                        ||

                        source.contains("error");
            });


        } catch (TimeoutException ignored) {

            // Test assertion decides final pass/fail.
        }
    }


    public boolean isUserLoggedIn() {


        try {

            return wait.until(driver ->

                    elementUtil.exists(logoutLink)

                            ||

                            driver.getPageSource()
                                    .toLowerCase(
                                            Locale.ROOT
                                    )
                                    .contains("logout")
            );


        } catch (TimeoutException e) {

            return false;
        }
    }


    public boolean isLoginErrorDisplayed() {


        String source =
                driver.getPageSource()
                        .toLowerCase(
                                Locale.ROOT
                        );


        boolean loginStillDisplayed =

                elementUtil.exists(loginButton)

                        &&

                        !elementUtil.exists(
                                logoutLink
                        );


        return loginStillDisplayed

                ||

                source.contains("invalid")

                ||

                source.contains("locked")

                ||

                source.contains("error");
    }


    public void logout() {


        if (elementUtil.exists(
                logoutLink
        )) {


            logger.info("Logging out user");


            elementUtil.click(
                    logoutLink
            );


            pause(700);
        }
    }


    public boolean isUserLoggedOut() {


        return elementUtil.exists(
                signInLink
        )

                ||

                !elementUtil.exists(
                        logoutLink
                );
    }


    private void pause(
            long milliseconds) {


        try {

            Thread.sleep(
                    milliseconds
            );

        } catch (
                InterruptedException e) {


            Thread.currentThread()
                    .interrupt();
        }
    }
}