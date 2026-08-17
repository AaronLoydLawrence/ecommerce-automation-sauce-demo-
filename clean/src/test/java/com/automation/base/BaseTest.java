package com.automation.base;

import com.automation.utils.ConfigReader;
import com.automation.utils.DriverManager;
import com.automation.utils.ExtentReportManager;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.lang.reflect.Method;

/**
 * BaseTest — superclass for all test classes.
 *
 * Responsibilities:
 *  • Launches / quits the WebDriver around each @Test
 *  • Navigates to the base URL before every test
 *  • Provides a protected logger and convenience assertion helpers
 *  • Exposes the current ExtentTest via getTest()
 */
public abstract class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    // ──────────────────────────────────────────────────────────────
    //  TestNG hooks
    // ──────────────────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {
        log.info("────────── Setting up: {} ──────────", method.getName());
        DriverManager.initDriver();
        DriverManager.getDriver().get(ConfigReader.get("url"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(Method method) {
        log.info("────────── Tearing down: {} ──────────", method.getName());
        DriverManager.quitDriver();
    }

    // ──────────────────────────────────────────────────────────────
    //  Convenience helpers for tests
    // ──────────────────────────────────────────────────────────────

    /** Returns the ExtentTest for the current thread (created by TestListener). */
    protected ExtentTest getTest() {
        return ExtentReportManager.getTest();
    }

    /** Logs an INFO step into the report and the console. */
    protected void step(String message) {
        log.info(message);
        ExtentTest test = getTest();
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    // ──────────────────────────────────────────────────────────────
    //  Assertion wrappers — log to report before asserting
    // ──────────────────────────────────────────────────────────────

    protected void assertEqual(Object actual, Object expected, String message) {
        step("[ASSERT] " + message + " | Expected: " + expected + " | Actual: " + actual);
        Assert.assertEquals(actual, expected, message);
    }

    protected void assertTrue(boolean condition, String message) {
        step("[ASSERT] " + message + " | Expected: true | Actual: " + condition);
        Assert.assertTrue(condition, message);
    }

    protected void assertFalse(boolean condition, String message) {
        step("[ASSERT] " + message + " | Expected: false | Actual: " + condition);
        Assert.assertFalse(condition, message);
    }

    protected void assertContains(String actual, String expected, String message) {
        step("[ASSERT] " + message + " | Expected to contain: '" + expected
                + "' | Actual: '" + actual + "'");
        Assert.assertTrue(actual.contains(expected), message);
    }

    protected void assertNotNull(Object object, String message) {
        step("[ASSERT] " + message + " | Object is null: " + (object == null));
        Assert.assertNotNull(object, message);
    }
}
