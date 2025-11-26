package utils;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.openqa.selenium.WebDriver;

import java.io.File;

public class TestListener implements ITestListener {

    private static final String REPORT_PATH = System.getProperty("user.dir")
            + File.separator + "test-output" + File.separator + "ExtentReports" + File.separator + "index.html";

    @Override
    public void onStart(ITestContext context) {
        // Initialize Extent once
        ExtentReport.createInstance(REPORT_PATH);
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String desc = result.getMethod().getDescription();
        if (desc == null) desc = testName;
        ExtentReport.createTest(testName, desc);
        ExtentReport.getTest().log(Status.INFO, "Test started: " + testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentReport.getTest().log(Status.PASS, "Test passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentReport.getTest().log(Status.FAIL, "Test failed: " + result.getThrowable());

        try {
            // First try a getter method on the test instance (preferred)
            Object instance = result.getInstance();
            WebDriver driver = null;

            try {
                // If your BaseTest defines public WebDriver getDriver(), this will work
                driver = (WebDriver) instance.getClass().getMethod("getDriver").invoke(instance);
            } catch (NoSuchMethodException nsme) {
                // fallback to reflection to find a 'driver' field on superclass
                try {
                    java.lang.reflect.Field f = instance.getClass().getSuperclass().getDeclaredField("driver");
                    f.setAccessible(true);
                    driver = (WebDriver) f.get(instance);
                } catch (NoSuchFieldException | IllegalAccessException ignored) {
                    // driver remains null
                }
            }

            if (driver != null) {
                String screenshotPath = Screenshot.takeScreenshot(driver, result.getMethod().getMethodName());
                ExtentReport.getTest().fail("Screenshot of failure",
                        MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } else {
                ExtentReport.getTest().warning("WebDriver instance not found; screenshot not captured.");
            }
        } catch (Exception e) {
            ExtentReport.getTest().warning("Could not capture screenshot: " + e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentReport.getTest().log(Status.SKIP, "Test skipped: " + result.getMethod().getMethodName());
    }

    @Override
    public void onFinish(ITestContext context) {
        // flush the report once suite finished
        if (ExtentReport.getExtent() != null) {
            ExtentReport.getExtent().flush();
        }
    }

    // unused
    @Override public void onTestFailedButWithinSuccessPercentage(ITestResult result) {}
}
