package io.github.logeshlodi.letcode.utils;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;

import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * The ExtentReports API on its own: a reporter (the HTML file), the report object, tests and
 * steps, and flush() to write the file.
 *
 * <p>Formerly AutomationReport.java, a main() method that wrote TestReport.html into the project
 * root (where it got committed) and pointed at an "img.png" that did not exist. It now writes to
 * target/ and embeds the screenshot as Base64, which keeps the report a single portable file.
 */
public class AutomationReportDemoTest {

    /** A 1x1 PNG, standing in for a real screenshot. */
    private static final String TINY_PNG =
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==";

    @Test(groups = "unit", description = "Builds a two-test Extent report by hand")
    public void buildReport() {
        Path file = Path.of("target", "extent", "automation-report.html");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(new ExtentSparkReporter(file.toString()));

        ExtentTest search = extent.createTest("TC001 - Search product")
                .assignAuthor("Logesh")
                .assignCategory("smoke");
        search.pass("Enter the desired product name");
        search.pass("Check if the product is listed");
        search.pass("Add the product to the cart");

        ExtentTest payment = extent.createTest("TC002 - Payment");
        payment.pass("Navigated to the payment page");
        payment.fail("Payment failed (an expected failure, to show how one looks)",
                MediaEntityBuilder.createScreenCaptureFromBase64String(TINY_PNG).build());

        extent.flush();

        assertThat(file).as("report file written").isNotEmptyFile();
        assertThat(payment.getStatus()).isEqualTo(Status.FAIL);
    }
}
