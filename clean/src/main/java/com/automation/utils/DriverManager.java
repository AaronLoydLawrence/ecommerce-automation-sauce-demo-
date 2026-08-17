package com.automation.utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;

/**
 * DriverManager — thread-safe WebDriver factory using ThreadLocal.
 *
 * Supports Chrome, Firefox, and Edge.
 * Reads browser type and headless flag from config.properties.
 *
 * Lifecycle:
 *   DriverManager.initDriver()  ← called in @BeforeMethod
 *   DriverManager.getDriver()   ← used everywhere in tests / pages
 *   DriverManager.quitDriver()  ← called in @AfterMethod
 */
public class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);

    // ThreadLocal ensures each parallel thread has its own WebDriver instance
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {}

    // ──────────────────────────────────────────────────────────────
    //  Public API
    // ──────────────────────────────────────────────────────────────

    /** Initialises a new WebDriver instance for the current thread. */
    public static void initDriver() {
        String browser  = ConfigReader.get("browser").toLowerCase();
        boolean headless = ConfigReader.getBoolean("headless");

        log.info("Initialising browser: {} | headless: {}", browser, headless);

        WebDriver driver;
        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions ffOptions = new FirefoxOptions();
                if (headless) ffOptions.addArguments("--headless");
                driver = new FirefoxDriver(ffOptions);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless");
                driver = new EdgeDriver(edgeOptions);
                break;

            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--no-sandbox");
                    chromeOptions.addArguments("--disable-dev-shm-usage");
                }
                chromeOptions.addArguments("--start-maximized");
                chromeOptions.addArguments("--disable-notifications");
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        // Apply global waits
        int implicitWait  = ConfigReader.getInt("implicit.wait");
        int pageLoadTimeout = ConfigReader.getInt("page.load.timeout");
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        driver.manage().window().maximize();

        driverThreadLocal.set(driver);
        log.info("WebDriver initialised successfully: {}", driver.getClass().getSimpleName());
    }

    /** Returns the WebDriver instance for the current thread. */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException(
                "WebDriver not initialised. Call DriverManager.initDriver() first.");
        }
        return driver;
    }

    /** Quits the WebDriver and removes it from ThreadLocal. */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            log.info("Quitting WebDriver...");
            driver.quit();
            driverThreadLocal.remove();
        }
    }
}
