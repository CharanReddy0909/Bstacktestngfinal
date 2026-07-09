package com.bstackdemo.dataproviders;

import com.bstackdemo.utils.ExcelUtil;

import org.testng.annotations.DataProvider;


public class TestDataProvider {


    @DataProvider(
            name = "loginData"
    )
    public static Object[][]
    getLoginData() {


        return ExcelUtil.readExcelData(

                "testdata/TestData.xlsx",

                "LoginData"
        );
    }


    @DataProvider(
            name = "missingCheckoutFields"
    )
    public static Object[][]
    getMissingCheckoutFields() {


        return new Object[][]{

                {"firstName"},

                {"lastName"},

                {"address"},

                {"state"},

                {"pincode"}
        };
    }
}