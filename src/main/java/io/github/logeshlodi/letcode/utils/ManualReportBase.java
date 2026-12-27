package io.github.logeshlodi.letcode.utils;

import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * The hand-written way to use ExtentReports: a base class that tests extend and call
 * {@link #stepReport(String, String)} from. Kept to show the idea step by step.
 *
 * <p>For real suites the framework uses {@code io.github.logeshlodi.letcode.report.ExtentTestListener} instead,
 * which reports every test, with a screenshot on failure, without any code in the tests.
 *
 * <p>Changes: the report is written to {@code target/extent/manual-report.html} instead of the
 * project root (so it is never committed), and the step status uses ExtentReports' own
 * {@link Status} values instead of a switch on strings.
 */
public class ManualReportBase {

    protected ExtentReports extent;
    protected ExtentTest test;
    protected String testName = "";
    protected String author = "";
    protected String category = "";

    @BeforeSuite(alwaysRun = true)
    protected void startReport() {
        extent = new ExtentReports();
        extent.attachReporter(new ExtentSparkReporter("target/extent/manual-report.html"));
    }

    @AfterSuite(alwaysRun = true)
    protected void stopReport() {
        extent.flush();
    }

    @BeforeClass(alwaysRun = true)
    protected void createTest() {
        test = extent.createTest(testName).assignAuthor(author).assignCategory(category);
    }

    /**
     * Logs one step.
     *
     * @param status pass, fail, info, warning or skip (any case)
     */
    protected void stepReport(String status, String description) {
        test.log(Status.valueOf(status.trim().toUpperCase(java.util.Locale.ROOT)), description);
    }
}
