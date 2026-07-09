package com.bstackdemo.pages;

import com.bstackdemo.utils.ConfigReader;
import com.bstackdemo.utils.ElementUtil;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.util.Locale;


public class HomePage {

    private static final Logger logger =
            LogManager.getLogger(HomePage.class);


    private final WebDriver driver;

    private final ElementUtil elementUtil;


    private final By productCards =
            By.cssSelector(".shelf-item");


    public HomePage(WebDriver driver) {

        this.driver = driver;

        this.elementUtil =
                new ElementUtil(driver);
    }


    public void openHomeClean() {

        logger.info(
                "Opening BStackDemo home page"
        );


        driver.manage()
                .deleteAllCookies();


        driver.get(
                ConfigReader.baseUrl()
        );


        elementUtil.waitForPageReady();


        try {

            ((JavascriptExecutor) driver)
                    .executeScript(

                            "window.localStorage.clear();"
                                    + "window.sessionStorage.clear();"
                    );

        } catch (RuntimeException e) {

            logger.debug(
                    "Storage clear skipped"
            );
        }


        driver.navigate()
                .refresh();


        elementUtil.waitForPageReady();

        elementUtil.waitForAtLeastOne(
                productCards
        );
    }


    public boolean isHomePageDisplayed() {

        return driver
                .getCurrentUrl()
                .toLowerCase(Locale.ROOT)
                .contains("bstackdemo")

                &&

                getProductCount() > 0;
    }


    public boolean isRegistrationAvailable() {

        String pageSource =
                driver.getPageSource()
                        .toLowerCase(Locale.ROOT);

        return pageSource.contains("register")
                || pageSource.contains("sign up")
                || pageSource.contains(
                        "create account"
                );
    }


    public int getProductCount() {

        return driver
                .findElements(productCards)
                .size();
    }


    public void applyVendorFilter(
            String vendor) {

        By vendorLocator =
                By.xpath(

                        "//label[contains("
                                + "normalize-space(),'"
                                + vendor
                                + "')]"

                                + "|"

                                + "//span[contains("
                                + "normalize-space(),'"
                                + vendor
                                + "')]"
                );


        logger.info(
                "Applying vendor filter: {}",
                vendor
        );


        elementUtil.click(
                vendorLocator
        );


        elementUtil.waitForAtLeastOne(
                productCards
        );
    }


    public void setMobileSize() {

        driver.manage()
                .window()
                .setSize(
                        new Dimension(
                                390,
                                844
                        )
                );
    }


    public void maximizeWindow() {

        driver.manage()
                .window()
                .maximize();
    }
}