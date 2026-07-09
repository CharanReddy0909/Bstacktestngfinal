package com.bstackdemo.pages;

import com.bstackdemo.utils.ConfigReader;
import com.bstackdemo.utils.ElementUtil;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Locale;


public class CheckoutPage {

    private static final Logger logger =
            LogManager.getLogger(
                    CheckoutPage.class
            );


    private final WebDriver driver;

    private final ElementUtil elementUtil;

    private final WebDriverWait wait;


    private final By firstName =
            By.id(
                    "firstNameInput"
            );


    private final By lastName =
            By.id(
                    "lastNameInput"
            );


    private final By address =
            By.id(
                    "addressLine1Input"
            );


    private final By state =
            By.id(
                    "provinceInput"
            );


    private final By pincode =
            By.id(
                    "postCodeInput"
            );


    private final By continueButton =
            By.id(
                    "checkout-shipping-continue"
            );


    public CheckoutPage(
            WebDriver driver) {


        this.driver = driver;


        this.elementUtil =
                new ElementUtil(
                        driver
                );


        this.wait =
                new WebDriverWait(

                        driver,

                        Duration.ofSeconds(
                                ConfigReader.timeout()
                        )
                );
    }


    public boolean isCheckoutDisplayed() {


        return driver
                .getCurrentUrl()
                .toLowerCase(
                        Locale.ROOT
                )
                .contains(
                        "checkout"
                )

                &&

                elementUtil.exists(
                        firstName
                );
    }


    public void enterShippingDetails(
            String first,
            String last,
            String addressValue,
            String stateValue,
            String pincodeValue) {


        logger.info(
                "Entering shipping details"
        );


        elementUtil.type(
                firstName,
                first
        );


        elementUtil.type(
                lastName,
                last
        );


        elementUtil.type(
                address,
                addressValue
        );


        elementUtil.type(
                state,
                stateValue
        );


        elementUtil.type(
                pincode,
                pincodeValue
        );
    }


    public void clearFirstName() {

        elementUtil.clear(
                firstName
        );
    }


    public void clearLastName() {

        elementUtil.clear(
                lastName
        );
    }


    public void clearAddress() {

        elementUtil.clear(
                address
        );
    }


    public void clearState() {

        elementUtil.clear(
                state
        );
    }


    public void clearPincode() {

        elementUtil.clear(
                pincode
        );
    }


    public void submitCheckout() {


        logger.info(
                "Submitting shipping details"
        );


        elementUtil.click(
                continueButton
        );


        try {


            new WebDriverWait(
                    driver,
                    Duration.ofSeconds(5)
            ).until(
                    driver ->

                            isOrderConfirmationDisplayedNow()

                                    ||

                                    hasInvalidFields()
            );


        } catch (
                TimeoutException ignored) {


            // Test assertion will determine result.
        }
    }


    public boolean isValidationVisible() {

        return hasInvalidFields();
    }


    private boolean hasInvalidFields() {


        try {


            Object result =
                    ((JavascriptExecutor) driver)
                            .executeScript(

                                    "return document.querySelectorAll("
                                            + "'input:invalid, "
                                            + "textarea:invalid, "
                                            + "select:invalid'"
                                            + ").length > 0;"
                            );


            return Boolean.TRUE.equals(
                    result
            );


        } catch (
                RuntimeException e) {


            return false;
        }
    }


    public boolean isOrderConfirmationDisplayed() {


        try {


            return wait.until(
                    driver ->
                            isOrderConfirmationDisplayedNow()
            );


        } catch (
                TimeoutException e) {


            return false;
        }
    }


    private boolean
    isOrderConfirmationDisplayedNow() {


        return driver
                .getCurrentUrl()
                .toLowerCase(
                        Locale.ROOT
                )
                .contains(
                        "confirmation"
                );
    }
}