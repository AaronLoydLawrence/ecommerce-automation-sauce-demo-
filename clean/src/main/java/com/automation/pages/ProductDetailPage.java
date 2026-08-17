package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * ProductDetailPage — Page Object for /inventory-item.html.
 */
public class ProductDetailPage extends BasePage {

    @FindBy(css = ".inventory_details_name")
    private WebElement productName;

    @FindBy(css = ".inventory_details_desc")
    private WebElement productDescription;

    @FindBy(css = ".inventory_details_price")
    private WebElement productPrice;

    @FindBy(css = ".btn_inventory")
    private WebElement addToCartButton;

    @FindBy(css = ".btn_secondary.btn_inventory")
    private WebElement removeFromCartButton;

    @FindBy(id = "back-to-products")
    private WebElement backToProductsButton;

    @FindBy(css = ".shopping_cart_link")
    private WebElement cartIcon;

    // ──────────────────────────────────────────────────────────────
    //  Actions
    // ──────────────────────────────────────────────────────────────

    public ProductDetailPage addToCart() {
        click(addToCartButton);
        log.info("Product '{}' added to cart from detail page", getProductName());
        return this;
    }

    public ProductDetailPage removeFromCart() {
        click(removeFromCartButton);
        log.info("Product removed from cart via detail page");
        return this;
    }

    public InventoryPage goBackToProducts() {
        click(backToProductsButton);
        log.info("Navigated back to inventory");
        return new InventoryPage();
    }

    public CartPage goToCart() {
        click(cartIcon);
        return new CartPage();
    }

    // ──────────────────────────────────────────────────────────────
    //  Getters
    // ──────────────────────────────────────────────────────────────

    public String getProductName() {
        return getText(productName);
    }

    public String getProductDescription() {
        return getText(productDescription);
    }

    public String getProductPrice() {
        return getText(productPrice);
    }

    public boolean isAddToCartButtonDisplayed() {
        return isDisplayed(addToCartButton);
    }

    public boolean isRemoveButtonDisplayed() {
        return isDisplayed(removeFromCartButton);
    }

    public boolean isOnProductDetailPage() {
        return getCurrentUrl().contains("/inventory-item.html");
    }
}
