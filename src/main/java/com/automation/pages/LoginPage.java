package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage — Page Object for https://www.saucedemo.com (login screen).
 *
 * Locators use @FindBy; interaction is handled by BasePage helpers.
 */
public class LoginPage extends BasePage {

    // ──────────────────────────────────────────────────────────────
    //  Locators
    // ──────────────────────────────────────────────────────────────

    @FindBy(id = "user-name")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    @FindBy(css = ".login_logo")
    private WebElement loginLogo;

    @FindBy(css = ".bot_column")
    private WebElement loginBotImage;

    // ──────────────────────────────────────────────────────────────
    //  Actions
    // ──────────────────────────────────────────────────────────────

    /** Navigates to the login page. */
    public LoginPage open() {
        String url = com.automation.utils.ConfigReader.get("url");
        driver.get(url);
        log.info("Navigated to: {}", url);
        return this;
    }

    /** Enters the username. */
    public LoginPage enterUsername(String username) {
        type(usernameField, username);
        log.info("Entered username: {}", username);
        return this;
    }

    /** Enters the password. */
    public LoginPage enterPassword(String password) {
        type(passwordField, password);
        log.info("Entered password: [HIDDEN]");
        return this;
    }

    /** Clicks the Login button and returns the InventoryPage. */
    public InventoryPage clickLogin() {
        click(loginButton);
        log.info("Clicked login button");
        return new InventoryPage();
    }

    /** Clicks the Login button when expecting it to fail. */
    public LoginPage clickLoginExpectingFailure() {
        click(loginButton);
        log.info("Clicked login button (expecting failure)");
        return this;
    }

    /**
     * Convenience method — full happy-path login.
     */
    public InventoryPage login(String username, String password) {
        return open()
                .enterUsername(username)
                .enterPassword(password)
                .clickLogin();
    }

    // ──────────────────────────────────────────────────────────────
    //  Getters / assertions
    // ──────────────────────────────────────────────────────────────

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);
    }

    public boolean isLoginLogoDisplayed() {
        return isDisplayed(loginLogo);
    }

    public boolean isOnLoginPage() {
        return getCurrentUrl().equals(com.automation.utils.ConfigReader.get("url") + "/")
                || getCurrentUrl().equals(com.automation.utils.ConfigReader.get("url"));
    }
}
