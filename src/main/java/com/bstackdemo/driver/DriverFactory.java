package com.bstackdemo.driver;

import com.bstackdemo.utils.ConfigReader;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.WebDriver;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.Locale;


public final class DriverFactory {

    private static final Logger logger =
            LogManager.getLogger(DriverFactory.class);


    private static final ThreadLocal<WebDriver> DRIVER =
            new ThreadLocal<>();


    private static final ThreadLocal<String> BROWSER =
            new ThreadLocal<>();


    private DriverFactory() {

    }


    public static WebDriver initDriver(
            String browserName) {

        String browser;

        if (browserName == null ||
                browserName.isBlank()) {

            browser = ConfigReader.get(
                    "defaultBrowser",
                    "chrome"
            );

        } else {

            browser = browserName
                    .trim()
                    .toLowerCase(Locale.ROOT);
        }


        boolean headless =
                ConfigReader.headless();


        logger.info(
                "Starting browser: {} on thread: {}",
                browser,
                Thread.currentThread().getId()
        );


        WebDriver driver;


        switch (browser) {


            case "edge":

                EdgeOptions edgeOptions =
                        new EdgeOptions();

                edgeOptions.addArguments(
                        "--start-maximized",
                        "--disable-notifications"
                );

                if (headless) {

                    edgeOptions.addArguments(
                            "--headless=new",
                            "--window-size=1920,1080"
                    );
                }

                driver =
                        new EdgeDriver(edgeOptions);

                break;


            case "firefox":

                FirefoxOptions firefoxOptions =
                        new FirefoxOptions();

                if (headless) {

                    firefoxOptions.addArguments(
                            "-headless"
                    );
                }

                driver =
                        new FirefoxDriver(
                                firefoxOptions
                        );

                break;


            case "chrome":

            default:

                ChromeOptions chromeOptions =
                        new ChromeOptions();

                chromeOptions.addArguments(
                        "--start-maximized",
                        "--disable-notifications"
                );

                if (headless) {

                    chromeOptions.addArguments(
                            "--headless=new",
                            "--window-size=1920,1080"
                    );
                }

                driver =
                        new ChromeDriver(
                                chromeOptions
                        );

                browser = "chrome";

                break;
        }


        DRIVER.set(driver);
        BROWSER.set(browser);


        driver.manage()
                .timeouts()
                .implicitlyWait(
                        Duration.ofSeconds(0)
                );


        driver.manage()
                .timeouts()
                .pageLoadTimeout(
                        Duration.ofSeconds(
                                ConfigReader.timeout() + 30L
                        )
                );


        driver.manage()
                .timeouts()
                .scriptTimeout(
                        Duration.ofSeconds(30)
                );


        if (!headless) {

            driver.manage()
                    .window()
                    .maximize();
        }


        logger.info(
                "{} browser started successfully",
                browser
        );


        return driver;
    }


    public static WebDriver getDriver() {

        return DRIVER.get();
    }


    public static String getBrowser() {

        return BROWSER.get();
    }


    public static void quitDriver() {

        WebDriver driver =
                DRIVER.get();


        try {

            if (driver != null) {

                logger.info(
                        "Closing {} browser",
                        BROWSER.get()
                );

                driver.quit();
            }

        } finally {

            DRIVER.remove();
            BROWSER.remove();
        }
    }
}