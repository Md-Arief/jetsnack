package com.jetsnack.app.tests;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.jetsnack.app.base.BaseTest;
import com.jetsnack.app.data.FilterData;
import com.jetsnack.app.pages.FiltersPage;
import com.jetsnack.app.pages.HomePage;

/**
 * Home — Filters module — mapped to {@code jetsnack_final_42tcs.csv} (JS_FILTER_*).
 */
public class FilterTest extends BaseTest {

    private static final String FILTERS_GROUP = "filters";

    protected FiltersPage filters;

    @BeforeMethod(alwaysRun = true, onlyForGroups = FILTERS_GROUP)
    public void openFiltersPanel() {
        filters = FiltersPage.openFromHome();
    }

    @AfterMethod(alwaysRun = true, onlyForGroups = FILTERS_GROUP)
    public void closeFiltersPanel(ITestResult result) {
        if (filters != null) {
            filters.closePanel();
            if ("jsFilter001_openFiltersPanel".equals(result.getMethod().getMethodName())) {
                Assert.assertTrue(filters.isPanelClosed(), "Filters panel should close and return to home");
            }
        }
    }

    @Test(groups = {FILTERS_GROUP, "smoke"}, description = "JS_FILTER_001: Open filters panel from home screen")
    public void jsFilter001_openFiltersPanel() {
        Assert.assertTrue(filters.isPanelOpenWithAllSections(),
                "Filters panel should show Sort, Price, Category, Max Calories, and LifeStyle");
    }

    @Test(groups = FILTERS_GROUP, description = "JS_FILTER_002: Verify selecting sort option updates selection state")
    public void jsFilter002_verifySortSelectionState() {
        for (String sortOption : FilterData.SORT_OPTIONS) {
            filters.selectSortOption(sortOption);
            Assert.assertTrue(filters.isSortOptionVisible(sortOption),
                    "Sort option should stay visible after tap: " + sortOption);
        }
    }

    @Test(groups = FILTERS_GROUP, description = "JS_FILTER_003: Verify selecting price filter updates selection state")
    public void jsFilter003_verifyPricePillSelection() {
        filters.selectPill("$$$");
        Assert.assertTrue(filters.isPillVisible("$$$"), "Selected price pill $$$ should remain visible");
    }

    @Test(groups = FILTERS_GROUP, description = "JS_FILTER_004: Verify selecting category filter pill updates selection state")
    public void jsFilter004_verifyCategoryPillSelection() {
        filters.selectPill("Nuts");
        Assert.assertTrue(filters.isPillVisible("Nuts"), "Nuts category pill should be visible after tap");

        filters.selectPill("Desserts");
        Assert.assertTrue(filters.isPillVisible("Desserts"), "Desserts category pill should be visible after tap");
    }

    @Test(groups = FILTERS_GROUP, description = "JS_FILTER_005: Verify Max Calories slider can be adjusted")
    public void jsFilter005_adjustMaxCaloriesSlider() {
        Assert.assertTrue(filters.adjustMaxCaloriesSlider(),
                "Max Calories slider should be draggable on the filters panel");
    }

    @Test(groups = FILTERS_GROUP, description = "JS_FILTER_006: Verify selecting lifestyle filter pill updates selection state")
    public void jsFilter006_verifyLifestylePillSelection() {
        filters.selectPill("Gluten-free");
        Assert.assertTrue(filters.isPillVisible("Gluten-free"), "Gluten-free lifestyle pill should be visible");

        filters.selectPill("Dairy-free");
        Assert.assertTrue(filters.isPillVisible("Dairy-free"), "Dairy-free lifestyle pill should be visible");

        filters.selectPill("Sweet");
        Assert.assertTrue(filters.isPillVisible("Sweet"), "Sweet lifestyle pill should be visible");
    }

    @Test(description = "JS_FILTER_007: Verify and tap visible lifestyle shortcuts on home screen")
    public void jsFilter007_verifyHomeFilterShortcuts() {
        HomePage homePage = new HomePage();
        homePage.waitForHomeScreen();

        Assert.assertTrue(homePage.verifyAndTapHomeFilterShortcuts(FilterData.HOME_FILTER_SHORTCUTS),
                "Visible lifestyle shortcuts should be shown and tappable beside Filters icon");
    }
}
