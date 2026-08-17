package com.automation.base;

import com.automation.utils.DriverManager;
import com.automation.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;

/**
 * BasePage — superclass for every Page Object.
 *
 * Responsibilities:
 *  • Initialises PageFactory (so @FindBy annotations work)
 *  • Exposes a protected WebDriver reference
 *  • Provides reusable element-interaction helpers
 */
public abstract class BasePage {

    protected WebDriver driver;
    protected final Logger log = LogManager.getLogger(this.getClass());

    public BasePage() {
        this.driver = DriverManager.getDriver();
        PageFactory.initElements(driver, this);
        log.debug("PageFactory initialised for: {}", this.getClass().getSimpleName());
    }

    // ──────────────────────────────────────────────────────────────
    //  Interaction helpers
    // ──────────────────────────────────────────────────────────────

    /** Clicks an element after waiting for it to be clickable. */
    protected void click(WebElement element) {
        WaitUtils.waitForClickability(driver, element).click();
        log.debug("Clicked element: {}", element);
    }

    /** Clears a field and types text. */
    protected void type(WebElement element, String text) {
        WaitUtils.waitForVisibility(driver, element);
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into element: {}", text, element);
    }

    /** Returns trimmed inner text of an element. */
    protected String getText(WebElement element) {
        WaitUtils.waitForVisibility(driver, element);
        return element.getText().trim();
    }

    /** Checks whether an element is displayed (without throwing). */
    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Scrolls the given element into view using JavaScript. */
    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", element);
    }

    /** Performs a JS click — useful when normal click is intercepted. */
    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        log.debug("JS-clicked element: {}", element);
    }

    /** Hovers over an element using Actions API. */
    protected void hover(WebElement element) {
        new Actions(driver).moveToElement(element).perform();
        log.debug("Hovered over element: {}", element);
    }

    /** Returns the current page URL. */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Returns the current page title. */
    public String getPageTitle() {
        return driver.getTitle();
    }
}
