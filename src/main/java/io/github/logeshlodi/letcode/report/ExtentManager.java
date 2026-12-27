package io.github.logeshlodi.letcode.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * Singleton: one ExtentReports object for the whole run, created the first time it is needed.
 *
 * <p>A singleton is right here because the report is a single shared file. It would be wrong
 * for the WebDriver, which must be one per thread (see DriverManager).
 */
public final class ExtentManager {

    public static final String REPORT_PATH = "target/extent-report/index.html";

    private static ExtentReports extent;

    private ExtentManager() {
    }

    public static synchronized ExtentReports get() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setDocumentTitle("letCodePOM test report");
            spark.config().setReportName("letCodePOM");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extent;
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
