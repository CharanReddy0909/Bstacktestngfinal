package com.bstackdemo.pages;

import com.bstackdemo.utils.ConfigReader;
import com.bstackdemo.utils.ElementUtil;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


public class ProductPage {

    private static final Logger logger =
            LogManager.getLogger(ProductPage.class);


    private final WebDriver driver;

    private final ElementUtil elementUtil;

    private final WebDriverWait wait;


    // =====================================================
    // LOCATORS
    // =====================================================

    private final By productCards =
            By.cssSelector(
                    ".shelf-item"
            );


    private final By productTitle =
            By.cssSelector(
                    ".shelf-item__title"
            );


    private final By productPrice =
            By.cssSelector(
                    ".shelf-item__price .val"
            );


    private final By addToCartButton =
            By.cssSelector(
                    ".shelf-item__buy-btn"
            );


    private final By sortingDropdown =
            By.cssSelector(
                    "select"
            );


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public ProductPage(WebDriver driver) {

        this.driver = driver;

        this.elementUtil =
                new ElementUtil(driver);

        this.wait =
                new WebDriverWait(
                        driver,
                        Duration.ofSeconds(
                                ConfigReader.timeout()
                        )
                );
    }


    // =====================================================
    // GET VISIBLE PRODUCTS
    // =====================================================

    public List<WebElement> getVisibleProducts() {

        for (int attempt = 1;
             attempt <= 3;
             attempt++) {


            try {

                List<WebElement> products =
                        driver.findElements(
                                productCards
                        );


                List<WebElement> visibleProducts =
                        products.stream()

                                .filter(product -> {

                                    try {

                                        return product
                                                .isDisplayed();

                                    } catch (
                                            StaleElementReferenceException e) {

                                        return false;
                                    }
                                })


                                /*
                                 * Sort according to the position
                                 * displayed on the screen.
                                 *
                                 * First Y position,
                                 * then X position.
                                 */
                                .sorted(

                                        Comparator

                                                .comparingInt(
                                                        (WebElement product) ->
                                                                product
                                                                        .getLocation()
                                                                        .getY()
                                                )

                                                .thenComparingInt(
                                                        product ->
                                                                product
                                                                        .getLocation()
                                                                        .getX()
                                                )
                                )


                                .collect(
                                        Collectors.toList()
                                );


                if (!visibleProducts.isEmpty()) {

                    return visibleProducts;
                }


            } catch (
                    StaleElementReferenceException e) {


                logger.debug(
                        "Product list became stale. Retrying attempt {}",
                        attempt
                );


                pause(400);
            }
        }


        return new ArrayList<>();
    }


    // =====================================================
    // GET PRODUCT NAMES
    // =====================================================

    public List<String> getProductNames() {

        for (int attempt = 1;
             attempt <= 3;
             attempt++) {


            try {

                List<String> names =
                        new ArrayList<>();


                List<WebElement> products =
                        getVisibleProducts();


                for (WebElement product :
                        products) {


                    String name =
                            product.findElement(
                                            productTitle
                                    )
                                    .getText()
                                    .trim();


                    if (!name.isBlank()) {

                        names.add(
                                name
                        );
                    }
                }


                return names;


            } catch (
                    StaleElementReferenceException e) {


                logger.debug(
                        "Product names became stale. Retrying attempt {}",
                        attempt
                );


                pause(400);
            }
        }


        throw new RuntimeException(
                "Unable to read product names after 3 attempts"
        );
    }


    // =====================================================
    // GET PRODUCT PRICES
    // =====================================================

    public List<Double> getProductPrices() {

        for (int attempt = 1;
             attempt <= 3;
             attempt++) {


            try {

                List<Double> prices =
                        new ArrayList<>();


                List<WebElement> products =
                        getVisibleProducts();


                for (WebElement product :
                        products) {


                    WebElement priceElement =
                            product.findElement(
                                    productPrice
                            );


                    String priceText =
                            priceElement
                                    .getText()
                                    .trim();


                    if (priceText.isBlank()) {

                        priceText =
                                priceElement.getAttribute(
                                        "textContent"
                                );
                    }


                    double price =
                            parseAmount(
                                    priceText
                            );


                    if (price > 0) {

                        prices.add(
                                price
                        );
                    }
                }


                return prices;


            } catch (
                    StaleElementReferenceException e) {


                logger.debug(
                        "Product prices became stale. Retrying attempt {}",
                        attempt
                );


                pause(400);
            }
        }


        throw new RuntimeException(
                "Unable to read product prices after 3 attempts"
        );
    }


    // =====================================================
    // ADD FIRST PRODUCT TO CART
    // =====================================================

    public String addFirstProductToCart() {

        for (int attempt = 1;
             attempt <= 3;
             attempt++) {


            try {

                List<WebElement> products =
                        getVisibleProducts();


                if (products.isEmpty()) {

                    throw new RuntimeException(
                            "No products available"
                    );
                }


                WebElement product =
                        products.get(0);


                String selectedProductName =
                        product.findElement(
                                        productTitle
                                )
                                .getText()
                                .trim();


                logger.info(
                        "Adding product to cart: {}",
                        selectedProductName
                );


                WebElement addButton =
                        product.findElement(
                                addToCartButton
                        );


                elementUtil.click(
                        addButton
                );


                return selectedProductName;


            } catch (
                    StaleElementReferenceException e) {


                logger.debug(
                        "Product became stale while adding to cart. Retrying attempt {}",
                        attempt
                );


                pause(400);
            }
        }


        throw new RuntimeException(
                "Unable to add first product to cart"
        );
    }


    // =====================================================
    // ADD PRODUCT BY INDEX
    // =====================================================

    public void addProductByIndex(
            int index) {

        for (int attempt = 1;
             attempt <= 3;
             attempt++) {


            try {

                List<WebElement> products =
                        getVisibleProducts();


                if (index < 0 ||
                        index >= products.size()) {


                    throw new IllegalArgumentException(
                            "Invalid product index: "
                                    + index
                    );
                }


                WebElement selectedProduct =
                        products.get(index);


                String productName =
                        selectedProduct
                                .findElement(
                                        productTitle
                                )
                                .getText()
                                .trim();


                logger.info(
                        "Adding product by index {}: {}",
                        index,
                        productName
                );


                WebElement addButton =
                        selectedProduct
                                .findElement(
                                        addToCartButton
                                );


                elementUtil.click(
                        addButton
                );


                return;


            } catch (
                    StaleElementReferenceException e) {


                logger.debug(
                        "Product became stale while adding by index. Retrying attempt {}",
                        attempt
                );


                pause(400);
            }
        }


        throw new RuntimeException(
                "Unable to add product at index: "
                        + index
        );
    }


    // =====================================================
    // SORT PRODUCTS BY PRICE
    // =====================================================

    public boolean sortByPrice(
            boolean ascending) {


        String sortValue =
                ascending
                        ? "lowestprice"
                        : "highestprice";


        String sortLabel =
                ascending
                        ? "Lowest to highest"
                        : "Highest to lowest";


        try {


            WebElement dropdown =
                    wait.until(

                            ExpectedConditions
                                    .elementToBeClickable(
                                            sortingDropdown
                                    )
                    );


            logger.info(
                    "Sorting products using option: {}",
                    sortLabel
            );


            Select select =
                    new Select(
                            dropdown
                    );


            select.selectByValue(
                    sortValue
            );


            waitForSorting(
                    ascending
            );


            return true;


        } catch (RuntimeException e) {


            logger.error(
                    "Unable to select sort option: {}",
                    sortLabel,
                    e
            );


            return false;
        }
    }


    // =====================================================
    // RETRY SORT
    // =====================================================

    private boolean retrySort(
            boolean ascending) {


        pause(500);


        List<WebElement> selectElements =
                driver.findElements(
                        sortingDropdown
                );


        if (selectElements.isEmpty()) {

            return false;
        }


        for (WebElement element :
                selectElements) {


            try {

                if (!element.isDisplayed()) {

                    continue;
                }


                Select select =
                        new Select(
                                element
                        );


                for (WebElement option :
                        select.getOptions()) {


                    String text =
                            option.getText()
                                    .toLowerCase(
                                            Locale.ROOT
                                    );


                    boolean match =

                            ascending

                                    ? text.contains("low")

                                    : text.contains("high");


                    if (match) {


                        select.selectByVisibleText(
                                option.getText()
                        );


                        waitForSorting(
                                ascending
                        );


                        return true;
                    }
                }


            } catch (
                    WebDriverException ignored) {

            }
        }


        return false;
    }


    // =====================================================
    // WAIT UNTIL SORTING IS COMPLETE
    // =====================================================

    private void waitForSorting(
            boolean ascending) {


        try {

            wait.until(
                    driver ->
                            arePricesSorted(
                                    ascending
                            )
            );


        } catch (
                TimeoutException e) {


            logger.warn(
                    "Sorting did not reach expected order within timeout"
            );
        }
    }


    // =====================================================
    // VERIFY PRICE SORTING
    // =====================================================

    public boolean arePricesSorted(
            boolean ascending) {


        List<Double> prices =
                getProductPrices();


        if (prices.size() < 2) {

            return false;
        }


        logger.info(
                "Displayed product prices: {}",
                prices
        );


        for (int index = 1;
             index < prices.size();
             index++) {


            double previous =
                    prices.get(
                            index - 1
                    );


            double current =
                    prices.get(
                            index
                    );


            if (ascending

                    &&

                    current < previous) {


                return false;
            }


            if (!ascending

                    &&

                    current > previous) {


                return false;
            }
        }


        return true;
    }


    // =====================================================
    // VERIFY VENDOR FILTER
    // =====================================================

    public boolean allProductsBelongToVendor(
            String vendor) {


        try {

            return wait.until(
                    driver -> {


                        List<String> names =
                                getProductNames();


                        if (names.isEmpty()) {

                            return false;
                        }


                        logger.info(
                                "Products displayed after {} filter: {}",
                                vendor,
                                names
                        );


                        return names.stream()

                                .allMatch(
                                        name ->
                                                belongsToVendor(
                                                        name,
                                                        vendor
                                                )
                                );
                    }
            );


        } catch (
                TimeoutException e) {


            return false;
        }
    }


    // =====================================================
    // PRODUCT/VENDOR MATCHING
    // =====================================================

    private boolean belongsToVendor(
            String product,
            String vendor) {


        String productName =
                normalize(
                        product
                );


        String selectedVendor =
                normalize(
                        vendor
                );


        if ("apple".equals(
                selectedVendor
        )) {


            return productName.contains(
                    "iphone"
            )

                    ||

                    productName.contains(
                            "ipad"
                    )

                    ||

                    productName.contains(
                            "mac"
                    )

                    ||

                    productName.contains(
                            "apple"
                    );
        }


        if ("samsung".equals(
                selectedVendor
        )) {


            return productName.contains(
                    "samsung"
            )

                    ||

                    productName.contains(
                            "galaxy"
                    );
        }


        if ("google".equals(
                selectedVendor
        )) {


            return productName.contains(
                    "google"
            )

                    ||

                    productName.contains(
                            "pixel"
                    )

                    ||

                    productName.contains(
                            "nexus"
                    );
        }


        return productName.contains(
                selectedVendor
        );
    }


    // =====================================================
    // NORMALIZE TEXT
    // =====================================================

    private String normalize(
            String value) {


        return value == null

                ? ""

                : value

                .toLowerCase(
                        Locale.ROOT
                )

                .replaceAll(
                        "[^a-z0-9 ]",
                        ""
                )

                .trim();
    }


    // =====================================================
    // CONVERT PRICE STRING TO DOUBLE
    // =====================================================

    private double parseAmount(
            String text) {


        if (text == null

                ||

                text.isBlank()) {


            return 0.0;
        }


        String cleanedText =
                text
                        .replace(
                                ",",
                                ""
                        )
                        .replaceAll(
                                "\\s+",
                                ""
                        );


        /*
         * Examples:
         *
         * $799.00  -> 799.00
         * $799     -> 799
         * 799.00   -> 799.00
         */
        Matcher matcher =
                Pattern
                        .compile(
                                "(\\d+(?:\\.\\d{1,2})?)"
                        )
                        .matcher(
                                cleanedText
                        );


        if (matcher.find()) {


            return Double.parseDouble(
                    matcher.group(1)
            );
        }


        return 0.0;
    }


    // =====================================================
    // SMALL RETRY PAUSE
    // =====================================================

    private void pause(
            long milliseconds) {


        try {


            Thread.sleep(
                    milliseconds
            );


        } catch (
                InterruptedException e) {


            Thread.currentThread()
                    .interrupt();
        }
    }
}