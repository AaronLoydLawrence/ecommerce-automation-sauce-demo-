package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.InventoryPage;
import com.automation.pages.LoginPage;
import com.automation.utils.ConfigReader;
import org.testng.annotations.Test;

/**
 * LoginTests — covers all login-related test cases.
 *
 * TC01: Valid login navigates to inventory page
 * TC02: Login with invalid credentials shows error
 * TC03: Login with locked-out user shows specific error
 * TC04: Logout redirects to login page
 */
public class LoginTests extends BaseTest {

    // ──────────────────────────────────────────────────────────────
    // TC01 — Positive: Valid credentials → Inventory page
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 1,
          description = "TC01 - Valid credentials should redirect user to the inventory page")
    public void tc01_validLoginNavigatesToInventoryPage() {
        step("TC01: Login with valid credentials");

        String username = ConfigReader.get("valid.username");
        String password = ConfigReader.get("valid.password");

        step("Navigate to login page and enter valid credentials: " + username);
        LoginPage loginPage = new LoginPage();
        InventoryPage inventoryPage = loginPage
                .enterUsername(username)
                .enterPassword(password)
                .clickLogin();

        step("Verify user is redirected to inventory page");
        assertTrue(inventoryPage.isOnInventoryPage(),
                "User should be on inventory page after valid login");

        step("Verify page title is 'Products'");
        assertEqual(inventoryPage.getPageTitle(), "Products",
                "Inventory page title should be 'Products'");

        step("TC01 PASSED ✔ — Valid login successful");
    }

    // ──────────────────────────────────────────────────────────────
    // TC02 — Negative: Invalid credentials → error message
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 2,
          description = "TC02 - Invalid credentials should display an error message")
    public void tc02_invalidLoginShowsError() {
        step("TC02: Login with invalid credentials");

        String invalidUser = ConfigReader.get("invalid.username");
        String invalidPass = ConfigReader.get("invalid.password");

        step("Enter invalid credentials: " + invalidUser);
        LoginPage loginPage = new LoginPage();
        loginPage.enterUsername(invalidUser)
                 .enterPassword(invalidPass)
                 .clickLoginExpectingFailure();

        step("Verify error message is displayed");
        assertTrue(loginPage.isErrorDisplayed(),
                "Error message should be visible for invalid credentials");

        step("Verify error message text");
        assertContains(loginPage.getErrorMessage(),
                "Username and password do not match",
                "Error should mention username/password mismatch");

        step("Verify user remains on login page");
        assertTrue(loginPage.isOnLoginPage(),
                "User should remain on login page after failed login");

        step("TC02 PASSED ✔ — Invalid login correctly rejected");
    }

    // ──────────────────────────────────────────────────────────────
    // TC03 — Negative: Locked-out user → specific error
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 3,
          description = "TC03 - Locked-out user should see a locked-out error message")
    public void tc03_lockedOutUserShowsError() {
        step("TC03: Login with locked-out user credentials");

        String lockedUser = ConfigReader.get("locked.username");
        String lockedPass = ConfigReader.get("locked.password");

        LoginPage loginPage = new LoginPage();
        loginPage.enterUsername(lockedUser)
                 .enterPassword(lockedPass)
                 .clickLoginExpectingFailure();

        step("Verify locked-out error message");
        assertTrue(loginPage.isErrorDisplayed(),
                "Error message should display for locked-out user");

        assertContains(loginPage.getErrorMessage(),
                "locked out",
                "Error should indicate account is locked out");

        step("TC03 PASSED ✔ — Locked-out user correctly blocked");
    }

    // ──────────────────────────────────────────────────────────────
    // TC04 — Positive: Logout returns to login page
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 4,
          description = "TC04 - Clicking logout should redirect the user back to the login page")
    public void tc04_logoutRedirectsToLoginPage() {
        step("TC04: Logout flow");

        step("Login with valid credentials first");
        InventoryPage inventoryPage = new LoginPage()
                .enterUsername(ConfigReader.get("valid.username"))
                .enterPassword(ConfigReader.get("valid.password"))
                .clickLogin();

        assertTrue(inventoryPage.isOnInventoryPage(), "User should be logged in");

        step("Click logout via hamburger menu");
        LoginPage loginPage = inventoryPage.logout();

        step("Verify redirection to login page");
        assertTrue(loginPage.isLoginLogoDisplayed(),
                "Login logo should be visible after logout");

        assertTrue(loginPage.isOnLoginPage(),
                "User should be redirected to login page after logout");

        step("TC04 PASSED ✔ — Logout successful");
    }
}
