package com.automation.utils;

import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtil — takes a screenshot using the current thread's WebDriver
 * and saves it under test-output/screenshots/.
 *
 * Returns the absolute file path so it can be embedded in ExtentReports.
 */
public class ScreenshotUtil {

    private static final Logger log = LogManager.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR = "test-output/screenshots/";

    private ScreenshotUtil() {}

    /**
     * Captures a screenshot and returns the absolute path to the saved file.
     *
     * @param testName used as part of the file name
     * @return absolute path to the screenshot file, or empty string on failure
     */
    public static String capture(String testName) {
        try {
            TakesScreenshot ts = (TakesScreenshot) DriverManager.getDriver();
            File source = ts.getScreenshotAs(OutputType.FILE);

            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String sanitised = testName.replaceAll("[^a-zA-Z0-9_]", "_");
            String destPath  = SCREENSHOT_DIR + sanitised + "_" + timestamp + ".png";

            File destination = new File(destPath);
            FileUtils.copyFile(source, destination);

            log.info("Screenshot saved: {}", destination.getAbsolutePath());
            return destination.getAbsolutePath();

        } catch (IOException e) {
            log.error("Failed to capture screenshot for test: {}", testName, e);
            return "";
        }
    }
}
