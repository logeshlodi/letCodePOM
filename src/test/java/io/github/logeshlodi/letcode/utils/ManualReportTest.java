package io.github.logeshlodi.letcode.utils;

import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

/**
 * Uses the hand-written {@link ManualReportBase} base class. The report lands in target/extent/manual-report.html.
 * No browser is needed.
 */
public class ManualReportTest extends ManualReportBase {

    @BeforeTest(alwaysRun = true)
    void setData() {
        testName = "first test";
        author = "Logesh";
        category = "sanity";
    }

    @Test(groups = "unit", description = "Writes steps into a hand-made Extent report")
    void writeStepsToManualReport() {
        stepReport("info", "Test begins");
        stepReport("pass", "some description");
        stepReport("info", "Test ends");
    }
}
