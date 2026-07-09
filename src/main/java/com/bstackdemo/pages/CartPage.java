package com.bstackdemo.pages;

import com.bstackdemo.utils.ConfigReader;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class CartPage {

    private static final Logger logger =
            LogManager.getLogger(CartPage.class);


    private final WebDriver driver;

    private final WebDriverWait wait;


    private final By openCartPanel =
            By.cssSelector(
                    ".float-cart.float-cart--open"
            );


    private final By closedCartIcon =
            By.cssSelector(
                    ".bag--float-cart-closed"
            );


    private final By cartQuantity =
            By.cssSelector(
                    ".float-cart__header .bag__quantity, "
                            + ".bag--float-cart-closed .bag__quantity"
            );


    private final By cartItems =
            By.cssSelector(
                    ".float-cart__shelf-container .shelf-item"
            );


    private final By cartProductTitles =
            By.cssSelector(
                    ".float-cart__shelf-container "
                            + ".shelf-item .title"
            );


    private final By cartTotal =
            By.cssSelector(
                    ".sub-price__val"
            );


    private final By closeCartButton =
            By.cssSelector(
                    ".float-cart__close-btn"
            );


    private final By increaseButton =
            By.xpath(
                    "//div[contains(@class,'float-cart--open')]"
                            + "//button["
                            + "contains(@class,'change-product-button') "
                            + "and normalize-space()='+']"
            );


    private final By decreaseButton =
            By.xpath(
                    "//div[contains(@class,'float-cart--open')]"
                            + "//button["
                            + "contains(@class,'change-product-button') "
                            + "and normalize-space()='-']"
            );


    private final By removeButton =
            By.cssSelector(
                    ".float-cart--open .shelf-item__del"
            );


    private final By checkoutButton =
            By.cssSelector(
                    ".float-cart--open .buy-btn"
            );


    public CartPage(WebDriver driver) {

        this.driver = driver;

        this.wait =
                new WebDriverWait(
                        driver,
                        Duration.ofSeconds(
                                ConfigReader.timeout()
                        )
                );
    }


    public void openCart() {

        if (isCartOpen()) {

            return;
        }


        WebElement cart =
                wait.until(
                        ExpectedConditions
                                .elementToBeClickable(
                                        closedCartIcon
                                )
                );


        cart.click();


        wait.until(
                ExpectedConditions
                        .visibilityOfElementLocated(
                                openCartPanel
                        )
        );
    }


    public void closeCart() {

        if (!isCartOpen()) {

            return;
        }


        wait.until(
                ExpectedConditions
                        .elementToBeClickable(
                                closeCartButton
                        )
        ).click();


        wait.until(
                driver ->
                        !isCartOpen()
        );
    }


    public boolean isCartOpen() {

        return !driver
                .findElements(
                        openCartPanel
                )
                .isEmpty();
    }


    public int getCartCount() {

        List<WebElement> quantityElements =
                driver.findElements(
                        cartQuantity
                );


        for (WebElement element :
                quantityElements) {


            try {

                String text =
                        element.getText()
                                .trim();


                if (text.isBlank()) {

                    text =
                            element.getAttribute(
                                    "textContent"
                            );
                }


                String number =
                        text.replaceAll(
                                "[^0-9]",
                                ""
                        );


                if (!number.isBlank()) {

                    return Integer.parseInt(
                            number
                    );
                }


            } catch (
                    WebDriverException ignored) {

            }
        }


        return 0;
    }


    public boolean waitForCartCountGreaterThan(
            int previousCount) {

        try {

            return wait.until(
                    driver ->
                            getCartCount()
                                    > previousCount
            );

        } catch (TimeoutException e) {

            return false;
        }
    }


    public boolean waitForCartCountLessThan(
            int previousCount) {

        try {

            return wait.until(
                    driver ->
                            getCartCount()
                                    < previousCount
            );

        } catch (TimeoutException e) {

            return false;
        }
    }


    public int getCartItemCount() {

        openCart();


        return driver
                .findElements(
                        cartItems
                )
                .size();
    }


    public boolean containsProduct(
            String productName) {


        openCart();


        List<WebElement> productNames =
                driver.findElements(
                        cartProductTitles
                );


        for (WebElement product :
                productNames) {


            if (product.getText()
                    .trim()
                    .toLowerCase(
                            Locale.ROOT
                    )
                    .equals(

                            productName
                                    .trim()
                                    .toLowerCase(
                                            Locale.ROOT
                                    )
                    )) {


                return true;
            }
        }


        return false;
    }


    public double getCartTotal() {

        openCart();


        WebElement totalElement =
                wait.until(
                        ExpectedConditions
                                .visibilityOfElementLocated(
                                        cartTotal
                                )
                );


        return parseAmount(
                totalElement.getText()
        );
    }


    public boolean increaseQuantity() {

        openCart();


        int previousCount =
                getCartCount();


        double previousTotal =
                getCartTotal();


        wait.until(
                ExpectedConditions
                        .elementToBeClickable(
                                increaseButton
                        )
        ).click();


        try {

            return wait.until(
                    driver ->

                            getCartCount()
                                    > previousCount

                                    ||

                                    getCartTotal()
                                            > previousTotal
            );

        } catch (TimeoutException e) {

            return false;
        }
    }


    public boolean decreaseQuantity() {

        openCart();


        int previousCount =
                getCartCount();


        double previousTotal =
                getCartTotal();


        wait.until(
                ExpectedConditions
                        .elementToBeClickable(
                                decreaseButton
                        )
        ).click();


        try {

            return wait.until(
                    driver ->

                            getCartCount()
                                    < previousCount

                                    ||

                                    getCartTotal()
                                            < previousTotal
            );

        } catch (TimeoutException e) {

            return false;
        }
    }


    public boolean removeProduct() {

        openCart();


        int beforeRemove =
                getCartCount();


        wait.until(
                ExpectedConditions
                        .elementToBeClickable(
                                removeButton
                        )
        ).click();


        return waitForCartCountLessThan(
                beforeRemove
        );
    }


    public void proceedToCheckout() {

        logger.info(
                "Proceeding to checkout"
        );


        openCart();


        wait.until(
                ExpectedConditions
                        .elementToBeClickable(
                                checkoutButton
                        )
        ).click();


        wait.until(
                driver ->
                        driver
                                .getCurrentUrl()
                                .toLowerCase(
                                        Locale.ROOT
                                )
                                .contains(
                                        "checkout"
                                )
        );
    }


    private double parseAmount(
            String text) {


        if (text == null

                ||

                text.isBlank()) {


            return 0.0;
        }


        Matcher matcher =
                Pattern
                        .compile(
                                "\\d+(?:\\.\\d+)?"
                        )
                        .matcher(

                                text.replace(
                                        ",",
                                        ""
                                )
                        );


        if (matcher.find()) {

            return Double.parseDouble(
                    matcher.group()
            );
        }


        return 0.0;
    }
}