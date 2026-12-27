package io.github.logeshlodi.letcode.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import io.github.logeshlodi.letcode.config.Config;
import io.github.logeshlodi.letcode.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentTest;

import com.aventstack.extentreports.MediaEntityBuilder;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;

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
                WebDriver driver = DriverManager.get();
                String png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
                result.setAttribute(SCREENSHOT, png);
                String html = driver.getPageSource();
                saveEvidence(result, png, driver.getCurrentUrl(), html);
                // The same evidence in the Allure report, attached to the failing test.
                Allure.attachment("Screen at failure", "image/png",
                        new java.io.ByteArrayInputStream(Base64.getDecoder().decode(png)),
                        AttachmentOptions.withFileExtension("png"));
                Allure.attachment("Page HTML at failure", "text/html",
                        new java.io.ByteArrayInputStream(html.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                        AttachmentOptions.withFileExtension("html"));
            } catch (RuntimeException e) {
                result.setAttribute(SCREENSHOT, null); // the browser may have crashed; the report still gets the error
            }
        }
    }

    /**
     * Also writes the screenshot and the page's HTML to target/failures/, so a failure on a CI
     * machine can be investigated from the build artifacts without running it again.
     */
    private static void saveEvidence(ITestResult result, String base64Png, String url, String html) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName()
                + "-" + System.currentTimeMillis();
        Path folder = Path.of("target", "failures");
        try {
            Files.createDirectories(folder);
            Files.write(folder.resolve(name + ".png"), Base64.getDecoder().decode(base64Png));
            Files.writeString(folder.resolve(name + ".html"), "<!-- " + url + " -->\n" + html);
        } catch (IOException e) {
            // Evidence is a help, not a requirement: never let it hide the real test failure.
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
