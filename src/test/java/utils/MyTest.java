package utils;

import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

/**
 * Uses the hand-written {@link Report} base class. The report lands in target/extent/manual-report.html.
 * No browser is needed.
 */
public class MyTest extends Report {

    @BeforeTest(alwaysRun = true)
    void setData() {
        desc = "first test";
        author = "Logesh";
        category = "sanity";
    }

    @Test(groups = "unit", description = "Writes steps into a hand-made Extent report")
    void myTest() {
        stepReport("info", "Test begins");
        stepReport("pass", "some description");
        stepReport("info", "Test ends");
    }
}
