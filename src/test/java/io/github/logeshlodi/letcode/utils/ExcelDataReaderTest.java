package io.github.logeshlodi.letcode.utils;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

/** Checks the Excel readers without starting a browser. */
public class ExcelDataReaderTest {

    @Test(groups = "unit", description = "Every data row becomes one array of strings")
    public void readsAllRows() {
        Object[][] data = ExcelDataReader.getExcelData("login-data");
        assertThat(data).hasDimensions(3, 4);
        assertThat(data[0][3]).isEqualTo("success");
    }

    @Test(groups = "unit", description = "Numbers are read as the text Excel shows")
    public void numbersStayText() {
        try (ExcelUtils excel = ExcelUtils.openTestData("student-data", "STUDENT_DATA")) {
            assertThat(excel.getCellData(1, 4)).isEqualTo("9876543210");
            assertThat(excel.getRowCountInSheet()).isEqualTo(2);
        }
    }

    @Test(groups = "unit", expectedExceptions = IllegalArgumentException.class,
            description = "A missing workbook gives a clear error")
    public void missingWorkbook() {
        ExcelDataReader.getExcelData("NoSuchFile");
    }
}
