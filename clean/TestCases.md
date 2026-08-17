# Test Cases Document
## E-Commerce Automation Framework — Sauce Demo

| Field | Value |
|---|---|
| **Application Under Test** | Sauce Demo (https://www.saucedemo.com) |
| **Document Version** | 1.0 |
| **Prepared By** | QA Automation Team |
| **Test Framework** | Selenium 4 + TestNG + ExtentReports |
| **Total Test Cases** | 18 (15 minimum + 3 bonus E2E) |

---

## Module 1 — Login

### TC01 — Valid Login Navigates to Inventory Page
| Field | Detail |
|---|---|
| **Test ID** | TC01 |
| **Module** | Authentication |
| **Type** | Positive |
| **Priority** | High |
| **Pre-condition** | Application is open at base URL |
| **Test Steps** | 1. Enter valid username `standard_user` <br> 2. Enter valid password `secret_sauce` <br> 3. Click the **LOGIN** button |
| **Expected Result** | User is redirected to `/inventory.html`; page title is **"Products"** |
| **Assertions** | `isOnInventoryPage() == true` · `getPageTitle() == "Products"` |

---

### TC02 — Invalid Credentials Show Error Message
| Field | Detail |
|---|---|
| **Test ID** | TC02 |
| **Module** | Authentication |
| **Type** | Negative |
| **Priority** | High |
| **Pre-condition** | Application is open at base URL |
| **Test Steps** | 1. Enter username `invalid_user` <br> 2. Enter password `wrong_password` <br> 3. Click **LOGIN** |
| **Expected Result** | Error banner appears: *"Epic sadface: Username and password do not match..."*; URL remains on login page |
| **Assertions** | `isErrorDisplayed() == true` · error text contains *"Username and password do not match"* · `isOnLoginPage() == true` |

---

### TC03 — Locked-Out User Shows Specific Error
| Field | Detail |
|---|---|
| **Test ID** | TC03 |
| **Module** | Authentication |
| **Type** | Negative |
| **Priority** | High |
| **Pre-condition** | Application is open at base URL |
| **Test Steps** | 1. Enter username `locked_out_user` <br> 2. Enter password `secret_sauce` <br> 3. Click **LOGIN** |
| **Expected Result** | Error banner: *"Epic sadface: Sorry, this user has been locked out."* |
| **Assertions** | `isErrorDisplayed() == true` · error text contains *"locked out"* |

---

### TC04 — Logout Redirects to Login Page
| Field | Detail |
|---|---|
| **Test ID** | TC04 |
| **Module** | Authentication |
| **Type** | Positive |
| **Priority** | Medium |
| **Pre-condition** | User is logged in |
| **Test Steps** | 1. Click the ☰ hamburger menu <br> 2. Click **Logout** |
| **Expected Result** | User is redirected to the login page; login logo is visible |
| **Assertions** | `isLoginLogoDisplayed() == true` · `isOnLoginPage() == true` |

---

## Module 2 — Product Inventory

### TC05 — Inventory Displays Six Products
| Field | Detail |
|---|---|
| **Test ID** | TC05 |
| **Module** | Inventory |
| **Type** | Positive / Validation |
| **Priority** | High |
| **Pre-condition** | User is logged in |
| **Test Steps** | 1. Observe the product grid on `/inventory.html` |
| **Expected Result** | Exactly 6 product cards are visible |
| **Assertions** | `getProductCount() == 6` |

---

### TC06 — Sort by Price Low to High
| Field | Detail |
|---|---|
| **Test ID** | TC06 |
| **Module** | Inventory |
| **Type** | Positive |
| **Priority** | Medium |
| **Pre-condition** | User is on inventory page |
| **Test Steps** | 1. Select **"Price (low to high)"** from the sort dropdown |
| **Expected Result** | Products are ordered with the cheapest item first; each price ≤ the next |
| **Assertions** | For every adjacent pair: `price[i] <= price[i+1]` |

---

### TC07 — Sort by Name Z to A
| Field | Detail |
|---|---|
| **Test ID** | TC07 |
| **Module** | Inventory |
| **Type** | Positive |
| **Priority** | Medium |
| **Pre-condition** | User is on inventory page |
| **Test Steps** | 1. Select **"Name (Z to A)"** from the sort dropdown |
| **Expected Result** | Products are listed in reverse alphabetical order |
| **Assertions** | For every adjacent pair: `name[i].compareToIgnoreCase(name[i+1]) >= 0` |

---

### TC08 — Product Detail Page Opens Correctly
| Field | Detail |
|---|---|
| **Test ID** | TC08 |
| **Module** | Inventory / Product Detail |
| **Type** | Positive |
| **Priority** | High |
| **Pre-condition** | User is on inventory page |
| **Test Steps** | 1. Click the first product name |
| **Expected Result** | Product detail page opens; name matches inventory; **Add to Cart** button is visible; price is non-empty |
| **Assertions** | `isOnProductDetailPage() == true` · `getProductName() == expectedName` · `isAddToCartButtonDisplayed() == true` · `getProductPrice() != ""` |

---

## Module 3 — Shopping Cart

### TC09 — Add Single Product Updates Cart Badge
| Field | Detail |
|---|---|
| **Test ID** | TC09 |
| **Module** | Cart |
| **Type** | Positive |
| **Priority** | High |
| **Pre-condition** | User is on inventory page; cart is empty |
| **Test Steps** | 1. Verify no badge is shown <br> 2. Click **Add to Cart** on the first product |
| **Expected Result** | Cart badge appears and shows **"1"** |
| **Assertions** | `isCartBadgeVisible() == false` (before) · `isCartBadgeVisible() == true` (after) · `getCartBadgeCount() == "1"` |

---

### TC10 — Add Multiple Products Appear in Cart
| Field | Detail |
|---|---|
| **Test ID** | TC10 |
| **Module** | Cart |
| **Type** | Positive |
| **Priority** | High |
| **Pre-condition** | User is on inventory page |
| **Test Steps** | 1. Add products at index 0, 1, and 2 <br> 2. Navigate to cart |
| **Expected Result** | Cart contains exactly 3 items; badge shows **"3"**; all product names are present |
| **Assertions** | `getCartBadgeCount() == "3"` · `getCartItemCount() == 3` · `isProductInCart(product1/2/3) == true` |

---

### TC11 — Remove Product from Cart
| Field | Detail |
|---|---|
| **Test ID** | TC11 |
| **Module** | Cart |
| **Type** | Positive |
| **Priority** | High |
| **Pre-condition** | User has 2 items in cart |
| **Test Steps** | 1. Navigate to cart <br> 2. Click **Remove** on the first item |
| **Expected Result** | Item is removed; cart shows 1 item |
| **Assertions** | `getCartItemCount() == 2` (before) · `getCartItemCount() == 1` (after) |

---

### TC12 — Cart Persists After Navigating Back
| Field | Detail |
|---|---|
| **Test ID** | TC12 |
| **Module** | Cart |
| **Type** | Positive |
| **Priority** | Medium |
| **Pre-condition** | User is on inventory page |
| **Test Steps** | 1. Add one product <br> 2. Go to cart <br> 3. Click **Continue Shopping** |
| **Expected Result** | Badge still shows "1" on returning to inventory |
| **Assertions** | `getCartBadgeCount() == "1"` (after returning) · `isOnInventoryPage() == true` |

---

## Module 4 — Checkout

### TC13 — Empty Checkout Fields Show Validation Error
| Field | Detail |
|---|---|
| **Test ID** | TC13 |
| **Module** | Checkout |
| **Type** | Negative / Validation |
| **Priority** | High |
| **Pre-condition** | User has item in cart and is on `/checkout-step-one.html` |
| **Test Steps** | 1. Click **Continue** without filling any field |
| **Expected Result** | Validation error: *"Error: First Name is required"* |
| **Assertions** | `isErrorDisplayed() == true` · error text contains *"First Name"* |

---

### TC14 — Valid Checkout Info Advances to Overview
| Field | Detail |
|---|---|
| **Test ID** | TC14 |
| **Module** | Checkout |
| **Type** | Positive |
| **Priority** | High |
| **Pre-condition** | User is on checkout step 1 |
| **Test Steps** | 1. Enter First Name: `John` <br> 2. Enter Last Name: `Doe` <br> 3. Enter Zip: `10001` <br> 4. Click **Continue** |
| **Expected Result** | Page advances to `/checkout-step-two.html`; title is *"Checkout: Overview"*; at least 1 order item shown |
| **Assertions** | `isOnStepTwo() == true` · `getPageTitle() == "Checkout: Overview"` · `getOrderItemCount() >= 1` |

---

### TC15 — Order Total is Positive and Order Completes
| Field | Detail |
|---|---|
| **Test ID** | TC15 |
| **Module** | Checkout |
| **Type** | Positive / Validation |
| **Priority** | High |
| **Pre-condition** | User is on checkout step 2 |
| **Test Steps** | 1. Read the displayed total <br> 2. Click **Finish** |
| **Expected Result** | Total > $0.00; confirmation page shows *"Thank you for your order!"* |
| **Assertions** | `getTotalAmount() > 0` · `isOnConfirmationPage() == true` · confirmation header contains *"Thank you"* |

---

## Module 5 — End-to-End Flows

### TC16 — Full Purchase Journey (Login → Add → Checkout → Confirm)
| Field | Detail |
|---|---|
| **Test ID** | TC16 |
| **Module** | E2E |
| **Type** | End-to-End / Positive |
| **Priority** | Critical |
| **Pre-condition** | Application is open at base URL |
| **Test Steps** | 1. Login <br> 2. Add first product <br> 3. Go to cart <br> 4. Fill checkout info <br> 5. Review order <br> 6. Click Finish |
| **Expected Result** | Order confirmation page displays *"Thank you"* message |
| **Assertions** | Each intermediate page URL checked · `isOnConfirmationPage() == true` · header contains *"Thank you"* |

---

### TC17 — Add from Product Detail Page → Complete Checkout
| Field | Detail |
|---|---|
| **Test ID** | TC17 |
| **Module** | E2E |
| **Type** | End-to-End / Positive |
| **Priority** | High |
| **Pre-condition** | Application is open at base URL |
| **Test Steps** | 1. Login <br> 2. Open first product detail page <br> 3. Add to cart from detail page <br> 4. Navigate to cart <br> 5. Complete checkout |
| **Expected Result** | Remove button appears on detail page after adding; order completes successfully |
| **Assertions** | `isRemoveButtonDisplayed() == true` · `isProductInCart(name) == true` · `isOnConfirmationPage() == true` |

---

### TC18 — Sort High-to-Low → Add Most Expensive → Verify Price → Checkout
| Field | Detail |
|---|---|
| **Test ID** | TC18 |
| **Module** | E2E |
| **Type** | End-to-End / Positive / Validation |
| **Priority** | High |
| **Pre-condition** | Application is open at base URL |
| **Test Steps** | 1. Login <br> 2. Sort by *Price (high to low)* <br> 3. Verify sort order <br> 4. Add first (most expensive) product <br> 5. Verify price in cart <br> 6. Complete checkout <br> 7. Verify total > product price (includes tax) |
| **Expected Result** | Prices are descending; cart price matches; total includes tax; order completes |
| **Assertions** | Descending price check · `cartPrice == highestPrice` · `total > highestPrice` · confirmation page reached |

---

## Test Coverage Summary

| Module | Total TCs | Positive | Negative | E2E |
|---|:---:|:---:|:---:|:---:|
| Authentication | 4 | 2 | 2 | — |
| Inventory | 4 | 4 | — | — |
| Cart | 4 | 4 | — | — |
| Checkout | 3 | 2 | 1 | — |
| End-to-End | 3 | — | — | 3 |
| **Total** | **18** | **12** | **3** | **3** |
