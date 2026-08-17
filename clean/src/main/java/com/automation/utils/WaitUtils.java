package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitUtils — centralised explicit-wait helpers.
 *
 * Uses WebDriverWait with the timeout defined in config.properties.
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);
    private static final int TIMEOUT = ConfigReader.getInt("explicit.wait");

    private WaitUtils() {}

    private static WebDriverWait getWait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(TIMEOUT));
    }

    /** Waits until the element is visible. */
    public static WebElement waitForVisibility(WebDriver driver, WebElement element) {
        log.debug("Waiting for element to be visible: {}", element);
        return getWait(driver).until(ExpectedConditions.visibilityOf(element));
    }

    /** Waits until the element located by the locator is visible. */
    public static WebElement waitForVisibility(WebDriver driver, By locator) {
        log.debug("Waiting for element to be visible: {}", locator);
        return getWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Waits until the element is clickable. */
    public static WebElement waitForClickability(WebDriver driver, WebElement element) {
        log.debug("Waiting for element to be clickable: {}", element);
        return getWait(driver).until(ExpectedConditions.elementToBeClickable(element));
    }

    /** Waits until the URL contains the given fragment. */
    public static boolean waitForUrlContains(WebDriver driver, String urlFragment) {
        log.debug("Waiting for URL to contain: {}", urlFragment);
        return getWait(driver).until(ExpectedConditions.urlContains(urlFragment));
    }

    /** Waits until the page title contains the given fragment. */
    public static boolean waitForTitleContains(WebDriver driver, String title) {
        log.debug("Waiting for title to contain: {}", title);
        return getWait(driver).until(ExpectedConditions.titleContains(title));
    }

    /** Waits until the element is invisible / removed. */
    public static boolean waitForInvisibility(WebDriver driver, WebElement element) {
        log.debug("Waiting for element to be invisible: {}", element);
        return getWait(driver).until(ExpectedConditions.invisibilityOf(element));
    }

    /** Waits until an element's text contains the expected string. */
    public static boolean waitForTextInElement(WebDriver driver, WebElement element, String text) {
        log.debug("Waiting for text '{}' in element: {}", text, element);
        return getWait(driver).until(ExpectedConditions.textToBePresentInElement(element, text));
    }
}
