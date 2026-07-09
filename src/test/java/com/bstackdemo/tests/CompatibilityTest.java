package com.bstackdemo.tests;

import com.bstackdemo.base.BaseTest;

import com.bstackdemo.driver.DriverFactory;

import com.bstackdemo.utils.ScreenshotUtil;

import org.testng.Assert;
import org.testng.annotations.Test;


public class CompatibilityTest
        extends BaseTest {


    @Test(
            priority = 1,
            description =
                    "Verify browser compatibility"
    )
    public void browserCompatibilityTest() {


        homePage.openHomeClean();


        Assert.assertTrue(

                homePage
                        .isHomePageDisplayed(),

                "Application failed on browser: "
                        + DriverFactory.getBrowser()
        );
    }


    @Test(
            priority = 2,
            description =
                    "Verify responsive layout"
    )
    public void responsiveLayoutTest() {


        homePage.openHomeClean();


        homePage.setMobileSize();


        Assert.assertTrue(

                homePage
                        .getProductCount() > 0,

                "Products are unavailable in mobile size"
        );


        homePage.maximizeWindow();
    }


    @Test(
            priority = 3,
            description =
                    "Verify screenshot utility"
    )
    public void screenshotUtilityTest() {


        homePage.openHomeClean();


        String screenshotPath =
                ScreenshotUtil.capture(
                        "screenshot_setup_check"
                );


        Assert.assertTrue(

                screenshotPath
                        .toLowerCase()
                        .contains(
                                "screenshots"
                        )
        );
    }
}