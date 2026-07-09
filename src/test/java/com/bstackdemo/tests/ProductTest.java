package com.bstackdemo.tests;

import com.bstackdemo.base.BaseTest;

import org.testng.Assert;
import org.testng.annotations.Test;


public class ProductTest
        extends BaseTest {


    @Test(
            priority = 1,
            description =
                    "Verify home page and product listing"
    )
    public void productListingTest() {


        homePage.openHomeClean();


        Assert.assertTrue(

                homePage
                        .isHomePageDisplayed(),

                "Home page is not displayed"
        );


        Assert.assertTrue(

                homePage
                        .getProductCount() > 0,

                "No products are displayed"
        );
    }


    @Test(
            priority = 2,
            description =
                    "Verify Apple vendor filter"
    )
    public void appleFilterTest() {


        homePage.openHomeClean();


        homePage.applyVendorFilter(
                "Apple"
        );


        Assert.assertTrue(

                productPage
                        .allProductsBelongToVendor(
                                "Apple"
                        ),

                "Non-Apple products are displayed"
        );
    }


    @Test(
            priority = 3,
            description =
                    "Verify low-to-high sorting"
    )
    public void lowToHighSortTest() {


        homePage.openHomeClean();


        boolean sortingControlFound =
                productPage.sortByPrice(
                        true
                );


        Assert.assertTrue(

                sortingControlFound,

                "Price sorting control was not found"
        );


        Assert.assertTrue(

                productPage
                        .arePricesSorted(
                                true
                        ),

                "Products are not sorted low to high"
        );
    }


    @Test(
            priority = 4,
            description =
                    "Verify high-to-low sorting"
    )
    public void highToLowSortTest() {


        homePage.openHomeClean();


        boolean sortingControlFound =
                productPage.sortByPrice(
                        false
                );


        Assert.assertTrue(

                sortingControlFound,

                "Price sorting control was not found"
        );


        Assert.assertTrue(

                productPage
                        .arePricesSorted(
                                false
                        ),

                "Products are not sorted high to low"
        );
    }
}