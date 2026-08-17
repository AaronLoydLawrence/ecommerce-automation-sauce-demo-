package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.InventoryPage;
import com.automation.pages.LoginPage;
import com.automation.pages.ProductDetailPage;
import com.automation.utils.ConfigReader;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

/**
 * InventoryTests — covers product listing functionality.
 *
 * TC05: Product listing displays 6 items
 * TC06: Sort by price low to high
 * TC07: Sort by name Z-to-A
 * TC08: Product detail page opens correctly
 */
public class InventoryTests extends BaseTest {

    private InventoryPage inventoryPage;

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeEach() {
        inventoryPage = new LoginPage()
                .enterUsername(ConfigReader.get("valid.username"))
                .enterPassword(ConfigReader.get("valid.password"))
                .clickLogin();
    }

    // ──────────────────────────────────────────────────────────────
    // TC05 — Product listing shows 6 items
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 5,
          description = "TC05 - Product listing page should display exactly 6 products")
    public void tc05_inventoryDisplaysSixProducts() {
        step("TC05: Verify inventory displays 6 products");

        int productCount = inventoryPage.getProductCount();
        step("Product count found: " + productCount);

        assertEqual(productCount, 6,
                "Inventory page should display exactly 6 products");

        step("TC05 PASSED ✔ — Correct product count confirmed");
    }

    // ──────────────────────────────────────────────────────────────
    // TC06 — Sort by Price: Low to High
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 6,
          description = "TC06 - Sorting by price low to high should order products ascending")
    public void tc06_sortByPriceLowToHigh() {
        step("TC06: Sort products by price low to high");

        inventoryPage.sortBy("Price (low to high)");
        step("Sort applied: Price (low to high)");

        List<Double> prices = inventoryPage.getAllProductPrices();
        step("Prices after sorting: " + prices);

        for (int i = 0; i < prices.size() - 1; i++) {
            assertTrue(prices.get(i) <= prices.get(i + 1),
                    "Price at index " + i + " (" + prices.get(i) +
                    ") should be <= price at index " + (i + 1) + " (" + prices.get(i + 1) + ")");
        }

        step("TC06 PASSED ✔ — Products are sorted by price ascending");
    }

    // ──────────────────────────────────────────────────────────────
    // TC07 — Sort by Name Z to A
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 7,
          description = "TC07 - Sorting by name Z to A should reverse alphabetical order")
    public void tc07_sortByNameZToA() {
        step("TC07: Sort products by name Z to A");

        inventoryPage.sortBy("Name (Z to A)");
        step("Sort applied: Name (Z to A)");

        List<String> names = inventoryPage.getAllProductNames();
        step("Names after sort: " + names);

        for (int i = 0; i < names.size() - 1; i++) {
            assertTrue(names.get(i).compareToIgnoreCase(names.get(i + 1)) >= 0,
                    "Name '" + names.get(i) + "' should come after '" + names.get(i + 1) +
                    "' in Z-to-A order");
        }

        step("TC07 PASSED ✔ — Products sorted Z to A correctly");
    }

    // ──────────────────────────────────────────────────────────────
    // TC08 — Product detail page
    // ──────────────────────────────────────────────────────────────
    @Test(priority = 8,
          description = "TC08 - Clicking a product name should open its detail page")
    public void tc08_productDetailPageOpens() {
        step("TC08: Open product detail page");

        String expectedName = inventoryPage.getAllProductNames().get(0);
        step("Expected product name: " + expectedName);

        ProductDetailPage detailPage = inventoryPage.openProductByIndex(0);

        step("Verify detail page URL");
        assertTrue(detailPage.isOnProductDetailPage(),
                "Should navigate to product detail page");

        step("Verify product name matches");
        assertEqual(detailPage.getProductName(), expectedName,
                "Product detail name should match inventory listing name");

        step("Verify Add to Cart button is displayed");
        assertTrue(detailPage.isAddToCartButtonDisplayed(),
                "Add to Cart button should be visible on detail page");

        step("Verify product price is not empty");
        assertFalse(detailPage.getProductPrice().isEmpty(),
                "Product price should not be empty");

        step("TC08 PASSED ✔ — Product detail page verified");
    }
}
