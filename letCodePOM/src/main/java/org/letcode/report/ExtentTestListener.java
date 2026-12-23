package org.letcode.report;

import org.letcode.config.Config;
import org.letcode.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;

/**
 * A TestNG listener that writes every test into the Extent report, with no code in the tests.
 * Register it once in the suite XML ({@code <listeners>}).
 *
 * <p>On failure it attaches a screenshot. The screenshot is taken in {@link #afterInvocation},
 * which TestNG calls straight after the test method and before {@code @AfterMethod} closes the
 * browser; by the time {@code onTestFailure} runs the browser may already be gone.
 */
public class ExtentTestListener implements ITestListener, IInvokedMethodListener, ISuiteListener {

    private static final String SCREENSHOT = "letcode.screenshot";
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params.length > 0) {
            name += " " + java.util.Arrays.toString(params);
        }
        ExtentTest test = ExtentManager.get()
                .createTest(name, result.getMethod().getDescription())
                .assignCategory(result.getMethod().getGroups())
                .assignDevice(Config.browser().name().toLowerCase(java.util.Locale.ROOT));
        TEST.set(test);
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (method.isTestMethod() && !result.isSuccess() && DriverManager.hasDriver()) {
            try {
                String png = ((TakesScreenshot) DriverManager.get()).getScreenshotAs(OutputType.BASE64);
                result.setAttribute(SCREENSHOT, png);
            } catch (RuntimeException e) {
                result.setAttribute(SCREENSHOT, null); // the browser may have crashed; the report still gets the error
            }
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TEST.get().pass("Passed");
        TEST.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TEST.get();
        Object png = result.getAttribute(SCREENSHOT);
        if (png != null) {
            test.fail(result.getThrowable(),
                    MediaEntityBuilder.createScreenCaptureFromBase64String(png.toString(), "Screen at failure").build());
        } else {
            test.fail(result.getThrowable());
        }
        TEST.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = TEST.get();
        if (test == null) {
            test = ExtentManager.get().createTest(result.getMethod().getMethodName());
        }
        test.skip(result.getThrowable() == null ? "Skipped" : result.getThrowable().getMessage());
        TEST.remove();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.flush();
    }
}
