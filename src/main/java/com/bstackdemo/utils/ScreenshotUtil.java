package com.bstackdemo.utils;

import com.bstackdemo.driver.DriverFactory;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public final class ScreenshotUtil {

    private static final Logger logger =
            LogManager.getLogger(
                    ScreenshotUtil.class
            );


    private ScreenshotUtil() {

    }


    public static String capture(
            String testName) {

        WebDriver driver =
                DriverFactory.getDriver();


        if (driver == null) {

            return "Driver is not available";
        }


        try {

            String safeName =
                    testName.replaceAll(
                            "[^a-zA-Z0-9-_]",
                            "_"
                    );


            String timestamp =
                    LocalDateTime.now()
                            .format(
                                    DateTimeFormatter
                                            .ofPattern(
                                                    "yyyyMMdd_HHmmss_SSS"
                                            )
                            );


            Path screenshotDirectory =
                    Path.of("screenshots");


            Files.createDirectories(
                    screenshotDirectory
            );


            Path destination =
                    screenshotDirectory.resolve(
                            safeName
                                    + "_"
                                    + timestamp
                                    + ".png"
                    );


            File source =
                    ((TakesScreenshot) driver)
                            .getScreenshotAs(
                                    OutputType.FILE
                            );


            Files.copy(
                    source.toPath(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );


            logger.info(
                    "Screenshot saved: {}",
                    destination
            );


            return destination
                    .toAbsolutePath()
                    .toString();


        } catch (Exception e) {

            logger.error(
                    "Screenshot capture failed",
                    e
            );

            return "Screenshot capture failed";
        }
    }
}