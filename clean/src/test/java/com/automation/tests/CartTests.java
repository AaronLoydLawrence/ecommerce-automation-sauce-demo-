package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.CartPage;
import com.automation.pages.InventoryPage;
import com.automation.pages.LoginPage;
import com.automation.utils.ConfigReader;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CartTests — covers shopping cart functionality.
 *
 * TC09:  Add a single product to cart — cart badge updates
 * TC10:  Add multiple products to cart — all appear in cart
 * TC11:  Remove a product from the cart
 * TC12:  Cart persists after navigating back to inventory
 */
public class CartTests extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEach() {
        inventoryPage = new LoginPage()
                .enterUsername(ConfigReader.get("valid.username"))
                .enterPassword(ConfigReader.get("valid.password"))
                .clickLogin();
    }

    // ──────────────────────────────────────────────────────────────
    // TC09 — Add single product → badge shows "1"
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 9,
          description = "TC09 - Adding a product should update the cart badge to 1")
    public void tc09_addSingleProductUpdatesCartBadge() {
        step("TC09: Add one product and verify cart badge");

        step("Verify cart badge is NOT visible before adding any item");
        assertFalse(inventoryPage.isCartBadgeVisible(),
                "Cart badge should not be visible when cart is empty");

        step("Add first product to cart");
        inventoryPage.addFirstProductToCart();

        step("Verify cart badge shows '1'");
        assertTrue(inventoryPage.isCartBadgeVisible(),
                "Cart badge should be visible after adding a product");
        assertEqual(inventoryPage.getCartBadgeCount(), "1",
                "Cart badge should show count of 1");

        step("TC09 PASSED ✔ — Cart badge updated correctly");
    }

    // ──────────────────────────────────────────────────────────────
    // TC10 — Add multiple products → all appear in cart
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 10,
          description = "TC10 - Adding multiple products should show all of them in the cart")
    public void tc10_addMultipleProductsAppearInCart() {
        step("TC10: Add three products and verify cart contents");

        String product1 = inventoryPage.getAllProductNames().get(0);
        String product2 = inventoryPage.getAllProductNames().get(1);
        String product3 = inventoryPage.getAllProductNames().get(2);

        step("Adding: " + product1 + ", " + product2 + ", " + product3);

        inventoryPage
                .addProductToCartByIndex(0)
                .addProductToCartByIndex(1)
                .addProductToCartByIndex(2);

        step("Verify cart badge shows 3");
        assertEqual(inventoryPage.getCartBadgeCount(), "3",
                "Cart badge should show count of 3");

        step("Navigate to cart page");
        CartPage cartPage = inventoryPage.goToCart();

        step("Verify cart page is displayed");
        assertTrue(cartPage.isOnCartPage(), "Should be on the cart page");

        step("Verify item count in cart");
        assertEqual(cartPage.getCartItemCount(), 3,
                "Cart should contain exactly 3 items");

        step("Verify each product name is present");
        assertTrue(cartPage.isProductInCart(product1),
                "Product '" + product1 + "' should be in cart");
        assertTrue(cartPage.isProductInCart(product2),
                "Product '" + product2 + "' should be in cart");
        assertTrue(cartPage.isProductInCart(product3),
                "Product '" + product3 + "' should be in cart");

        step("TC10 PASSED ✔ — All products present in cart");
    }

    // ──────────────────────────────────────────────────────────────
    // TC11 — Remove product from cart
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 11,
          description = "TC11 - Removing a product from the cart should decrease the item count")
    public void tc11_removeProductFromCart() {
        step("TC11: Add two products then remove one");

        inventoryPage.addProductToCartByIndex(0);
        inventoryPage.addProductToCartByIndex(1);

        step("Navigate to cart — verify 2 items");
        CartPage cartPage = inventoryPage.goToCart();
        assertEqual(cartPage.getCartItemCount(), 2,
                "Cart should have 2 items before removal");

        step("Remove first item");
        cartPage.removeItemByIndex(0);

        step("Verify only 1 item remains");
        assertEqual(cartPage.getCartItemCount(), 1,
                "Cart should have 1 item after removing one");

        step("TC11 PASSED ✔ — Product removed from cart correctly");
    }

    // ──────────────────────────────────────────────────────────────
    // TC12 — Cart persists after returning to inventory
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 12,
          description = "TC12 - Cart contents should persist when navigating back to inventory")
    public void tc12_cartPersistsAfterNavigatingBack() {
        step("TC12: Verify cart persistence across navigation");

        step("Add product to cart");
        inventoryPage.addFirstProductToCart();
        assertEqual(inventoryPage.getCartBadgeCount(), "1",
                "Badge should show 1 after adding product");

        step("Navigate to cart");
        CartPage cartPage = inventoryPage.goToCart();
        assertEqual(cartPage.getCartItemCount(), 1, "Cart should have 1 item");

        step("Click Continue Shopping to go back to inventory");
        InventoryPage backOnInventory = cartPage.continueShopping();

        step("Verify badge still shows 1");
        assertTrue(backOnInventory.isOnInventoryPage(),
                "Should be back on the inventory page");
        assertEqual(backOnInventory.getCartBadgeCount(), "1",
                "Cart badge should still show 1 after navigating back");

        step("TC12 PASSED ✔ — Cart persists after navigation");
    }
}
