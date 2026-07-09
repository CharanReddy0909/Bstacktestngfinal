package com.bstackdemo.utils;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.InputStream;


public final class ExcelUtil {

    private ExcelUtil() {

    }


    public static Object[][] readExcelData(
            String resourcePath,
            String sheetName) {


        try (

                InputStream input =
                        ExcelUtil.class
                                .getClassLoader()
                                .getResourceAsStream(
                                        resourcePath
                                )

        ) {


            if (input == null) {

                throw new RuntimeException(
                        "Excel file not found: "
                                + resourcePath
                );
            }


            try (Workbook workbook =
                         WorkbookFactory.create(
                                 input
                         )) {


                Sheet sheet =
                        workbook.getSheet(
                                sheetName
                        );


                if (sheet == null) {

                    throw new RuntimeException(
                            "Sheet not found: "
                                    + sheetName
                    );
                }


                int totalRows =
                        sheet.getPhysicalNumberOfRows();


                if (totalRows <= 1) {

                    return new Object[0][0];
                }


                Row headerRow =
                        sheet.getRow(0);


                int totalColumns =
                        headerRow.getLastCellNum();


                Object[][] data =
                        new Object
                                [totalRows - 1]
                                [totalColumns];


                DataFormatter formatter =
                        new DataFormatter();


                for (int rowIndex = 1;
                     rowIndex < totalRows;
                     rowIndex++) {


                    Row row =
                            sheet.getRow(rowIndex);


                    for (int columnIndex = 0;
                         columnIndex < totalColumns;
                         columnIndex++) {


                        if (row == null ||
                                row.getCell(
                                        columnIndex
                                ) == null) {

                            data
                                    [rowIndex - 1]
                                    [columnIndex] = "";

                        } else {

                            data
                                    [rowIndex - 1]
                                    [columnIndex] =

                                    formatter
                                            .formatCellValue(
                                                    row.getCell(
                                                            columnIndex
                                                    )
                                            );
                        }
                    }
                }


                return data;
            }


        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to read Excel data from: "
                            + resourcePath,
                    e
            );
        }
    }
}