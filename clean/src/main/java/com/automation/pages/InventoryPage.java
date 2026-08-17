package com.automation.pages;

import com.automation.base.BasePage;
import com.automation.utils.WaitUtils;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * InventoryPage — Page Object for /inventory.html (product listing).
 *
 * BUG FIX NOTES:
 *  - Sort dropdown: Sauce Demo uses class="product_sort_container" on the
 *    <select> element. The data-test attribute value uses hyphens
 *    ("product-sort-container"), not underscores, so we use the stable
 *    class selector instead.
 *  - openProductByIndex: added URL wait so the assertion in tests doesn't
 *    run before the browser has finished navigating.
 */
public class InventoryPage extends BasePage {

    // ──────────────────────────────────────────────────────────────
    //  Locators
    // ──────────────────────────────────────────────────────────────

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(className = "inventory_item")
    private List<WebElement> inventoryItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> productNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> productPrices;

    // FIX: use the <select> element's class name — the data-test attribute
    //      on the real Sauce Demo site uses hyphens ("product-sort-container")
    //      which did NOT match our old underscore selector.
    @FindBy(css = "select.product_sort_container")
    private WebElement sortDropdown;

    @FindBy(css = ".shopping_cart_link")
    private WebElement cartIcon;

    @FindBy(css = ".shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement hamburgerMenu;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    @FindBy(id = "reset_sidebar_link")
    private WebElement resetAppStateLink;

    @FindBy(css = ".inventory_item:first-child .btn_inventory")
    private WebElement firstAddToCartButton;

    // ──────────────────────────────────────────────────────────────
    //  Actions
    // ──────────────────────────────────────────────────────────────

    /** Adds the first product to the cart. */
    public InventoryPage addFirstProductToCart() {
        click(firstAddToCartButton);
        log.info("Added first product to cart");
        return this;
    }

    /**
     * Adds the product at position {@code index} (0-based) to the cart.
     */
    public InventoryPage addProductToCartByIndex(int index) {
        List<WebElement> buttons = driver.findElements(
                org.openqa.selenium.By.cssSelector(".btn_inventory"));
        if (index >= buttons.size()) {
            throw new IndexOutOfBoundsException("Product index out of range: " + index);
        }
        click(buttons.get(index));
        log.info("Added product at index {} to cart", index);
        return this;
    }

    /**
     * Adds a product by its exact display name.
     */
    public InventoryPage addProductToCartByName(String productName) {
        for (int i = 0; i < productNames.size(); i++) {
            if (productNames.get(i).getText().equals(productName)) {
                List<WebElement> buttons = driver.findElements(
                        org.openqa.selenium.By.cssSelector(".btn_inventory"));
                click(buttons.get(i));
                log.info("Added product '{}' to cart", productName);
                return this;
            }
        }
        throw new RuntimeException("Product not found: " + productName);
    }

    /** Removes the first product from the listing. */
    public InventoryPage removeFirstProductFromCart() {
        List<WebElement> removeButtons = driver.findElements(
                org.openqa.selenium.By.cssSelector(".btn_secondary.btn_inventory"));
        if (!removeButtons.isEmpty()) {
            click(removeButtons.get(0));
            log.info("Removed first product from cart via inventory page");
        }
        return this;
    }

    /** Opens the product detail page for the product at the given index. */
    public ProductDetailPage openProductByIndex(int index) {
        click(productNames.get(index));
        // FIX: wait for the browser to navigate before returning the page object.
        // Without this wait, isOnProductDetailPage() was reading the inventory
        // URL because the navigation hadn't finished yet.
        WaitUtils.waitForUrlContains(driver, "inventory-item.html");
        log.info("Opened product detail for index: {}", index);
        return new ProductDetailPage();
    }

    /** Sorts products using the sort dropdown. */
    public InventoryPage sortBy(String visibleText) {
        // Wait for the dropdown to be visible before wrapping it in Select
        WaitUtils.waitForVisibility(driver, sortDropdown);
        org.openqa.selenium.support.ui.Select select =
                new org.openqa.selenium.support.ui.Select(sortDropdown);
        select.selectByVisibleText(visibleText);
        log.info("Sort applied: {}", visibleText);
        return this;
    }

    /** Navigates to the cart page. */
    public CartPage goToCart() {
        click(cartIcon);
        log.info("Navigated to cart");
        return new CartPage();
    }

    /** Opens the hamburger / sidebar menu. */
    public InventoryPage openMenu() {
        click(hamburgerMenu);
        log.info("Opened sidebar menu");
        return this;
    }

    /** Logs out and returns to the login page. */
    public LoginPage logout() {
        openMenu();
        click(logoutLink);
        log.info("Logged out");
        return new LoginPage();
    }

    /** Resets app state via sidebar menu. */
    public InventoryPage resetAppState() {
        openMenu();
        click(resetAppStateLink);
        log.info("App state reset");
        return this;
    }

    // ──────────────────────────────────────────────────────────────
    //  Getters / assertions
    // ──────────────────────────────────────────────────────────────

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public int getProductCount() {
        return inventoryItems.size();
    }

    public String getCartBadgeCount() {
        try {
            return getText(cartBadge);
        } catch (Exception e) {
            return "0";
        }
    }

    public boolean isCartBadgeVisible() {
        return isDisplayed(cartBadge);
    }

    public List<String> getAllProductNames() {
        return productNames.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public List<Double> getAllProductPrices() {
        return productPrices.stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .collect(Collectors.toList());
    }

    public boolean isOnInventoryPage() {
        return getCurrentUrl().contains("/inventory.html");
    }
}
