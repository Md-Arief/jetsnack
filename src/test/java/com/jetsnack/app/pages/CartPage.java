package com.jetsnack.app.pages;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import com.jetsnack.app.data.CartData;
import com.jetsnack.app.driver.DriverManager;
import com.jetsnack.app.report.ReportLog;
import com.jetsnack.app.utils.WaitUtils;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

/**
 * JetSnack My Cart tab ({@code Cart.kt}).
 */
public class CartPage extends BasePage {

    private static final By INCREASE_QTY = AppiumBy.androidUIAutomator(
            "new UiSelector().description(\"Increase\").instance(0)");
    private static final By DECREASE_QTY = AppiumBy.androidUIAutomator(
            "new UiSelector().description(\"Decrease\").instance(0)");
    private static final By REMOVE_ITEM_BUTTON = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").instance(0)");
    private static final By SHIPPING_AMOUNT = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"" + CartData.SHIPPING_AMOUNT + "\")");
    private static final By CHECKOUT = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"" + CartData.CHECKOUT_BUTTON + "\")");

    public CartPage() {
        this(DriverManager.getDriver());
    }

    public CartPage(AndroidDriver driver) {
        super(driver);
    }

    public static CartPage openFromHome() {
        HomePage homePage = new HomePage();
        homePage.waitForHomeScreen();
        homePage.openCartTab();
        return new CartPage().waitForCartScreen();
    }

    public CartPage waitForCartScreen() {
        waitForVisible(textContainsLocator(CartData.ORDER_HEADER_FRAGMENT));
        ReportLog.info("My Cart screen loaded");
        return this;
    }

    public boolean isCartScreenOpen() {
        boolean orderHeader = isDisplayed(textContainsLocator(CartData.ORDER_HEADER_FRAGMENT));
        ReportLog.check("Cart order header visible", orderHeader);
        boolean myCartNav = isDisplayed(AppiumBy.androidUIAutomator(
                "new UiSelector().description(\"MY CART\")"));
        ReportLog.check("MY CART visible in bottom navigation", myCartNav);
        return orderHeader && myCartNav;
    }

    public boolean arePreloadedItemsDisplayed() {
        boolean allSnacks = true;
        for (String snack : CartData.PRELOADED_SNACKS) {
            scrollToTextContains(snack);
            boolean nameVisible = isDisplayed(textLocator(snack));
            ReportLog.check("Cart item name: " + snack, nameVisible);
            allSnacks = allSnacks && nameVisible;
        }
        boolean qtyLabel = isDisplayed(textLocator(CartData.QTY_LABEL));
        ReportLog.check("Quantity label (Qty) on cart item", qtyLabel);
        boolean increase = isDisplayed(INCREASE_QTY);
        boolean decrease = isDisplayed(DECREASE_QTY);
        boolean removeBtn = isDisplayed(REMOVE_ITEM_BUTTON);
        ReportLog.check("Increase control on first cart line", increase);
        ReportLog.check("Decrease control on first cart line", decrease);
        ReportLog.check("Remove item button on cart line", removeBtn);
        return allSnacks && qtyLabel && increase && decrease && removeBtn;
    }

    public boolean areInitialQuantitiesDisplayed() {
        boolean allQty = true;
        for (String snack : CartData.PRELOADED_SNACKS) {
            scrollToTextContains(snack);
            String qty = CartData.INITIAL_QUANTITIES.get(snack);
            int visibleCount = countVisibleExactText(qty);
            boolean qtyOk = visibleCount == 1;
            ReportLog.check(snack + " quantity: " + qty, qtyOk);
            allQty = allQty && qtyOk;
        }
        return allQty;
    }

    public boolean isCartStructureComplete() {
        scrollToTextContains(CartData.SUMMARY_HEADER);
        boolean summary = isDisplayed(textLocator(CartData.SUMMARY_HEADER));
        ReportLog.check("Summary section visible", summary);
        boolean subtotal = isDisplayed(textLocator(CartData.SUBTOTAL_LABEL));
        ReportLog.check("Subtotal label visible", subtotal);
        return arePreloadedItemsDisplayed() && areInitialQuantitiesDisplayed() && summary && subtotal;
    }

    /**
     * Gingerbread qty 2 → Increase (line 0). Only Gingerbread has qty 2 on the preloaded cart,
     * so success = no visible {@code "2"} after tap. Stops after first success (no extra taps).
     * Retries up to 6 times only when the sample app randomly ignores a +/- tap.
     */
    public boolean incrementGingerbreadQuantity() {
        scrollToTextContains(CartData.PRIMARY_CART_ITEM);

        int twosBefore = countVisibleExactText(CartData.GINGERBREAD_QTY_DEFAULT);
        boolean baselineOk = twosBefore == 1;
        ReportLog.check("Exactly one qty 2 on cart before increment (Gingerbread)", baselineOk);
        if (!baselineOk) {
            return false;
        }

        for (int attempt = 0; attempt < 6; attempt++) {
            tapCartControl(INCREASE_QTY);

            int twosAfter = waitForExactTextCount(CartData.GINGERBREAD_QTY_DEFAULT, 0, Duration.ofSeconds(3));
            ReportLog.info("After Increase attempt " + (attempt + 1) + ": visible qty-2 count=" + twosAfter);

            if (twosAfter == 0) {
                ReportLog.check("Gingerbread quantity increased (qty 2 no longer on cart)", true);
                return true;
            }
        }
        ReportLog.check("Gingerbread quantity increased (qty 2 no longer on cart)", false);
        return false;
    }

    /**
     * Gingerbread qty 2 → Decrease (line 0). Same cart-wide qty-2 count as increment.
     */
    public boolean decrementGingerbreadQuantity() {
        scrollToTextContains(CartData.PRIMARY_CART_ITEM);

        int twosBefore = countVisibleExactText(CartData.GINGERBREAD_QTY_DEFAULT);
        boolean baselineOk = twosBefore == 1;
        ReportLog.check("Exactly one qty 2 on cart before decrement (Gingerbread)", baselineOk);
        if (!baselineOk) {
            return false;
        }

        for (int attempt = 0; attempt < 6; attempt++) {
            tapCartControl(DECREASE_QTY);

            int twosAfter = waitForExactTextCount(CartData.GINGERBREAD_QTY_DEFAULT, 0, Duration.ofSeconds(3));
            ReportLog.info("After Decrease attempt " + (attempt + 1) + ": visible qty-2 count=" + twosAfter);

            if (twosAfter == 0) {
                ReportLog.check("Gingerbread quantity decreased (qty 2 no longer on cart)", true);
                return true;
            }
        }
        ReportLog.check("Gingerbread quantity decreased (qty 2 no longer on cart)", false);
        return false;
    }

    private void tapCartControl(By locator) {
        scrollToTextContains(CartData.PRIMARY_CART_ITEM);
        try {
            waitForVisible(locator, Duration.ofSeconds(5));
            WebElement control = driver.findElement(locator);
            try {
                control.click();
            } catch (Exception clickFailed) {
                log.debug("Click failed, tapping center of control: {}", clickFailed.getMessage());
                tapElementCenter(control);
            }
        } catch (Exception e) {
            log.debug("tapCartControl failed for {}: {}", locator, e.getMessage());
            throw e;
        }
    }

    private void tapElementCenter(WebElement element) {
        var rect = element.getRect();
        int x = rect.getX() + rect.getWidth() / 2;
        int y = rect.getY() + rect.getHeight() / 2;
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence tap = new Sequence(finger, 1);
        tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(tap));
    }

    public boolean didOrderSummaryChangeAfterItemRemoved() {
        scrollToTextContains(CartData.SUMMARY_HEADER);
        String subtotalBefore = readSubtotalAmount();
        String totalBefore = readTotalAmount();
        boolean shippingBefore = isShippingAmountVisible();

        scrollToTextContains(CartData.PRIMARY_CART_ITEM);
        click(REMOVE_ITEM_BUTTON);
        ReportLog.info("Tapped remove item (Button instance 0) for summary check");

        boolean removed = !isDisplayed(textLocator(CartData.PRIMARY_CART_ITEM));
        ReportLog.check("Gingerbread removed from cart", removed);

        scrollToTextContains(CartData.SUMMARY_HEADER);
        String subtotalAfter = readSubtotalAmount();
        String totalAfter = readTotalAmount();
        boolean shippingAfter = isShippingAmountVisible();

        boolean subtotalChanged = subtotalBefore != null && subtotalAfter != null
                && !subtotalBefore.equals(subtotalAfter);
        boolean totalChanged = totalBefore != null && totalAfter != null
                && !totalBefore.equals(totalAfter);
        boolean shippingUnchanged = shippingBefore && shippingAfter;

        ReportLog.check("Subtotal updated after item removed", subtotalChanged);
        ReportLog.check("Total updated after item removed", totalChanged);
        ReportLog.check("Shipping unchanged after item removed", shippingUnchanged);

        return removed && subtotalChanged && totalChanged && shippingUnchanged;
    }

    public boolean isShippingAmountVisible() {
        scrollToTextContains(CartData.SHIPPING_LABEL);
        boolean visible = isDisplayed(SHIPPING_AMOUNT);
        ReportLog.check("Shipping amount " + CartData.SHIPPING_AMOUNT + " visible", visible);
        return visible;
    }

    /** Counts every on-screen node whose text exactly matches (avoids {@code instance(0)} false positives). */
    private int countVisibleExactText(String exactText) {
        List<WebElement> nodes = driver.findElements(textLocator(exactText));
        int count = 0;
        for (WebElement node : nodes) {
            try {
                if (node.isDisplayed()) {
                    count++;
                }
            } catch (Exception ignored) {
                // stale or detached
            }
        }
        return count;
    }

    private int waitForExactTextCount(String exactText, int expectedCount, Duration timeout) {
        try {
            Integer count = WaitUtils.createWait(driver, timeout).until(d -> {
                int current = countVisibleExactText(exactText);
                return current == expectedCount ? current : null;
            });
            return count;
        } catch (TimeoutException e) {
            return countVisibleExactText(exactText);
        }
    }

    public String readSubtotalAmount() {
        return summaryAmounts()[0];
    }

    public String readShippingAmount() {
        scrollToTextContains(CartData.SHIPPING_LABEL);
        if (isDisplayed(SHIPPING_AMOUNT)) {
            return CartData.SHIPPING_AMOUNT;
        }
        return null;
    }

    public String readTotalAmount() {
        return summaryAmounts()[2];
    }

    /**
     * Summary block is last on cart: subtotal, shipping, total (JetSnack fixed shipping 369).
     * Uses last 3 visible ₹ amounts so item-line prices are not mistaken for shipping.
     */
    private String[] summaryAmounts() {
        scrollToTextContains(CartData.SUMMARY_HEADER);
        List<String> amounts = visibleRupeeAmounts();
        if (amounts.size() < 3) {
            log.debug("Fewer than 3 summary prices visible: {}", amounts);
            return new String[] {null, null, null};
        }
        int n = amounts.size();
        return new String[] {amounts.get(n - 3), amounts.get(n - 2), amounts.get(n - 1)};
    }

    private List<String> visibleRupeeAmounts() {
        List<WebElement> prices = driver.findElements(AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"₹\")"));
        List<String> amounts = new ArrayList<>();
        for (WebElement price : prices) {
            try {
                if (price.isDisplayed()) {
                    String text = price.getText();
                    if (text != null && !text.isBlank()) {
                        amounts.add(text);
                    }
                }
            } catch (Exception ignored) {
                // try next
            }
        }
        return amounts;
    }

    public boolean isCheckoutVisibleAndEnabled() {
        scrollToTextContains(CartData.SUMMARY_HEADER);
        boolean visible = isDisplayed(CHECKOUT);
        ReportLog.check("Checkout button visible", visible);
        if (!visible) {
            return false;
        }
        try {
            boolean enabled = driver.findElement(CHECKOUT).isEnabled();
            ReportLog.check("Checkout button enabled", enabled);
            return enabled;
        } catch (Exception e) {
            ReportLog.check("Checkout button enabled", false);
            return false;
        }
    }

    /** Checkout {@code onClick} is not implemented in the sample build (same as snack detail Add to Cart). */
    public boolean tapCheckoutWithNoNavigationExpected() {
        scrollToTextContains(CartData.SUMMARY_HEADER);
        click(CHECKOUT);
        ReportLog.info("Tapped Checkout button");

        boolean stillOnCart = isDisplayed(textContainsLocator(CartData.ORDER_HEADER_FRAGMENT));
        ReportLog.check("Cart screen still open after Checkout tap", stillOnCart);
        boolean checkoutStillVisible = isDisplayed(CHECKOUT);
        ReportLog.check("Checkout button still visible after tap", checkoutStillVisible);

        ReportLog.info("KNOWN LIMITATION: Checkout does not navigate — documented no-action behavior");
        return stillOnCart && checkoutStillVisible;
    }
}
