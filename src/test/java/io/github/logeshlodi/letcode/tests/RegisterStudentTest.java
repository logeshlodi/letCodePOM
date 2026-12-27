package io.github.logeshlodi.letcode.tests;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import io.github.logeshlodi.letcode.pages.StudentRegistrationPage;
import io.github.logeshlodi.letcode.pages.StudentRegistrationPage.Student;
import io.github.logeshlodi.letcode.base.LetCodeBase;
import org.testng.annotations.Test;

import io.github.logeshlodi.letcode.utils.ExcelUtils;

/**
 * Data-driven form filling that writes PASS or FAIL back next to each row.
 *
 * <p>Changes from the original version, and why:
 * <ul>
 *   <li>Locators moved into {@link StudentRegistrationPage}.</li>
 *   <li>No Adblock Plus extension: the page object clicks around adverts, so the 2.7 MB
 *       third-party extension file is gone from the repo.</li>
 *   <li>The workbook path was "src\\test\\java\\testData\\", which only works on Windows.
 *       It is now read from the classpath.</li>
 *   <li>Results go to target/test-results/student-data-results.xlsx, so the committed workbook
 *       no longer changes on every run.</li>
 *   <li>Every row gets a fresh form and is asserted, instead of reusing elements found once
 *       before the loop (which go stale when the page re-renders). Opening the form again for each row
 *       also replaces closing the confirmation dialog, which demoqa does not always let a script close.</li>
 * </ul>
 */
public class RegisterStudentTest extends LetCodeBase {

    private static final String SUCCESS = "Thanks for submitting the form";

    @Test(groups = {"ui", "live"}, description = "Registers every student in student-data.xlsx")
    public void dataDriven() {
        try (ExcelUtils excel = ExcelUtils.openTestData("student-data", "STUDENT_DATA")) {
            int failures = 0;
            for (int row = 1; row <= excel.getRowCountInSheet(); row++) {
                Student student = new Student(
                        excel.getCellData(row, 0), excel.getCellData(row, 1), excel.getCellData(row, 2),
                        excel.getCellData(row, 3), excel.getCellData(row, 4), excel.getCellData(row, 5));

                StudentRegistrationPage form = new StudentRegistrationPage(driver()).open().fill(student).submit();
                boolean passed = SUCCESS.equals(form.getConfirmationTitle());
                excel.setCellValue(row, 6, passed ? "PASS" : "FAIL");
                if (!passed) {
                    failures++;
                }
            }
            excel.saveAs(Path.of("target", "test-results", "student-data-results.xlsx"));
            assertThat(failures).as("rows that did not show the confirmation").isZero();
        }
    }
}
