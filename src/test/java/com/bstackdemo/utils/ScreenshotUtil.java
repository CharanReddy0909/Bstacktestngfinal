package com.bstackdemo.utils;

import com.bstackdemo.base.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {

    private ScreenshotUtil() {
    }

    public static String capture(String testName) {
        WebDriver driver = DriverFactory.getDriver();

        if (driver == null) {
            return "Driver is null. Screenshot not captured.";
        }

        String safeName = testName == null ? "screenshot" : testName.replaceAll("[^A-Za-z0-9_-]", "_");
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path screenshotDir = Path.of("screenshots");
        Path target = screenshotDir.resolve(safeName + "_" + timestamp + ".png");

        try {
            Files.createDirectories(screenshotDir);
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
            return target.toAbsolutePath().toString();
        } catch (IOException | RuntimeException e) {
            return "Screenshot failed: " + e.getMessage();
        }
    }
}
