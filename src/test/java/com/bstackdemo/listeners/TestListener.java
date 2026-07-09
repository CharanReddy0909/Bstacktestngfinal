package com.bstackdemo.listeners;

import com.bstackdemo.utils.ScreenshotUtil;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.testng.ITestListener;
import org.testng.ITestResult;


public class TestListener
        implements ITestListener {


    private static final Logger logger =
            LogManager.getLogger(
                    TestListener.class
            );


    @Override
    public void onTestStart(
            ITestResult result) {

        logger.info(
                "STARTED: {}",
                result.getName()
        );
    }


    @Override
    public void onTestSuccess(
            ITestResult result) {

        logger.info(
                "PASSED: {}",
                result.getName()
        );
    }


    @Override
    public void onTestFailure(
            ITestResult result) {

        logger.error(
                "FAILED: {}",
                result.getName()
        );


        if (result.getThrowable()
                != null) {

            logger.error(
                    "Failure reason",
                    result.getThrowable()
            );
        }


        String screenshotPath =
                ScreenshotUtil.capture(
                        result.getName()
                );


        logger.info(
                "Failure screenshot: {}",
                screenshotPath
        );
    }


    @Override
    public void onTestSkipped(
            ITestResult result) {

        logger.warn(
                "SKIPPED: {}",
                result.getName()
        );
    }
}