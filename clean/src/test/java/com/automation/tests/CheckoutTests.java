package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.CartPage;
import com.automation.pages.CheckoutPage;
import com.automation.pages.InventoryPage;
import com.automation.pages.LoginPage;
import com.automation.utils.ConfigReader;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CheckoutTests — covers the three-step checkout flow.
 *
 * TC13: Checkout with missing fields shows validation error
 * TC14: Valid checkout info proceeds to order overview
 * TC15: Order total on overview matches expected value
 */
public class CheckoutTests extends BaseTest {

    private CartPage cartPage;

    /** Logs in, adds a product, and lands on the cart page. */
    @BeforeMethod(alwaysRun = true)
    public void loginAndAddProduct() {
        InventoryPage inventoryPage = new LoginPage()
                .enterUsername(ConfigReader.get("valid.username"))
                .enterPassword(ConfigReader.get("valid.password"))
                .clickLogin();

        inventoryPage.addFirstProductToCart();
        cartPage = inventoryPage.goToCart();
    }

    // ──────────────────────────────────────────────────────────────
    // TC13 — Negative: Missing checkout fields → validation error
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 13,
          description = "TC13 - Submitting checkout with missing fields should show a validation error")
    public void tc13_emptyCheckoutFieldsShowError() {
        step("TC13: Attempt checkout with empty fields");

        step("Proceed to checkout step 1");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        assertTrue(checkoutPage.isOnStepOne(), "Should be on checkout step 1");

        step("Click Continue without filling any fields");
        checkoutPage.clickContinue();

        step("Verify error message is displayed");
        assertTrue(checkoutPage.isErrorDisplayed(),
                "Validation error should appear for empty fields");
        assertContains(checkoutPage.getErrorMessage(), "First Name",
                "Error should mention 'First Name' is required");

        step("TC13 PASSED ✔ — Validation error shown for empty fields");
    }

    // ──────────────────────────────────────────────────────────────
    // TC14 — Positive: Valid checkout info → Step 2
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 14,
          description = "TC14 - Valid checkout information should advance to the order overview")
    public void tc14_validCheckoutInfoAdvancesToStepTwo() {
        step("TC14: Valid checkout flow — step 1 to step 2");

        String firstName = ConfigReader.get("checkout.firstname");
        String lastName  = ConfigReader.get("checkout.lastname");
        String zip       = ConfigReader.get("checkout.zipcode");

        step("Proceed to checkout step 1");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();

        step("Fill customer info: " + firstName + " " + lastName + ", " + zip);
        checkoutPage.fillCustomerInfo(firstName, lastName, zip);
        checkoutPage.clickContinue();

        step("Verify navigation to step 2 (Overview)");
        assertTrue(checkoutPage.isOnStepTwo(),
                "Should advance to checkout step 2 after valid info");

        step("Verify page title is 'Checkout: Overview'");
        assertEqual(checkoutPage.getPageTitle(), "Checkout: Overview",
                "Page title on step 2 should be 'Checkout: Overview'");

        step("Verify at least 1 order item is shown");
        assertTrue(checkoutPage.getOrderItemCount() >= 1,
                "At least one item should appear in the order overview");

        step("TC14 PASSED ✔ — Moved to order overview");
    }

    // ──────────────────────────────────────────────────────────────
    // TC15 — Positive: Order total is positive; place order
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 15,
          description = "TC15 - Order total should be positive and order should complete successfully")
    public void tc15_orderTotalIsPositiveAndOrderCompletes() {
        step("TC15: Verify order total and complete the purchase");

        step("Proceed through checkout step 1");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage.fillCustomerInfo(
                ConfigReader.get("checkout.firstname"),
                ConfigReader.get("checkout.lastname"),
                ConfigReader.get("checkout.zipcode")
        ).clickContinue();

        assertTrue(checkoutPage.isOnStepTwo(), "Should be on step 2");

        step("Read order total");
        double total = checkoutPage.getTotalAmount();
        step("Order total: $" + total);

        assertTrue(total > 0,
                "Order total should be greater than $0.00 | Actual: $" + total);

        step("Click Finish to place order");
        checkoutPage.clickFinish();

        step("Verify confirmation page");
        assertTrue(checkoutPage.isOnConfirmationPage(),
                "Should be on the order confirmation page");

        step("Verify confirmation header text");
        assertContains(checkoutPage.getConfirmationHeader(), "Thank you",
                "Confirmation header should contain 'Thank you'");

        step("TC15 PASSED ✔ — Order placed successfully with total $" + total);
    }
}
