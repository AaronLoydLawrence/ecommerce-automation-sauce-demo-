package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CartPage — Page Object for /cart.html.
 */
public class CartPage extends BasePage {

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(css = ".cart_item")
    private List<WebElement> cartItems;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> cartItemNames;

    @FindBy(css = ".inventory_item_price")
    private List<WebElement> cartItemPrices;

    @FindBy(css = ".cart_quantity")
    private List<WebElement> cartItemQuantities;

    @FindBy(css = ".btn_secondary.cart_button")
    private List<WebElement> removeButtons;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    @FindBy(id = "continue-shopping")
    private WebElement continueShoppingButton;

    // ──────────────────────────────────────────────────────────────
    //  Actions
    // ──────────────────────────────────────────────────────────────

    public CheckoutPage proceedToCheckout() {
        click(checkoutButton);
        log.info("Clicked Checkout button");
        return new CheckoutPage();
    }

    public InventoryPage continueShopping() {
        click(continueShoppingButton);
        log.info("Clicked Continue Shopping");
        return new InventoryPage();
    }

    /** Removes the cart item at the given 0-based index. */
    public CartPage removeItemByIndex(int index) {
        if (index >= removeButtons.size()) {
            throw new IndexOutOfBoundsException("Remove button index out of range: " + index);
        }
        click(removeButtons.get(index));
        log.info("Removed cart item at index: {}", index);
        return this;
    }

    /** Removes a cart item by product name. */
    public CartPage removeItemByName(String productName) {
        for (int i = 0; i < cartItemNames.size(); i++) {
            if (cartItemNames.get(i).getText().equals(productName)) {
                click(removeButtons.get(i));
                log.info("Removed product '{}' from cart", productName);
                return this;
            }
        }
        throw new RuntimeException("Product not found in cart: " + productName);
    }

    // ──────────────────────────────────────────────────────────────
    //  Getters / assertions
    // ──────────────────────────────────────────────────────────────

    public int getCartItemCount() {
        return cartItems.size();
    }

    public boolean isCartEmpty() {
        return cartItems.isEmpty();
    }

    public List<String> getCartItemNames() {
        return cartItemNames.stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public List<Double> getCartItemPrices() {
        return cartItemPrices.stream()
                .map(e -> Double.parseDouble(e.getText().replace("$", "")))
                .collect(Collectors.toList());
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public boolean isOnCartPage() {
        return getCurrentUrl().contains("/cart.html");
    }

    public boolean isProductInCart(String productName) {
        return getCartItemNames().contains(productName);
    }
}
