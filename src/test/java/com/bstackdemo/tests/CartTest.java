package com.bstackdemo.tests;

import com.bstackdemo.base.BaseTest;

import org.testng.Assert;
import org.testng.annotations.Test;


public class CartTest
        extends BaseTest {


    @Test(
            priority = 1,
            description =
                    "Add product and verify cart"
    )
    public void addProductToCartTest() {


        homePage.openHomeClean();


        int beforeAdd =
                cartPage.getCartCount();


        String productName =
                productPage
                        .addFirstProductToCart();


        Assert.assertTrue(

                cartPage
                        .waitForCartCountGreaterThan(
                                beforeAdd
                        ),

                "Cart count did not increase"
        );


        Assert.assertTrue(

                cartPage
                        .containsProduct(
                                productName
                        ),

                "Selected product not found in cart"
        );
    }


    @Test(
            priority = 2,
            description =
                    "Add two different products"
    )
    public void addTwoProductsTest() {


        homePage.openHomeClean();


        int initialCount =
                cartPage.getCartCount();


        productPage.addProductByIndex(
                0
        );


        Assert.assertTrue(

                cartPage
                        .waitForCartCountGreaterThan(
                                initialCount
                        ),

                "First product was not added"
        );


        int countAfterFirstProduct =
                cartPage.getCartCount();


        cartPage.closeCart();


        productPage.addProductByIndex(
                1
        );


        Assert.assertTrue(

                cartPage
                        .waitForCartCountGreaterThan(
                                countAfterFirstProduct
                        ),

                "Second product was not added"
        );


        Assert.assertTrue(

                cartPage.getCartCount()
                        > countAfterFirstProduct,

                "Two different products were not added"
        );
    }


    @Test(
            priority = 3,
            description =
                    "Verify cart total changes"
    )
    public void cartQuantityTotalTest() {


        homePage.openHomeClean();


        int initialCount =
                cartPage.getCartCount();


        productPage
                .addFirstProductToCart();


        Assert.assertTrue(

                cartPage
                        .waitForCartCountGreaterThan(
                                initialCount
                        ),

                "Product was not added"
        );


        double beforeIncrease =
                cartPage.getCartTotal();


        Assert.assertTrue(

                cartPage.increaseQuantity(),

                "Quantity did not increase"
        );


        double afterIncrease =
                cartPage.getCartTotal();


        Assert.assertTrue(

                afterIncrease > beforeIncrease,

                "Cart total did not increase"
        );
    }


    @Test(
            priority = 4,
            description =
                    "Remove product from cart"
    )
    public void removeProductTest() {


        homePage.openHomeClean();


        int initialCount =
                cartPage.getCartCount();


        productPage
                .addFirstProductToCart();


        Assert.assertTrue(

                cartPage
                        .waitForCartCountGreaterThan(
                                initialCount
                        ),

                "Product was not added before removal"
        );


        int beforeRemove =
                cartPage.getCartCount();


        Assert.assertTrue(

                cartPage.removeProduct(),

                "Cart did not update after product removal"
        );


        Assert.assertTrue(

                cartPage.getCartCount()
                        < beforeRemove,

                "Product was not removed"
        );
    }
}