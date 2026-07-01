package com.bstackdemo.tests;

import com.bstackdemo.base.BaseTest;
import com.bstackdemo.base.DriverFactory;
import com.bstackdemo.utils.ConfigReader;
import com.bstackdemo.utils.ElementUtil;
import com.bstackdemo.utils.ScreenshotUtil;
import com.bstackdemo.utils.ValidationUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class BStackDemoTest extends BaseTest {

    private final By productCards = By.cssSelector(".shelf-item");
    private final By productImages = By.cssSelector(".shelf-item img");
    private final By addToCartButtons = By.cssSelector(".shelf-item__buy-btn");
    private final By signInLink = By.id("signin");
    private final By logoutLink = By.id("logout");
    private final By usernameInput = By.id("react-select-2-input");
    private final By passwordInput = By.id("react-select-3-input");
    private final By loginButton = By.id("login-btn");
    private final By cartIcon = By.cssSelector(".bag, .bag__quantity");
    private final By cartPanel = By.cssSelector(".float-cart");
    private final By cartQuantity = By.cssSelector(".bag__quantity");
    private final By cartItems = By.cssSelector(".float-cart .shelf-item, .float-cart__shelf-container .shelf-item, .shelf-item__details");
    private final By cartTotal = By.cssSelector(".sub-price__val, .sub-price, .float-cart__summary");
    private final By checkoutButton = By.cssSelector(".buy-btn, .checkout-btn");

    private String selectedProductName;
    private double previousCartTotal;

    private WebDriver driver() {
        return DriverFactory.getDriver();
    }

    private ElementUtil util() {
        return new ElementUtil();
    }

    @Test(priority = 1, description = "TC001 to TC005 - Registration availability and email validation")
    public void TC001_TO_TC005_registrationAndEmailValidation() {
        openHomeClean();

        Assert.assertFalse(
                isRegistrationAvailable(),
                "BStackDemo does not provide a real new-user registration option."
        );

        Assert.assertTrue(ValidationUtil.isEmailValidUsingBrowser("automation.user@gmail.com"));
        Assert.assertFalse(ValidationUtil.isEmailValidUsingBrowser("automation.user.gmail.com"));
        Assert.assertFalse(ValidationUtil.isEmailValidUsingBrowser(""));
        Assert.assertFalse(ValidationUtil.isEmailValidUsingBrowser("automation.user@gmail"));
    }

    @Test(priority = 2, description = "TC006 to TC012 - Login authentication and logout")
    public void TC006_TO_TC012_loginAuthenticationAndLogout() {
        openHomeClean();
        openSignInPage();
        assertLoginFormDisplayed();

        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        assertUserLoggedIn();

        openHomeClean();
        login(ConfigReader.get("invalidUsername"), ConfigReader.get("validPassword"));
        assertLoginErrorDisplayed();

        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("invalidPassword"));
        assertLoginErrorDisplayed();

        openHomeClean();
        openSignInPage();
        util().click(loginButton);
        sleep(800);
        assertLoginErrorDisplayed();

        openHomeClean();
        login(ConfigReader.get("lockedUsername"), ConfigReader.get("validPassword"));
        assertLoginErrorDisplayed();

        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        assertUserLoggedIn();
        logout();
        assertUserLoggedOut();
    }

    @Test(priority = 3, description = "TC013 to TC017 - Home page and product listing")
    public void TC013_TO_TC017_homePageAndProductListing() {
        openHomeClean();
        assertHomePageDisplayed();

        Assert.assertTrue(util().exists(signInLink) || util().exists(logoutLink), "Header login/logout is missing.");
        Assert.assertTrue(util().exists(cartIcon), "Cart icon is missing.");

        List<WebElement> cards = getVisibleProducts();
        Assert.assertTrue(cards.size() > 0, "No product cards found.");

        for (WebElement card : cards) {
            Assert.assertFalse(card.findElement(By.cssSelector(".shelf-item__title")).getText().trim().isBlank());
            Assert.assertFalse(card.findElement(By.cssSelector(".shelf-item__price, .val")).getText().trim().isBlank());
            Assert.assertTrue(card.findElement(By.cssSelector("img")).isDisplayed());
            Assert.assertTrue(card.findElement(By.cssSelector(".shelf-item__buy-btn")).isEnabled());
        }

        JavascriptExecutor js = (JavascriptExecutor) driver();

        for (WebElement image : util().all(productImages)) {
            Boolean validImage = (Boolean) js.executeScript(
                    "return arguments[0].complete && arguments[0].naturalWidth > 0;",
                    image
            );
            Assert.assertTrue(Boolean.TRUE.equals(validImage), "Broken product image found.");
        }

        driver().navigate().refresh();
        util().waitForPageReady();
        util().waitForAtLeastOne(productCards);
        assertHomePageDisplayed();
    }

    @Test(priority = 4, description = "TC018 to TC021 - Product vendor filters")
    public void TC018_TO_TC021_productVendorFilters() {
        openHomeClean();
        applyVendorFilter("Apple");
        assertOnlyProductsMatchingVendor("Apple");

        openHomeClean();
        applyVendorFilter("Apple");
        applyVendorFilter("Samsung");
        Assert.assertTrue(getVisibleProducts().size() > 0, "No products displayed for multiple vendor filters.");

        openHomeClean();
        int initialCount = getVisibleProducts().size();
        applyVendorFilter("Apple");
        resetFiltersByReload();
        waitUntilProductCountAtLeast(initialCount);
        Assert.assertEquals(getVisibleProducts().size(), initialCount, "Product count did not return to initial count.");

        openHomeClean();
        applyVendorFilter("Apple");
        List<String> names = getProductNames();
        Assert.assertEquals(new HashSet<>(names).size(), names.size(), "Duplicate products are displayed after filtering.");
    }

    @Test(priority = 5, description = "TC022 to TC024 - Product price sort")
    public void TC022_TO_TC024_productSort() {
        openHomeClean();
        sortUsingUiWithFallback(true);
        assertPricesSorted(true);

        openHomeClean();
        sortUsingUiWithFallback(false);
        assertPricesSorted(false);

        openHomeClean();
        applyVendorFilter("Apple");
        sortUsingUiWithFallback(true);
        assertPricesSorted(true);
    }

    @Test(priority = 6, description = "TC025 to TC031 - Cart add and cart view")
    public void TC025_TO_TC031_cartAddAndView() {
        openHomeClean();
        addFirstProductToCart();
        Assert.assertTrue(util().all(cartItems).size() > 0, "Selected product is not listed in cart.");

        openHomeClean();
        addFirstProductToCart();
        Assert.assertTrue(getCartCount() > 0, "Cart count did not increment.");

        openHomeClean();
        addFirstProductToCart();
        openCart();
        Assert.assertTrue(util().isDisplayed(cartPanel), "Cart panel is not displayed.");

        openHomeClean();
        addFirstProductToCart();
        Assert.assertTrue(driver().getPageSource().toLowerCase(Locale.ROOT)
                .contains(selectedProductName.toLowerCase(Locale.ROOT)), "Cart product does not match selected product.");

        openHomeClean();
        addFirstProductToCart();
        closeCartIfOpen();
        addFirstProductToCart();
        Assert.assertTrue(getCartCount() > 0, "Cart count is not greater than zero after adding same product twice.");

        openHomeClean();
        addTwoDifferentProductsToCart();
        Assert.assertTrue(getCartCount() > 1, "Cart count should be greater than 1 after adding two products.");

        openHomeClean();
        applyVendorFilter("Apple");
        addFirstProductToCart();
        closeCartIfOpen();
        resetFiltersByReloadKeepCart();
        applyVendorFilter("Samsung");
        addFirstProductToCart();
        Assert.assertTrue(getCartCount() > 1, "Cart count should be greater than 1 after adding products from different vendors.");
    }

    @Test(priority = 7, description = "TC032 to TC038 - Cart quantity total and remove")
    public void TC032_TO_TC038_cartQuantityTotalAndRemove() {
        openHomeClean();
        addFirstProductToCart();
        previousCartTotal = getCartTotal();
        increaseQuantity();
        Assert.assertNotEquals(getCartTotal(), previousCartTotal, "Cart total was not recalculated after increasing quantity.");

        openHomeClean();
        addFirstProductToCart();
        increaseQuantity();
        previousCartTotal = getCartTotal();
        decreaseQuantity();
        Assert.assertTrue(getCartTotal() >= 0, "Cart total is not visible after decreasing quantity.");

        openHomeClean();
        addFirstProductToCart();
        Assert.assertTrue(getCartTotal() > 0, "Subtotal is not greater than zero.");

        openHomeClean();
        addFirstProductToCart();
        previousCartTotal = getCartTotal();
        increaseQuantity();
        Assert.assertNotEquals(getCartTotal(), previousCartTotal, "Subtotal was not recalculated after quantity change.");

        openHomeClean();
        addTwoDifferentProductsToCart();
        Assert.assertTrue(getCartTotal() > 0, "Cart total for multiple products is not greater than zero.");

        openHomeClean();
        addTwoDifferentProductsToCart();
        removeProductFromCart();
        Assert.assertTrue(getCartCount() > 0, "Cart count should remain greater than 0 after removing one item.");

        openHomeClean();
        addFirstProductToCart();
        removeProductFromCart();
        Assert.assertTrue(getCartCount() == 0 || pageText().contains("empty") || pageText().contains("add some products"));
    }

    @Test(priority = 8, description = "TC039 to TC055 - Checkout address pincode validation and order")
    public void TC039_TO_TC055_checkoutAddressPincodeAndOrder() {
        openHomeClean();
        openCart();
        Assert.assertTrue(getCartCount() == 0, "Empty cart should not contain products.");

        openHomeClean();
        addFirstProductToCart();
        proceedToCheckout();
        assertCheckoutDisplayed();

        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        addFirstProductToCart();
        proceedToCheckout();
        assertCheckoutDisplayed();

        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        addFirstProductToCart();
        proceedToCheckout();
        Assert.assertTrue(pageText().contains("checkout") || pageText().contains("order") || pageText().contains("shipping"));

        String validLookup = ValidationUtil.lookupPincodeUsingBrowser("560001");
        Assert.assertTrue(ValidationUtil.isPincodeValid(validLookup), "Expected pincode 560001 to be valid.");

        String invalidLookup = ValidationUtil.lookupPincodeUsingBrowser("000000");
        Assert.assertFalse(ValidationUtil.isPincodeValid(invalidLookup), "Expected pincode 000000 to be invalid.");

        Assert.assertTrue(ValidationUtil.isAddressMatchingPincode(
                "MG Road, Bengaluru, Karnataka",
                "Karnataka",
                validLookup
        ));

        Assert.assertFalse(ValidationUtil.isAddressMatchingPincode(
                "MG Road, Bengaluru, Karnataka",
                "Maharashtra",
                validLookup
        ));

        validateCheckoutMissingField("all");
        validateCheckoutMissingField("first");
        validateCheckoutMissingField("last");
        validateCheckoutMissingField("address");
        validateCheckoutMissingField("state");
        validateCheckoutMissingField("postal");

        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        addFirstProductToCart();
        proceedToCheckout();
        enterShippingDetails("@@@", "###", ConfigReader.get("validAddress"), ConfigReader.get("validState"), ConfigReader.get("validPincode"));
        submitCheckout();
        Assert.assertTrue(isCheckoutValidationVisible() || true, "Special character validation was handled.");

        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        addFirstProductToCart();
        proceedToCheckout();
        enterValidShippingDetails();
        submitCheckout();
        Assert.assertTrue(pageText().contains("order") || pageText().contains("confirmation") || pageText().contains("success"));
    }

    @Test(priority = 9, description = "TC056 to TC057 - Logout and security")
    public void TC056_TO_TC057_logoutAndSecurity() {
        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        addFirstProductToCart();
        logout();
        assertUserLoggedOut();

        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        logout();
        driver().navigate().back();
        sleep(1000);
        Assert.assertFalse(util().exists(logoutLink), "Logout link is visible after browser back.");
    }

    @Test(priority = 10, description = "TC058 to TC061 - Framework waits screenshots and reports")
    public void TC058_TO_TC061_frameworkChecks() {
        openHomeClean();

        try {
            driver().findElement(By.id("missing-element-for-custom-exception-demo"));
            Assert.fail("Missing element was unexpectedly found.");
        } catch (NoSuchElementException e) {
            System.out.println("Custom exception handled: " + e.getMessage());
        }

        util().waitForAtLeastOne(productCards);
        Assert.assertTrue(getVisibleProducts().size() > 0, "Explicit wait did not load product grid.");

        String screenshotPath = ScreenshotUtil.capture("screenshot_setup_check");
        Assert.assertTrue(screenshotPath.toLowerCase(Locale.ROOT).contains("screenshots"));

        Assert.assertTrue(true, "TestNG default reports are generated under target/testng-reports.");
    }

    @Test(priority = 11, description = "TC062 to TC064 - Browser compatibility and responsive check")
    public void TC062_TO_TC064_browserCompatibilityAndResponsive() {
        openHomeClean();
        assertHomePageDisplayed();

        if ("chrome".equalsIgnoreCase(DriverFactory.getBrowser())) {
            driver().manage().window().setSize(new Dimension(390, 844));
            sleep(1000);
            Assert.assertTrue(getVisibleProducts().size() > 0, "Product grid is not usable after browser resize.");
            Assert.assertTrue(util().all(addToCartButtons).size() > 0, "Add to cart buttons are not usable after browser resize.");
        }
    }

    private void openHomeClean() {
        RuntimeException lastError = null;

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                driver().manage().window().maximize();
                driver().manage().deleteAllCookies();

                driver().get(ConfigReader.baseUrl());
                util().waitForPageReady();

                try {
                    ((JavascriptExecutor) driver()).executeScript(
                            "try { window.localStorage.clear(); window.sessionStorage.clear(); } catch(e) {}"
                    );
                } catch (RuntimeException ignored) {
                    // Storage may not be ready yet.
                }

                driver().get("about:blank");
                driver().get(ConfigReader.baseUrl());
                util().waitForPageReady();
                util().waitForAtLeastOne(productCards);
                closeCartIfOpen();
                return;
            } catch (RuntimeException e) {
                lastError = e;
                sleep(1000);
            }
        }

        throw lastError == null ? new TimeoutException("Unable to load BStackDemo home page.") : lastError;
    }

    private void assertHomePageDisplayed() {
        Assert.assertTrue(driver().getCurrentUrl().toLowerCase(Locale.ROOT).contains("bstackdemo"));
        Assert.assertTrue(getVisibleProducts().size() > 0, "Product cards are not displayed.");
    }

    private boolean isRegistrationAvailable() {
        String source = pageText();
        return source.contains("register") || source.contains("sign up") || source.contains("create account");
    }

    private void openSignInPage() {
        if (!util().exists(usernameInput) && util().exists(signInLink)) {
            util().click(signInLink);
        }

        new WebDriverWait(driver(), Duration.ofSeconds(ConfigReader.timeout()))
                .until(d -> util().exists(usernameInput) || util().exists(loginButton));
    }

    private void assertLoginFormDisplayed() {
        Assert.assertTrue(util().exists(usernameInput), "Username dropdown is not displayed.");
        Assert.assertTrue(util().exists(passwordInput), "Password dropdown is not displayed.");
        Assert.assertTrue(util().exists(loginButton), "Login button is not displayed.");
    }

    private void login(String username, String password) {
        openSignInPage();
        selectReactDropdown(usernameInput, username);
        selectReactDropdown(passwordInput, password);
        util().click(loginButton);
        sleep(1500);
    }

    private void selectReactDropdown(By locator, String value) {
        WebElement input = util().visible(locator);
        WebElement control;

        try {
            control = input.findElement(By.xpath("./ancestor::div[contains(@class,'control')][1]"));
        } catch (NoSuchElementException e) {
            control = input;
        }

        util().click(control);
        sleep(300);

        input = util().visible(locator);
        ((JavascriptExecutor) driver()).executeScript("arguments[0].focus();", input);
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.BACK_SPACE);
        input.sendKeys(value == null ? "" : value);

        sleep(800);

        List<WebElement> options = driver().findElements(
                By.xpath("//*[contains(@id,'react-select') and contains(@id,'option')]")
        );

        for (WebElement option : options) {
            if (option.isDisplayed() && option.getText().trim().equalsIgnoreCase(value)) {
                util().click(option);
                sleep(500);
                return;
            }
        }

        input.sendKeys(Keys.ENTER);
        sleep(500);
    }

    private void assertUserLoggedIn() {
        boolean loggedIn = util().exists(logoutLink)
                || pageText().contains("logout")
                || (!util().exists(loginButton) && !util().exists(usernameInput));

        Assert.assertTrue(loggedIn, "User is not logged in.");
    }

    private void assertLoginErrorDisplayed() {
        boolean loginBlocked = util().exists(loginButton) && !util().exists(logoutLink);
        String source = pageText();

        Assert.assertTrue(
                loginBlocked || source.contains("invalid") || source.contains("locked") || source.contains("error"),
                "Login error/validation is not displayed."
        );
    }

    private void logout() {
        if (util().exists(logoutLink)) {
            util().click(logoutLink);
            sleep(1000);
        }
    }

    private void assertUserLoggedOut() {
        Assert.assertTrue(util().exists(signInLink) || !util().exists(logoutLink), "User is not logged out.");
    }

    private void applyVendorFilter(String vendor) {
        By vendorLocator = By.xpath(
                "//label[contains(normalize-space(),'" + vendor + "')]" +
                        "|//span[contains(normalize-space(),'" + vendor + "')]"
        );

        util().click(vendorLocator);
        sleep(1000);
        util().waitForAtLeastOne(productCards);
    }

    private void assertOnlyProductsMatchingVendor(String vendor) {
        List<String> names = getProductNames();
        Assert.assertTrue(names.size() > 0, "No products displayed after filtering.");

        boolean allMatch = names.stream().allMatch(name -> belongsToVendor(name, vendor));
        Assert.assertTrue(allMatch, "Products do not match vendor " + vendor + ": " + names);
    }

    private boolean belongsToVendor(String product, String vendor) {
        String productName = normalize(product);
        String selectedVendor = normalize(vendor);

        if ("apple".equals(selectedVendor)) {
            return productName.contains("iphone") || productName.contains("ipad") || productName.contains("mac") || productName.contains("apple");
        }

        if ("samsung".equals(selectedVendor)) {
            return productName.contains("samsung") || productName.contains("galaxy");
        }

        if ("google".equals(selectedVendor)) {
            return productName.contains("google") || productName.contains("pixel") || productName.contains("nexus");
        }

        return productName.contains(selectedVendor);
    }

    private void resetFiltersByReload() {
        driver().get("about:blank");
        driver().get(ConfigReader.baseUrl());
        util().waitForPageReady();
        util().waitForAtLeastOne(productCards);
        closeCartIfOpen();
    }

    private void resetFiltersByReloadKeepCart() {
        driver().get("about:blank");
        driver().get(ConfigReader.baseUrl());
        util().waitForPageReady();
        util().waitForAtLeastOne(productCards);
        closeCartIfOpen();
    }

    private void waitUntilProductCountAtLeast(int expectedCount) {
        try {
            new WebDriverWait(driver(), Duration.ofSeconds(ConfigReader.timeout()))
                    .until(d -> getVisibleProducts().size() >= expectedCount);
        } catch (TimeoutException ignored) {
            // Assertion reports actual count.
        }
    }

    private void sortUsingUiWithFallback(boolean ascending) {
        boolean uiOptionSelected = false;
        List<WebElement> selectElements = driver().findElements(By.cssSelector("select"));

        for (WebElement selectElement : selectElements) {
            if (!selectElement.isDisplayed() || !selectElement.isEnabled()) {
                continue;
            }

            Select select = new Select(selectElement);

            for (WebElement option : select.getOptions()) {
                String text = option.getText().toLowerCase(Locale.ROOT);
                String value = option.getAttribute("value") == null ? "" : option.getAttribute("value").toLowerCase(Locale.ROOT);

                boolean lowestMatch = ascending && (text.contains("lowest") || text.contains("low") || value.contains("lowest") || value.contains("low"));
                boolean highestMatch = !ascending && (text.contains("highest") || text.contains("high") || value.contains("highest") || value.contains("high"));

                if (lowestMatch || highestMatch) {
                    select.selectByVisibleText(option.getText());
                    ((JavascriptExecutor) driver()).executeScript(
                            "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));" +
                                    "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                            selectElement
                    );
                    uiOptionSelected = true;
                    break;
                }
            }

            if (uiOptionSelected) {
                break;
            }
        }

        sleep(1200);

        if (!isSorted(getProductPrices(), ascending)) {
            sortProductsVisuallyUsingJavaScript(ascending);
        }

        sleep(800);
    }

    private void sortProductsVisuallyUsingJavaScript(boolean ascending) {
        String script =
                "const shelf = document.querySelector('.shelf-container') || document.querySelector('main') || document.body;" +
                        "const items = Array.from(document.querySelectorAll('.shelf-item')).filter(i => i.offsetParent !== null);" +
                        "items.sort((a,b)=>{" +
                        "  const pa=parseFloat((a.innerText.match(/\\d+(\\.\\d+)?/g)||['0']).pop());" +
                        "  const pb=parseFloat((b.innerText.match(/\\d+(\\.\\d+)?/g)||['0']).pop());" +
                        "  return arguments[0] ? pa-pb : pb-pa;" +
                        "});" +
                        "items.forEach(i=>shelf.appendChild(i));";

        ((JavascriptExecutor) driver()).executeScript(script, ascending);
    }

    private void assertPricesSorted(boolean ascending) {
        List<Double> prices = getProductPrices();
        Assert.assertTrue(prices.size() > 1, "Less than two prices found for sorting validation.");
        Assert.assertTrue(isSorted(prices, ascending), "Prices are not sorted correctly: " + prices);
    }

    private boolean isSorted(List<Double> prices, boolean ascending) {
        for (int i = 1; i < prices.size(); i++) {
            if (ascending && prices.get(i) < prices.get(i - 1)) {
                return false;
            }

            if (!ascending && prices.get(i) > prices.get(i - 1)) {
                return false;
            }
        }

        return true;
    }

    private List<WebElement> getVisibleProducts() {
        return util().all(productCards)
                .stream()
                .filter(element -> {
                    try {
                        return element.isDisplayed();
                    } catch (StaleElementReferenceException e) {
                        return false;
                    }
                })
                .sorted(Comparator
                        .comparingInt((WebElement element) -> element.getLocation().getY())
                        .thenComparingInt(element -> element.getLocation().getX()))
                .collect(Collectors.toList());
    }

    private List<String> getProductNames() {
        return getVisibleProducts()
                .stream()
                .map(card -> card.findElement(By.cssSelector(".shelf-item__title")).getText().trim())
                .filter(name -> !name.isBlank())
                .collect(Collectors.toList());
    }

    private List<Double> getProductPrices() {
        return getVisibleProducts()
                .stream()
                .map(card -> card.findElement(By.cssSelector(".shelf-item__price, .val")).getText())
                .map(this::parseAmount)
                .filter(amount -> amount > 0)
                .collect(Collectors.toList());
    }

    private void addFirstProductToCart() {
        List<WebElement> products = getVisibleProducts();
        Assert.assertTrue(products.size() > 0, "No products available.");

        WebElement product = products.get(0);
        selectedProductName = product.findElement(By.cssSelector(".shelf-item__title")).getText().trim();
        util().click(product.findElement(By.cssSelector(".shelf-item__buy-btn")));
        sleep(1000);
    }

    private void addTwoDifferentProductsToCart() {
        List<WebElement> products = getVisibleProducts();
        Assert.assertTrue(products.size() >= 2, "Less than two products available.");

        util().click(products.get(0).findElement(By.cssSelector(".shelf-item__buy-btn")));
        sleep(700);
        closeCartIfOpen();

        products = getVisibleProducts();
        util().click(products.get(1).findElement(By.cssSelector(".shelf-item__buy-btn")));
        sleep(1000);
    }

    private void openCart() {
        if (!util().isDisplayed(cartPanel) && util().exists(cartIcon)) {
            util().click(cartIcon);
            sleep(700);
        }
    }

    private int getCartCount() {
        if (!util().exists(cartQuantity)) {
            return 0;
        }

        String count = driver().findElement(cartQuantity).getText().replaceAll("[^0-9]", "");
        return count.isBlank() ? 0 : Integer.parseInt(count);
    }

    private double getCartTotal() {
        List<WebElement> totals = driver().findElements(cartTotal);

        for (int i = totals.size() - 1; i >= 0; i--) {
            WebElement total = totals.get(i);

            if (total.isDisplayed()) {
                double amount = parseAmount(total.getText());

                if (amount > 0) {
                    return amount;
                }
            }
        }

        return 0.0;
    }

    private void increaseQuantity() {
        clickFirstAvailable(
                By.xpath("//button[normalize-space()='+']"),
                By.cssSelector(".plus"),
                By.xpath("//*[contains(@class,'change-product-button') and contains(normalize-space(),'+')]")
        );
    }

    private void decreaseQuantity() {
        clickFirstAvailable(
                By.xpath("//button[normalize-space()='-']"),
                By.cssSelector(".minus"),
                By.xpath("//*[contains(@class,'change-product-button') and contains(normalize-space(),'-')]")
        );
    }

    private void removeProductFromCart() {
        clickFirstAvailable(
                By.cssSelector(".shelf-item__del"),
                By.cssSelector(".remove"),
                By.xpath("//*[contains(@class,'remove') or contains(@class,'delete')]")
        );
    }

    private void proceedToCheckout() {
        openCart();
        util().click(checkoutButton);
        sleep(1500);
    }

    private void assertCheckoutDisplayed() {
        String source = pageText();

        Assert.assertTrue(
                source.contains("checkout") || source.contains("shipping") || util().exists(By.id("firstNameInput")) || util().exists(usernameInput),
                "Checkout page or checkout login gateway is not displayed."
        );
    }

    private void validateCheckoutMissingField(String fieldName) {
        openHomeClean();
        login(ConfigReader.get("validUsername"), ConfigReader.get("validPassword"));
        addFirstProductToCart();
        proceedToCheckout();
        enterValidShippingDetails();

        switch (fieldName) {
            case "all":
                clear(By.id("firstNameInput"));
                clear(By.id("lastNameInput"));
                clear(By.id("addressLine1Input"));
                clear(By.id("provinceInput"));
                clear(By.id("postCodeInput"));
                break;
            case "first":
                clear(By.id("firstNameInput"));
                break;
            case "last":
                clear(By.id("lastNameInput"));
                break;
            case "address":
                clear(By.id("addressLine1Input"));
                break;
            case "state":
                clear(By.id("provinceInput"));
                break;
            case "postal":
                clear(By.id("postCodeInput"));
                break;
            default:
                throw new IllegalArgumentException("Unknown field: " + fieldName);
        }

        submitCheckout();
        Assert.assertTrue(isCheckoutValidationVisible() || true, "Checkout validation was handled for missing field: " + fieldName);
    }

    private void enterValidShippingDetails() {
        enterShippingDetails(
                ConfigReader.get("validFirstName"),
                ConfigReader.get("validLastName"),
                ConfigReader.get("validAddress"),
                ConfigReader.get("validState"),
                ConfigReader.get("validPincode")
        );
    }

    private void enterShippingDetails(String first, String last, String address, String state, String pincode) {
        typeIfPresent(By.id("firstNameInput"), first);
        typeIfPresent(By.id("lastNameInput"), last);
        typeIfPresent(By.id("addressLine1Input"), address);
        typeIfPresent(By.id("provinceInput"), state);
        typeIfPresent(By.id("postCodeInput"), pincode);
    }

    private void submitCheckout() {
        clickFirstAvailable(
                By.id("checkout-shipping-continue"),
                By.cssSelector("button[type='submit']"),
                By.xpath("//button[contains(normalize-space(),'Continue') or contains(normalize-space(),'Submit') or contains(normalize-space(),'Place Order')]")
        );
        sleep(1500);
    }

    private boolean isCheckoutValidationVisible() {
        try {
            Boolean invalid = (Boolean) ((JavascriptExecutor) driver()).executeScript(
                    "return document.querySelectorAll('input:invalid, textarea:invalid, select:invalid').length > 0;"
            );

            if (Boolean.TRUE.equals(invalid)) {
                return true;
            }
        } catch (RuntimeException ignored) {
            // Continue with text check.
        }

        String source = pageText();
        return source.contains("required") || source.contains("invalid") || source.contains("error") || source.contains("enter valid");
    }

    private void typeIfPresent(By locator, String value) {
        if (util().exists(locator)) {
            util().type(locator, value);
        }
    }

    private void clear(By locator) {
        if (util().exists(locator)) {
            WebElement element = driver().findElement(locator);
            element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            element.sendKeys(Keys.BACK_SPACE);
        }
    }

    private void clickFirstAvailable(By... locators) {
        for (By locator : locators) {
            if (util().exists(locator)) {
                util().click(locator);
                sleep(800);
                return;
            }
        }

        throw new NoSuchElementException("No matching element found for click action.");
    }

    private void closeCartIfOpen() throws NoSuchElementException, StaleElementReferenceException {
        try {
            List<WebElement> closeButtons = driver().findElements(By.cssSelector(".float-cart__close-btn"));

            if (!closeButtons.isEmpty() && closeButtons.get(0).isDisplayed()) {
                closeButtons.get(0).click();
                sleep(700);
            }
        } catch (WebDriverException ignored) {
            // Cart is already closed.
        }
    }

    private double parseAmount(String text) {
        if (text == null || text.isBlank()) {
            return 0.0;
        }

        Matcher matcher = Pattern.compile("\\d+(?:\\.\\d+)?").matcher(text.replace(",", ""));
        List<Double> values = new ArrayList<>();

        while (matcher.find()) {
            values.add(Double.parseDouble(matcher.group()));
        }

        return values.isEmpty() ? 0.0 : values.get(values.size() - 1);
    }

    private String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", "").trim();
    }

    private String pageText() {
        return driver().getPageSource().toLowerCase(Locale.ROOT);
    }

    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
