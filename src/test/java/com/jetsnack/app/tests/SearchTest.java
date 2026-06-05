package com.jetsnack.app.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.jetsnack.app.base.BaseTest;
import com.jetsnack.app.pages.SearchPage;

/**
 * Search module — mapped to {@code jetsnack_final_42tcs.csv} (JS_SEARCH_*).
 * JS_SEARCH_010–012 are manual in the CSV (back nav / category & lifestyle tiles).
 */
public class SearchTest extends BaseTest {

    protected SearchPage search;

    @BeforeMethod(alwaysRun = true)
    public void openSearchScreen() {
        search = SearchPage.openFromHome();
    }

    @Test(groups = "smoke", description = "JS_SEARCH_001: Navigate to Search tab from bottom navigation")
    public void jsSearch001_navigateToSearchTab() {
        Assert.assertTrue(search.isSearchTabOpen(),
                "Search screen should show Categories title after tapping Search tab");
    }

    @Test(description = "JS_SEARCH_002: Verify Search tab landing screen displays categories and lifestyles")
    public void jsSearch002_verifySearchLandingContent() {
        Assert.assertTrue(search.isLandingCategoriesAndLifestylesVisible(),
                "Categories and Lifestyles sections with tiles should be visible on search landing");
    }

    @Test(description = "JS_SEARCH_003: Verify tapping search bar opens input with recent and popular searches")
    public void jsSearch003_verifySearchBarOpensSuggestions() {
        search.tapSearchBar();

        Assert.assertTrue(search.isSearchInputActiveWithSuggestions(),
                "Search input should activate and show Recent searches and Popular searches sections");
    }

    @Test(description = "JS_SEARCH_004: Verify recent searches are displayed when search bar is tapped")
    public void jsSearch004_verifyRecentSearches() {
        Assert.assertTrue(search.areRecentSearchTermsVisible(),
                "Recent search terms should be listed under Recent searches");
    }

    @Test(description = "JS_SEARCH_005: Verify popular searches are displayed when search bar is tapped")
    public void jsSearch005_verifyPopularSearches() {
        Assert.assertTrue(search.arePopularSearchTermsVisible(),
                "Popular search terms should be listed under Popular searches");
    }

    @Test(description = "JS_SEARCH_006: Verify typing a valid search term returns relevant results")
    public void jsSearch006_verifyValidSearchResults() {
        Assert.assertTrue(search.areSearchResultsDisplayedForValidTerm(),
                "Search should return matching snack with name, tagline, and price");
    }

    @Test(description = "JS_SEARCH_007: Verify search result count is displayed correctly")
    public void jsSearch007_verifySearchResultCount() {
        Assert.assertTrue(search.isSearchResultCountCorrect(),
                "Result count label should show the number of matching items");
    }

    @Test(description = "JS_SEARCH_008: Verify tapping a search result opens the snack detail page")
    public void jsSearch008_verifySearchResultOpensDetail() {
        Assert.assertTrue(search.openSearchResultAndVerifyDetail(),
                "Tapping a search result should open snack detail with name, price, image, and Add to Cart");
    }

    @Test(description = "JS_SEARCH_009: Verify searching with no matches shows empty state")
    public void jsSearch009_verifyNoResultsEmptyState() {
        Assert.assertTrue(search.isNoResultsEmptyStateDisplayed(),
                "Invalid search should show empty state without crash or result items");
    }
}
