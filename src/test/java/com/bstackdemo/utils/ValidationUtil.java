package com.bstackdemo.utils;

import com.bstackdemo.base.DriverFactory;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;
import java.util.Set;

public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        return email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isEmailValidUsingBrowser(String email) {
        WebDriver driver = DriverFactory.getDriver();

        Object result = ((JavascriptExecutor) driver).executeScript(
                "var input = document.createElement('input');" +
                        "input.type = 'email';" +
                        "input.required = true;" +
                        "input.value = arguments[0];" +
                        "return input.checkValidity();",
                email == null ? "" : email
        );

        return Boolean.TRUE.equals(result) && isValidEmail(email);
    }

    public static String lookupPincodeUsingBrowser(String pincode) {
        WebDriver driver = DriverFactory.getDriver();
        String originalWindow = driver.getWindowHandle();
        Set<String> existingWindows = driver.getWindowHandles();
        String encodedPincode = URLEncoder.encode(pincode == null ? "" : pincode, StandardCharsets.UTF_8);
        String apiUrl = "https://api.postalpincode.in/pincode/" + encodedPincode;

        try {
            ((JavascriptExecutor) driver).executeScript("window.open('about:blank','_blank');");

            String apiWindow = driver.getWindowHandles()
                    .stream()
                    .filter(handle -> !existingWindows.contains(handle))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Unable to open API lookup tab."));

            driver.switchTo().window(apiWindow);
            driver.get(apiUrl);

            new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.timeout()))
                    .until(d -> d.findElement(By.tagName("body")).getText().length() > 0);

            return driver.findElement(By.tagName("body")).getText();
        } catch (RuntimeException e) {
            return "LOOKUP_FAILED: " + e.getMessage();
        } finally {
            try {
                if (driver.getWindowHandles().size() > 1) {
                    driver.close();
                }
            } catch (RuntimeException ignored) {
                // Ignore close failure.
            }

            try {
                driver.switchTo().window(originalWindow);
            } catch (RuntimeException ignored) {
                // Ignore switch failure.
            }
        }
    }

    public static boolean isPincodeValid(String response) {
        if (response == null || response.isBlank()) {
            return false;
        }

        String data = response.toLowerCase(Locale.ROOT);

        return data.contains("success")
                && data.contains("postoffice")
                && !data.contains("no records")
                && !data.contains("lookup_failed");
    }

    public static boolean isAddressMatchingPincode(String address, String state, String lookupResponse) {
        if (!isPincodeValid(lookupResponse)) {
            return false;
        }

        String addressText = address == null ? "" : address.toLowerCase(Locale.ROOT);
        String stateText = state == null ? "" : state.toLowerCase(Locale.ROOT);
        String responseText = lookupResponse.toLowerCase(Locale.ROOT);

        return !stateText.isBlank()
                && addressText.contains(stateText)
                && responseText.contains(stateText);
    }
}
