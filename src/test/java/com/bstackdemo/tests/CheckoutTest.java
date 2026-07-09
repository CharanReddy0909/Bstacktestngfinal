package com.bstackdemo.tests;

import com.bstackdemo.base.BaseTest;

import com.bstackdemo.dataproviders.TestDataProvider;

import com.bstackdemo.utils.ConfigReader;

import org.testng.Assert;
import org.testng.annotations.Test;


public class CheckoutTest
        extends BaseTest {


    private void prepareCheckout() {


        homePage.openHomeClean();


        loginPage.login(

                ConfigReader.get(
                        "validUsername"
                ),

                ConfigReader.get(
                        "validPassword"
                )
        );


        Assert.assertTrue(

                loginPage
                        .isUserLoggedIn(),

                "Login failed before checkout"
        );


        productPage
                .addFirstProductToCart();


        cartPage
                .proceedToCheckout();


        Assert.assertTrue(

                checkoutPage
                        .isCheckoutDisplayed(),

                "Checkout page is not displayed"
        );
    }


    @Test(
            priority = 1,
            description =
                    "Verify checkout page opens"
    )
    public void checkoutPageTest() {


        prepareCheckout();
    }


    @Test(
            priority = 2,
            description =
                    "Verify valid shipping details"
    )
    public void validShippingDetailsTest() {


        prepareCheckout();


        checkoutPage.enterShippingDetails(

                ConfigReader.get(
                        "validFirstName"
                ),

                ConfigReader.get(
                        "validLastName"
                ),

                ConfigReader.get(
                        "validAddress"
                ),

                ConfigReader.get(
                        "validState"
                ),

                ConfigReader.get(
                        "validPincode"
                )
        );


        checkoutPage.submitCheckout();


        Assert.assertTrue(

                checkoutPage
                        .isOrderConfirmationDisplayed(),

                "Order confirmation page was not displayed"
        );
    }


    @Test(
            priority = 3,
            dataProvider =
                    "missingCheckoutFields",
            dataProviderClass =
                    TestDataProvider.class
    )
    public void missingCheckoutFieldTest(
            String fieldName) {


        prepareCheckout();


        checkoutPage.enterShippingDetails(

                ConfigReader.get(
                        "validFirstName"
                ),

                ConfigReader.get(
                        "validLastName"
                ),

                ConfigReader.get(
                        "validAddress"
                ),

                ConfigReader.get(
                        "validState"
                ),

                ConfigReader.get(
                        "validPincode"
                )
        );


        switch (fieldName) {


            case "firstName":

                checkoutPage
                        .clearFirstName();

                break;


            case "lastName":

                checkoutPage
                        .clearLastName();

                break;


            case "address":

                checkoutPage
                        .clearAddress();

                break;


            case "state":

                checkoutPage
                        .clearState();

                break;


            case "pincode":

                checkoutPage
                        .clearPincode();

                break;


            default:

                throw new IllegalArgumentException(
                        "Unknown field: "
                                + fieldName
                );
        }


        checkoutPage.submitCheckout();


        Assert.assertTrue(

                checkoutPage
                        .isValidationVisible(),

                "Validation not displayed for missing "
                        + fieldName
        );
    }
}