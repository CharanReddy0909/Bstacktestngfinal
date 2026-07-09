package com.bstackdemo.utils;

import com.bstackdemo.driver.DriverFactory;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

import java.util.regex.Pattern;


public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9._%+-]+"
                            + "@"
                            + "[A-Za-z0-9.-]+"
                            + "\\."
                            + "[A-Za-z]{2,}$"
            );


    private ValidationUtil() {

    }


    public static boolean isEmailValid(
            String email) {

        if (email == null ||
                email.isBlank()) {

            return false;
        }

        return EMAIL_PATTERN
                .matcher(email)
                .matches();
    }


    public static boolean isEmailValidUsingBrowser(
            String email) {

        if (!isEmailValid(email)) {

            return false;
        }


        WebDriver driver =
                DriverFactory.getDriver();


        if (driver == null) {

            return isEmailValid(email);
        }


        Object result =
                ((JavascriptExecutor) driver)
                        .executeScript(

                                "const input = document.createElement('input');"
                                        + "input.type = 'email';"
                                        + "input.required = true;"
                                        + "input.value = arguments[0];"
                                        + "return input.checkValidity();",

                                email
                        );


        return Boolean.TRUE.equals(result);
    }
}