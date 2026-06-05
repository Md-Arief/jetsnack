package com.jetsnack.app.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.jetsnack.app.base.BaseTest;
import com.jetsnack.app.pages.CartPage;

/**
 * My Cart module — mapped to {@code jetsnack_final_42tcs.csv} (JS_CART_*).
 */
public class CartTest extends BaseTest {

    protected CartPage cart;

    @BeforeMethod(alwaysRun = true)
    public void openCartScreen() {
        cart = CartPage.openFromHome();
    }

    @Test(groups = "smoke", description = "JS_CART_001: Navigate to My Cart tab from bottom navigation")
    public void jsCart001_navigateToMyCartTab() {
        Assert.assertTrue(cart.isCartScreenOpen(),
                "My Cart screen should open and MY CART should remain visible in bottom navigation");
    }

    @Test(description = "JS_CART_002: Verify cart screen displays order items correctly")
    public void jsCart002_verifyCartOrderItems() {
        Assert.assertTrue(cart.isCartStructureComplete(),
                "Cart should show preloaded items, quantities, and summary section");
    }

    @Test(description = "JS_CART_003: Verify quantity can be incremented for cart items")
    public void jsCart003_incrementCartItemQuantity() {
        Assert.assertTrue(cart.incrementGingerbreadQuantity(),
                "Gingerbread quantity should increase from 2 to 3 (Increase instance 0)");
    }

    @Test(description = "JS_CART_004: Verify quantity can be decremented for cart items")
    public void jsCart004_decrementCartItemQuantity() {
        Assert.assertTrue(cart.decrementGingerbreadQuantity(),
                "Gingerbread quantity should decrease from 2 to 1 (Decrease instance 0)");
    }

    @Test(description = "JS_CART_005: Verify order summary updates after removing cart item")
    public void jsCart005_verifyOrderSummaryAfterRemove() {
        Assert.assertTrue(cart.didOrderSummaryChangeAfterItemRemoved(),
                "Subtotal and total should update after remove; shipping should stay the same");
    }

    @Test(description = "JS_CART_006: Verify Checkout button is visible and accessible")
    public void jsCart006_verifyCheckoutButton() {
        Assert.assertTrue(cart.isCheckoutVisibleAndEnabled(),
                "Checkout button should be visible and enabled on the cart screen");
    }

    @Test(description = "JS_CART_007: Verify checkout action performs expected navigation or response")
    public void jsCart007_verifyCheckoutAction() {
        Assert.assertTrue(cart.isCheckoutVisibleAndEnabled(), "Checkout should be visible before tap");
        Assert.assertTrue(cart.tapCheckoutWithNoNavigationExpected(),
                "Checkout tap should not crash; sample build keeps user on cart (known limitation)");
    }
}
