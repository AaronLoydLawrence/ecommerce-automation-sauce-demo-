package com.automation.listeners;

import com.automation.utils.ExtentReportManager;
import com.automation.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestListener — wires TestNG lifecycle events into ExtentReports.
 *
 * Registered in testng.xml so it applies to every test in the suite.
 *
 * Responsibilities:
 *  • Creates an ExtentTest for each test method
 *  • Marks tests PASS / FAIL / SKIP with messages
 *  • Captures a screenshot on failure and embeds it in the report
 *  • Flushes the report after the entire suite finishes
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);
    private static ExtentReports extentReports;

    // ──────────────────────────────────────────────────────────────
    //  Suite-level events
    // ──────────────────────────────────────────────────────────────

    @Override
    public void onStart(ITestContext context) {
        log.info("══════════ Suite started: {} ══════════", context.getName());
        extentReports = ExtentReportManager.createInstance();
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("══════════ Suite finished: {} ══════════", context.getName());
        ExtentReportManager.flushReports();
    }

    // ──────────────────────────────────────────────────────────────
    //  Test-level events
    // ──────────────────────────────────────────────────────────────

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        if (description == null || description.isBlank()) {
            description = testName;
        }
        ExtentTest test = ExtentReportManager.createTest(testName, description);
        test.assignCategory(result.getTestClass().getName()
                .substring(result.getTestClass().getName().lastIndexOf('.') + 1));
        log.info("▶ Test started: {}", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        ExtentReportManager.getTest().log(Status.PASS, "Test PASSED ✔");
        log.info("✔ PASSED: {}", testName);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        ExtentTest test = ExtentReportManager.getTest();

        // Log exception
        test.log(Status.FAIL, "Test FAILED ✘");
        test.log(Status.FAIL, result.getThrowable());

        // Capture and embed screenshot
        String screenshotPath = ScreenshotUtil.capture(testName);
        if (!screenshotPath.isEmpty()) {
            try {
                test.fail(MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
            } catch (Exception e) {
                log.warn("Could not embed screenshot in report: {}", e.getMessage());
            }
        }
        log.error("✘ FAILED: {} | Reason: {}", testName, result.getThrowable().getMessage());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        ExtentReportManager.getTest().log(Status.SKIP, "Test SKIPPED ⚠");
        if (result.getThrowable() != null) {
            ExtentReportManager.getTest().log(Status.SKIP, result.getThrowable());
        }
        log.warn("⚠ SKIPPED: {}", testName);
    }
}
