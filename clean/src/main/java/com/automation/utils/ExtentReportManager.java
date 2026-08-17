package com.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager — singleton wrapper around ExtentReports 5.x.
 *
 * Each test run creates a timestamped HTML report under test-output/reports/.
 * ExtentTest objects are stored in a ThreadLocal so parallel tests are safe.
 */
public class ExtentReportManager {

    private static final Logger log = LogManager.getLogger(ExtentReportManager.class);

    private static ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();

    private ExtentReportManager() {}

    // ──────────────────────────────────────────────────────────────
    //  Setup & teardown
    // ──────────────────────────────────────────────────────────────

    /** Creates the ExtentReports instance. Call once in @BeforeSuite. */
    public static synchronized ExtentReports createInstance() {
        if (extentReports == null) {
            // Timestamped file name
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String reportPath = "test-output/reports/ExtentReport_" + timestamp + ".html";

            // Ensure output directory exists
            new File("test-output/reports").mkdirs();
            new File("test-output/screenshots").mkdirs();
            new File("test-output/logs").mkdirs();

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("E-Commerce Automation Report");
            sparkReporter.config().setReportName("Sauce Demo - Automation Test Results");
            sparkReporter.config().setTimeStampFormat("EEEE, MMMM dd, yyyy, hh:mm a '('zzz')'");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("Application", "Sauce Demo");
            extentReports.setSystemInfo("Environment", "QA");
            extentReports.setSystemInfo("Browser", ConfigReader.get("browser"));
            extentReports.setSystemInfo("Base URL", ConfigReader.get("url"));
            extentReports.setSystemInfo("Tester", System.getProperty("user.name"));
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));

            log.info("ExtentReport initialised at: {}", reportPath);
        }
        return extentReports;
    }

    /** Flushes and writes the report to disk. Call in @AfterSuite. */
    public static void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("ExtentReport flushed successfully.");
        }
    }

    // ──────────────────────────────────────────────────────────────
    //  Per-test methods (thread-safe)
    // ──────────────────────────────────────────────────────────────

    /** Creates and stores an ExtentTest for the current thread. */
    public static ExtentTest createTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        extentTestThreadLocal.set(test);
        return test;
    }

    /** Returns the ExtentTest for the current thread. */
    public static ExtentTest getTest() {
        return extentTestThreadLocal.get();
    }

    /** Removes the ExtentTest from the current thread's storage. */
    public static void removeTest() {
        extentTestThreadLocal.remove();
    }
}
