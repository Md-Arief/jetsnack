package com.jetsnack.app.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.jetsnack.app.base.BaseTest;
import com.jetsnack.app.data.SnackDetailData;
import com.jetsnack.app.pages.SnackDetailPage;

/**
 * Snack Detail module — mapped to {@code jetsnack_final_42tcs.csv} (JS_DETAIL_*).
 */
public class SnackDetailTest extends BaseTest {

    protected SnackDetailPage detailPage;

    @BeforeMethod(alwaysRun = true)
    public void openDefaultSnackDetail() {
        detailPage = SnackDetailPage.openDefaultSnackFromHome();
    }

    @Test(groups = "smoke", description = "JS_DETAIL_001: Open snack detail page from home screen")
    public void jsDetail001_openSnackDetailFromHome() {
        Assert.assertTrue(
                detailPage.isDetailScreenOpenForSnack(SnackDetailData.DEFAULT_SNACK),
                "Snack detail page should open for the selected snack");
    }

    @Test(description = "JS_DETAIL_002: Verify snack detail screen displays snack information")
    public void jsDetail002_verifySnackInformationOnDetail() {
        Assert.assertTrue(
                detailPage.isSnackInformationDisplayed(
                        SnackDetailData.DEFAULT_SNACK,
                        SnackDetailData.DEFAULT_TAGLINE,
                        SnackDetailData.DEFAULT_PRICE),
                "Snack name, tagline, price, and image should be displayed");
    }

    @Test(description = "JS_DETAIL_006: Verify quantity can be increased and decreased on detail page")
    public void jsDetail006_verifyQuantityIncreaseAndDecrease() {
        Assert.assertTrue(detailPage.canAdjustQuantity(),
                "Quantity should increase to 2 and decrease back to 1");
    }

    @Test(description = "JS_DETAIL_007: Verify Add to Cart button is visible, tappable, and has no action in this build")
    public void jsDetail007_verifyAddToCartButton() {
        Assert.assertTrue(
                detailPage.isAddToCartTappableWithNoSideEffect(SnackDetailData.DEFAULT_SNACK),
                "ADD TO CART should be tappable; no cart add or navigation is expected in this build");
    }
}
