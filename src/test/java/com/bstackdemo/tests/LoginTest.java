package com.bstackdemo.tests;

import com.bstackdemo.base.BaseTest;

import com.bstackdemo.dataproviders.TestDataProvider;

import com.bstackdemo.utils.ConfigReader;
import com.bstackdemo.utils.ValidationUtil;

import org.testng.Assert;
import org.testng.annotations.Test;


public class LoginTest
        extends BaseTest {


    @Test(
            priority = 1,
            description =
                    "Registration availability and email validation"
    )
    public void registrationAndEmailValidationTest() {


        homePage.openHomeClean();


        Assert.assertFalse(

                homePage
                        .isRegistrationAvailable(),

                "Unexpected registration option found"
        );


        Assert.assertTrue(

                ValidationUtil
                        .isEmailValidUsingBrowser(
                                ConfigReader.get(
                                        "validEmail"
                                )
                        )
        );


        Assert.assertFalse(

                ValidationUtil
                        .isEmailValidUsingBrowser(
                                ConfigReader.get(
                                        "invalidEmail"
                                )
                        )
        );


        Assert.assertFalse(

                ValidationUtil
                        .isEmailValidUsingBrowser(
                                ""
                        )
        );


        Assert.assertFalse(

                ValidationUtil
                        .isEmailValidUsingBrowser(
                                "automation.user@gmail"
                        )
        );
    }


    @Test(
            priority = 2,
            dataProvider = "loginData",
            dataProviderClass =
                    TestDataProvider.class
    )
    public void loginDataDrivenTest(

            String username,

            String password,

            String expectedResult) {


        homePage.openHomeClean();


        loginPage.login(
                username,
                password
        );


        if (expectedResult
                .equalsIgnoreCase(
                        "success"
                )) {


            Assert.assertTrue(

                    loginPage
                            .isUserLoggedIn(),

                    "User was not logged in"
            );


        } else {


            Assert.assertTrue(

                    loginPage
                            .isLoginErrorDisplayed(),

                    "Invalid login was not blocked"
            );
        }
    }


    @Test(
            priority = 3,
            description =
                    "Verify successful logout"
    )
    public void logoutTest() {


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
                        .isUserLoggedIn()
        );


        loginPage.logout();


        Assert.assertTrue(

                loginPage
                        .isUserLoggedOut()
        );
    }
}