package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * CheckoutPage — covers all three checkout steps on Sauce Demo:
 *   Step 1 : /checkout-step-one.html  (customer info)
 *   Step 2 : /checkout-step-two.html  (order overview)
 *   Complete: /checkout-complete.html (confirmation)
 */
public class CheckoutPage extends BasePage {

    // ── Step 1 fields ────────────────────────────────────────────

    @FindBy(id = "first-name")
    private WebElement firstNameField;

    @FindBy(id = "last-name")
    private WebElement lastNameField;

    @FindBy(id = "postal-code")
    private WebElement postalCodeField;

    @FindBy(id = "continue")
    private WebElement continueButton;

    @FindBy(id = "cancel")
    private WebElement cancelButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    // ── Step 2 elements ──────────────────────────────────────────

    @FindBy(css = ".summary_subtotal_label")
    private WebElement subtotalLabel;

    @FindBy(css = ".summary_tax_label")
    private WebElement taxLabel;

    @FindBy(css = ".summary_total_label")
    private WebElement totalLabel;

    @FindBy(id = "finish")
    private WebElement finishButton;

    @FindBy(css = ".cart_item")
    private java.util.List<org.openqa.selenium.WebElement> orderItems;

    // ── Confirmation elements ────────────────────────────────────

    @FindBy(css = ".complete-header")
    private WebElement confirmationHeader;

    @FindBy(css = ".complete-text")
    private WebElement confirmationText;

    @FindBy(id = "back-to-products")
    private WebElement backHomeButton;

    @FindBy(className = "title")
    private WebElement pageTitle;

    // ──────────────────────────────────────────────────────────────
    //  Step 1 Actions
    // ──────────────────────────────────────────────────────────────

    public CheckoutPage enterFirstName(String firstName) {
        type(firstNameField, firstName);
        return this;
    }

    public CheckoutPage enterLastName(String lastName) {
        type(lastNameField, lastName);
        return this;
    }

    public CheckoutPage enterPostalCode(String postalCode) {
        type(postalCodeField, postalCode);
        return this;
    }

    /** Fills all customer info fields at once. */
    public CheckoutPage fillCustomerInfo(String firstName, String lastName, String postalCode) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
        log.info("Filled checkout info: {} {} {}", firstName, lastName, postalCode);
        return this;
    }

    /** Clicks Continue — moves to Step 2 on success. */
    public CheckoutPage clickContinue() {
        click(continueButton);
        log.info("Clicked Continue on checkout step 1");
        return this;
    }

    /** Clicks Cancel — returns to cart. */
    public CartPage clickCancel() {
        click(cancelButton);
        log.info("Cancelled checkout");
        return new CartPage();
    }

    // ──────────────────────────────────────────────────────────────
    //  Step 2 Actions
    // ──────────────────────────────────────────────────────────────

    /** Clicks Finish — completes the order. */
    public CheckoutPage clickFinish() {
        click(finishButton);
        log.info("Clicked Finish — order placed");
        return this;
    }

    // ──────────────────────────────────────────────────────────────
    //  Confirmation Actions
    // ──────────────────────────────────────────────────────────────

    /** Returns to inventory from confirmation page. */
    public InventoryPage clickBackHome() {
        click(backHomeButton);
        log.info("Clicked Back Home from confirmation page");
        return new InventoryPage();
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

    public String getSubtotal() {
        return getText(subtotalLabel);
    }

    public String getTax() {
        return getText(taxLabel);
    }

    public String getTotal() {
        return getText(totalLabel);
    }

    public double getTotalAmount() {
        String raw = getTotal().replace("Total: $", "");
        return Double.parseDouble(raw);
    }

    public int getOrderItemCount() {
        return orderItems.size();
    }

    public String getConfirmationHeader() {
        return getText(confirmationHeader);
    }

    public String getConfirmationText() {
        return getText(confirmationText);
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public boolean isOnStepOne() {
        return getCurrentUrl().contains("checkout-step-one");
    }

    public boolean isOnStepTwo() {
        return getCurrentUrl().contains("checkout-step-two");
    }

    public boolean isOnConfirmationPage() {
        return getCurrentUrl().contains("checkout-complete");
    }
}
