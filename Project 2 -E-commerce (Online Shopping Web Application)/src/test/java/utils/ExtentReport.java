package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReport {
    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> tlTest = new ThreadLocal<>();

    /**
     * Initialize (only once) the ExtentReports instance.
     * Call this from TestListener.onStart()
     */
    public static synchronized ExtentReports createInstance(String reportPath) {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            spark.config().setReportName("Demoblaze Automation Report");
            spark.config().setDocumentTitle("Demoblaze Test Results");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extent;
    }

    /**
     * Create a new ExtentTest and bind it to the current thread (ThreadLocal).
     */
    public static synchronized ExtentTest createTest(String testName, String description) {
        if (extent == null) {
            throw new IllegalStateException("ExtentReport not initialized. Call createInstance(reportPath) first.");
        }
        ExtentTest test = extent.createTest(testName, description);
        tlTest.set(test);
        return test;
    }

    /**
     * Return the ExtentTest for the current thread (may be null if none created).
     */
    public static ExtentTest getTest() {
        return tlTest.get();
    }

    /**
     * Return the underlying ExtentReports instance (useful for flush).
     */
    public static ExtentReports getExtent() {
        return extent;
    }
}
