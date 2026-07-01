package com.bstackdemo.listeners;

import com.bstackdemo.utils.ScreenshotUtil;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        String path = ScreenshotUtil.capture(result.getName());
        System.out.println("Screenshot saved at: " + path);
    }
}
