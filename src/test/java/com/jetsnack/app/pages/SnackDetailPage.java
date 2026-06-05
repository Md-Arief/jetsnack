package com.jetsnack.app.pages;

import org.openqa.selenium.By;

import com.jetsnack.app.data.SnackDetailData;
import com.jetsnack.app.driver.DriverManager;
import com.jetsnack.app.report.ReportLog;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

/**
 * JetSnack snack detail screen.
 */
public class SnackDetailPage extends BasePage {

    private static final By SEE_MORE = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"SEE MORE\")");
    private static final By ADD_TO_CART = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").instance(1)");
    private static final By INCREASE_QTY = AppiumBy.accessibilityId("Increase");
    private static final By DECREASE_QTY = AppiumBy.accessibilityId("Decrease");
    /** Snack hero image on detail (Compose renders as {@code android.view.View}). */
    private static final By SNACK_IMAGE = AppiumBy.className("android.view.View");

    public SnackDetailPage() {
        this(DriverManager.getDriver());
    }

    public SnackDetailPage(AndroidDriver driver) {
        super(driver);
    }

    public SnackDetailPage waitForDetailScreen(String snackName) {
        waitForVisible(textLocator(snackName));
        ReportLog.info("Snack detail screen open for \"" + snackName + "\"");
        return this;
    }

    public boolean isDetailScreenOpenForSnack(String snackName) {
        boolean nameVisible = isDisplayed(textLocator(snackName));
        scrollToSeeMoreIfNeeded();
        boolean seeMoreOrCart = isDisplayed(SEE_MORE) || isDisplayed(ADD_TO_CART);
        boolean open = nameVisible && seeMoreOrCart;
        ReportLog.check("Snack detail open for \"" + snackName + "\"", open);
        return open;
    }

    public boolean isSeeMoreDisplayed() {
        scrollToSeeMoreIfNeeded();
        boolean visible = isDisplayed(SEE_MORE);
        ReportLog.check("SEE MORE on detail screen", visible);
        return visible;
    }

    public boolean isSnackNameDisplayed(String snackName) {
        boolean visible = isDisplayed(textLocator(snackName));
        ReportLog.check("Snack name: " + snackName, visible);
        return visible;
    }

    public boolean isTaglineDisplayed(String tagline) {
        boolean visible = isDisplayed(textLocator(tagline));
        ReportLog.check("Snack tagline: " + tagline, visible);
        return visible;
    }

    public boolean isPriceDisplayed(String price) {
        boolean visible = isDisplayed(textLocator(price));
        if (!visible && price.contains("₹")) {
            String amount = price.replace("₹", "").trim();
            visible = isDisplayed(textContainsLocator("₹"))
                    && isDisplayed(textContainsLocator(amount));
        }
        ReportLog.check("Snack price: " + price, visible);
        return visible;
    }

    public boolean isSnackImageDisplayed() {
        boolean visible = isDisplayed(SNACK_IMAGE);
        ReportLog.check("Snack image (android.view.View) on detail screen", visible);
        return visible;
    }

    public boolean isSnackInformationDisplayed(String snackName, String tagline, String price) {
        return isSnackNameDisplayed(snackName)
                && isTaglineDisplayed(tagline)
                && isPriceDisplayed(price)
                && isSnackImageDisplayed();
    }

    public boolean isQuantityDisplayed(String expectedCount) {
        scrollToQtySection();
        boolean visible = isDisplayed(textLocator(expectedCount));
        ReportLog.check("Quantity value: " + expectedCount, visible);
        return visible;
    }

    public SnackDetailPage tapIncreaseQuantity() {
        scrollToQtySection();
        click(INCREASE_QTY);
        ReportLog.info("Tapped Increase quantity");
        return this;
    }

    public SnackDetailPage tapDecreaseQuantity() {
        scrollToQtySection();
        click(DECREASE_QTY);
        ReportLog.info("Tapped Decrease quantity");
        return this;
    }

    public boolean canAdjustQuantity() {
        scrollToQtySection();
        if (!isQuantityDisplayed("1")) {
            return false;
        }
        tapIncreaseQuantity();
        if (!isQuantityDisplayed("2")) {
            ReportLog.check("Quantity increased to 2", false);
            return false;
        }
        tapDecreaseQuantity();
        boolean backToOne = isQuantityDisplayed("1");
        ReportLog.check("Quantity decreased back to 1", backToOne);
        return backToOne;
    }

    public boolean isAddToCartVisible() {
        scrollToQtySection();
        boolean visible = isDisplayed(ADD_TO_CART);
        ReportLog.check("ADD TO CART button visible", visible);
        return visible;
    }

    public boolean isAddToCartAccessible() {
        scrollToQtySection();
        try {
            waitForVisible(ADD_TO_CART);
            boolean enabled = driver.findElement(ADD_TO_CART).isEnabled();
            ReportLog.check("ADD TO CART button enabled", enabled);
            return enabled;
        } catch (Exception e) {
            ReportLog.check("ADD TO CART button enabled", false);
            return false;
        }
    }

    public SnackDetailPage tapAddToCart() {
        scrollToQtySection();
        click(ADD_TO_CART);
        ReportLog.info("Tapped ADD TO CART button");
        return this;
    }

    /**
     * After tap, confirms the button responds but the app performs no add/navigation
     * (Add to Cart onClick is not implemented in the sample build).
     */
    public boolean verifyAddToCartTapHasNoAppAction(String snackName) {
        ReportLog.info("Verifying post-tap state: no cart add and no screen change expected in this build");

        boolean stillOnDetail = isDisplayed(textLocator(snackName));
        ReportLog.check("Remains on snack detail screen (\"" + snackName + "\")", stillOnDetail);

        scrollToQtySection();
        boolean qtyStillOne = isDisplayed(textLocator("1"));
        ReportLog.check("Quantity unchanged at 1 after ADD TO CART tap", qtyStillOne);

        boolean buttonStillVisible = isDisplayed(ADD_TO_CART);
        ReportLog.check("ADD TO CART button still visible after tap", buttonStillVisible);

        ReportLog.info("KNOWN LIMITATION: ADD TO CART tap does not add items or navigate — documented no-action behavior");
        return stillOnDetail && qtyStillOne && buttonStillVisible;
    }

    /** Visible, enabled, tappable; tap produces no cart/navigation side effect (expected for this build). */
    public boolean isAddToCartTappableWithNoSideEffect(String snackName) {
        if (!isAddToCartVisible() || !isAddToCartAccessible()) {
            return false;
        }
        tapAddToCart();
        return verifyAddToCartTapHasNoAppAction(snackName);
    }

    private void scrollToSeeMoreIfNeeded() {
        try {
            scrollToTextContains("SEE MORE");
        } catch (RuntimeException e) {
            log.debug("SEE MORE not scrolled into view: {}", e.getMessage());
        }
    }

    private void scrollToQtySection() {
        scrollToTextContains("Qty");
    }

    /** Opens Cupcake from home and lands on detail (common precondition). */
    public static SnackDetailPage openDefaultSnackFromHome() {
        HomePage homePage = new HomePage();
        homePage.waitForHomeScreen();
        homePage.openSnackByName(SnackDetailData.DEFAULT_SNACK);
        SnackDetailPage detailPage = new SnackDetailPage();
        detailPage.waitForDetailScreen(SnackDetailData.DEFAULT_SNACK);
        return detailPage;
    }
}
