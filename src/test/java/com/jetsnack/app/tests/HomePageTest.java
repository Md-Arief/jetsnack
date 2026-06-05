package com.jetsnack.app.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.jetsnack.app.base.BaseTest;
import com.jetsnack.app.pages.HomePage;

/**
 * Home module — mapped to {@code jetsnack_final_42tcs.csv} (JS_HOME_*).
 */
public class HomePageTest extends BaseTest {

    protected HomePage homePage;

    @BeforeMethod(alwaysRun = true)
    public void openHomeScreen() {
        homePage = new HomePage();
        homePage.waitForHomeScreen();
    }

    @Test(groups = "smoke", description = "JS_HOME_001: Launch app and verify home screen loads successfully")
    public void jsHome001_launchAppAndVerifyHomeScreenLoads() {
        Assert.assertTrue(homePage.isBottomNavigationVisible(),
                "Bottom navigation (HOME, SEARCH, CART, PROFILE) should be visible");
    }

    @Test(description = "JS_HOME_002: Verify default landing on Home tab after app launch")
    public void jsHome002_verifyDefaultHomeTabSelected() {
        Assert.assertTrue(homePage.isHomeTabSelected(),
                "HOME tab should be selected by default after launch");
        Assert.assertTrue(homePage.isAnyHomeCategoryTitleVisible(),
                "A home feed category title should be visible (confirms Home tab content, not only nav)");
    }

    @Test(description = "JS_HOME_003: Verify home screen displays snack categories correctly")
    public void jsHome003_verifyHomeCategoriesDisplayed() {
        Assert.assertTrue(homePage.areAllHomeCategoriesVisible(),
                "All home category headings should be visible when scrolling the feed");
    }

    @Test(description = "JS_HOME_004: Verify snacks are visible under each home category")
    public void jsHome004_verifySnacksVisibleUnderCategories() {
        Assert.assertTrue(homePage.areSnackCardsVisibleUnderAllCategories(),
                "Each category should show a snack that belongs to that section (not Cupcake under Popular/Newly Added)");
    }
}
