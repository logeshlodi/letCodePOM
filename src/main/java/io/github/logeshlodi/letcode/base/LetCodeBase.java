package io.github.logeshlodi.letcode.base;

import io.github.logeshlodi.letcode.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;

import io.github.logeshlodi.letcode.utils.ExcelDataReader;

/**
 * Base class for the Page Object Model tests.
 *
 * <p>It owns the browser life cycle: a fresh browser before every test method and
 * {@code quit()} after it, even when the test fails. Page objects never start or stop browsers.
 *
 * <p>Changes from the original version, and why:
 * <ul>
 *   <li>The old version always started Firefox and always opened phptravels.net, which now
 *       blocks automated browsers. The browser now comes from the settings and each page object
 *       opens its own page.</li>
 *   <li>The driver lives in {@link DriverManager}, one per thread, so classes and methods can run
 *       in parallel without sharing a browser.</li>
 *   <li>No implicit wait: page objects use explicit waits.</li>
 * </ul>
 */
public class LetCodeBase {

    /** Name of the workbook in src/test/resources/testdata, without ".xlsx", for {@link #dataProvider()}. */
    protected String fileName = "";

    /**
     * Data-driven testing: every row of the workbook (after the header row) becomes one run
     * of the test method, and every column becomes one method parameter.
     */
    @DataProvider(name = "data")
    public Object[][] dataProvider() {
        return ExcelDataReader.getExcelData(fileName);
    }

    @BeforeMethod(alwaysRun = true)
    public void startApp() {
        DriverManager.start();
    }

    @AfterMethod(alwaysRun = true)
    public void closeApp() {
        DriverManager.quit();
    }

    /** The browser for the current test. */
    protected WebDriver driver() {
        return DriverManager.get();
    }
}
