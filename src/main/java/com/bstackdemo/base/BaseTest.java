package com.bstackdemo.base;

import com.bstackdemo.driver.DriverFactory;

import com.bstackdemo.pages.CartPage;
import com.bstackdemo.pages.CheckoutPage;
import com.bstackdemo.pages.HomePage;
import com.bstackdemo.pages.LoginPage;
import com.bstackdemo.pages.ProductPage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.WebDriver;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;


public class BaseTest {

    protected static final Logger logger =
            LogManager.getLogger(BaseTest.class);


    protected WebDriver driver;

    protected HomePage homePage;

    protected LoginPage loginPage;

    protected ProductPage productPage;

    protected CartPage cartPage;

    protected CheckoutPage checkoutPage;


    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(
            @Optional("chrome") String browser) {


        logger.info(
                "Test setup started for browser: {}",
                browser
        );


        // Clean any old driver left on this thread.
        DriverFactory.quitDriver();


        driver =
                DriverFactory.initDriver(
                        browser
                );


        homePage =
                new HomePage(driver);


        loginPage =
                new LoginPage(driver);


        productPage =
                new ProductPage(driver);


        cartPage =
                new CartPage(driver);


        checkoutPage =
                new CheckoutPage(driver);
    }


    @AfterMethod(alwaysRun = true)
    public void tearDown() {


        logger.info(
                "Test execution completed"
        );


        DriverFactory.quitDriver();


        driver = null;

        homePage = null;

        loginPage = null;

        productPage = null;

        cartPage = null;

        checkoutPage = null;
    }
}