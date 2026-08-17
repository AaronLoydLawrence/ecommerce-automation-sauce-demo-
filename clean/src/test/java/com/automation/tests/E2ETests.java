package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.*;
import com.automation.utils.ConfigReader;
import org.testng.annotations.Test;

/**
 * E2ETests — full end-to-end flows combining multiple features.
 *
 * TC16: Full purchase journey (login → add product → checkout → confirm)
 * TC17: Add from product detail page → complete checkout
 * TC18: Sort + add highest-price product → verify in cart → checkout
 */
public class E2ETests extends BaseTest {

    // ──────────────────────────────────────────────────────────────
    // TC16 — Full purchase journey
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 16,
          description = "TC16 - Full E2E: Login, add product, complete checkout, confirm order")
    public void tc16_fullPurchaseJourney() {
        step("TC16: Full end-to-end purchase journey");

        // ── Step 1: Login ─────────────────────────────────────────
        step("Step 1 — Login with valid credentials");
        InventoryPage inventoryPage = new LoginPage()
                .enterUsername(ConfigReader.get("valid.username"))
                .enterPassword(ConfigReader.get("valid.password"))
                .clickLogin();
        assertTrue(inventoryPage.isOnInventoryPage(), "Should be on inventory page");

        // ── Step 2: Add product ───────────────────────────────────
        step("Step 2 — Add product to cart");
        String productName = inventoryPage.getAllProductNames().get(0);
        inventoryPage.addFirstProductToCart();
        assertEqual(inventoryPage.getCartBadgeCount(), "1", "Badge should show 1");

        // ── Step 3: Go to cart ────────────────────────────────────
        step("Step 3 — Navigate to cart and verify product");
        CartPage cartPage = inventoryPage.goToCart();
        assertTrue(cartPage.isProductInCart(productName),
                "Product '" + productName + "' should be in cart");

        // ── Step 4: Checkout step 1 ───────────────────────────────
        step("Step 4 — Fill in checkout information");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        assertTrue(checkoutPage.isOnStepOne(), "Should be on checkout step 1");
        checkoutPage.fillCustomerInfo(
                ConfigReader.get("checkout.firstname"),
                ConfigReader.get("checkout.lastname"),
                ConfigReader.get("checkout.zipcode")
        ).clickContinue();

        // ── Step 5: Checkout step 2 ───────────────────────────────
        step("Step 5 — Review order summary");
        assertTrue(checkoutPage.isOnStepTwo(), "Should be on checkout step 2");
        double total = checkoutPage.getTotalAmount();
        assertTrue(total > 0, "Order total should be positive");
        step("Order total confirmed: $" + total);

        // ── Step 6: Place order ───────────────────────────────────
        step("Step 6 — Place order");
        checkoutPage.clickFinish();
        assertTrue(checkoutPage.isOnConfirmationPage(), "Should reach confirmation page");
        assertContains(checkoutPage.getConfirmationHeader(), "Thank you",
                "Should show thank-you confirmation");

        step("TC16 PASSED ✔ — Full purchase journey completed");
    }

    // ──────────────────────────────────────────────────────────────
    // TC17 — Add from detail page → checkout
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 17,
          description = "TC17 - E2E: Open product detail, add to cart from detail, complete checkout")
    public void tc17_addFromDetailPageAndCheckout() {
        step("TC17: Add to cart from product detail page then checkout");

        step("Login");
        InventoryPage inventoryPage = new LoginPage()
                .enterUsername(ConfigReader.get("valid.username"))
                .enterPassword(ConfigReader.get("valid.password"))
                .clickLogin();

        step("Open product detail page (first product)");
        ProductDetailPage detailPage = inventoryPage.openProductByIndex(0);
        assertTrue(detailPage.isOnProductDetailPage(), "Should be on product detail page");

        String productName  = detailPage.getProductName();
        String productPrice = detailPage.getProductPrice();
        step("Product: " + productName + " | Price: " + productPrice);

        step("Add product to cart from detail page");
        detailPage.addToCart();
        assertTrue(detailPage.isRemoveButtonDisplayed(),
                "Remove button should appear after adding product from detail page");

        step("Go to cart");
        CartPage cartPage = detailPage.goToCart();
        assertTrue(cartPage.isProductInCart(productName),
                "Product should appear in cart");

        step("Complete checkout");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage.fillCustomerInfo(
                ConfigReader.get("checkout.firstname"),
                ConfigReader.get("checkout.lastname"),
                ConfigReader.get("checkout.zipcode")
        ).clickContinue().clickFinish();

        assertTrue(checkoutPage.isOnConfirmationPage(),
                "Order should complete successfully");

        step("TC17 PASSED ✔ — Add from detail page + checkout verified");
    }

    // ──────────────────────────────────────────────────────────────
    // TC18 — Sort + most expensive product + checkout
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 18,
          description = "TC18 - E2E: Sort high to low, add most expensive product, verify price, checkout")
    public void tc18_sortHighToLowAddMostExpensiveAndCheckout() {
        step("TC18: Sort high-to-low, add top product, verify cart price, checkout");

        step("Login");
        InventoryPage inventoryPage = new LoginPage()
                .enterUsername(ConfigReader.get("valid.username"))
                .enterPassword(ConfigReader.get("valid.password"))
                .clickLogin();

        step("Sort by Price: High to Low");
        inventoryPage.sortBy("Price (high to low)");

        java.util.List<Double> prices = inventoryPage.getAllProductPrices();
        double highestPrice = prices.get(0);
        String highestPriceProduct = inventoryPage.getAllProductNames().get(0);
        step("Most expensive product: " + highestPriceProduct + " @ $" + highestPrice);

        step("Verify prices are sorted descending");
        for (int i = 0; i < prices.size() - 1; i++) {
            assertTrue(prices.get(i) >= prices.get(i + 1),
                    "Price[" + i + "] should be >= Price[" + (i + 1) + "]");
        }

        step("Add most expensive product to cart");
        inventoryPage.addProductToCartByIndex(0);

        step("Navigate to cart and verify price");
        CartPage cartPage = inventoryPage.goToCart();
        assertTrue(cartPage.isProductInCart(highestPriceProduct),
                "Most expensive product should be in cart");

        java.util.List<Double> cartPrices = cartPage.getCartItemPrices();
        assertEqual(cartPrices.get(0), highestPrice,
                "Cart price should match the most expensive product price");

        step("Complete checkout");
        CheckoutPage checkoutPage = cartPage.proceedToCheckout();
        checkoutPage.fillCustomerInfo(
                ConfigReader.get("checkout.firstname"),
                ConfigReader.get("checkout.lastname"),
                ConfigReader.get("checkout.zipcode")
        ).clickContinue();

        step("Verify total > product price (includes tax)");
        double total = checkoutPage.getTotalAmount();
        assertTrue(total > highestPrice,
                "Total ($" + total + ") should be greater than product price ($" + highestPrice + ")");

        checkoutPage.clickFinish();
        assertTrue(checkoutPage.isOnConfirmationPage(), "Order should complete");

        step("TC18 PASSED ✔ — Sort + most expensive product + checkout verified");
    }
}
