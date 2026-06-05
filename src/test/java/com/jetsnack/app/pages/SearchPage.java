package com.jetsnack.app.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import com.jetsnack.app.data.SearchData;
import com.jetsnack.app.driver.DriverManager;
import com.jetsnack.app.report.ReportLog;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

/**
 * JetSnack Search tab ({@code Search.kt}).
 */
public class SearchPage extends BasePage {

    private static final By CATEGORIES_TITLE = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"Categories\")");
    private static final By SEARCH_BAR = AppiumBy.xpath("//android.widget.EditText/android.view.View");
    private static final By SEARCH_INPUT = AppiumBy.className("android.widget.EditText");
    private static final By BACK_FROM_SEARCH = AppiumBy.accessibilityId("Back");
    private static final By EMPTY_STATE_IMAGE = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.view.View\").instance(9)");
    private static final By NO_MATCHES_TEXT = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"" + escapeUiAutomator(SearchData.NO_RESULTS_MESSAGE) + "\")");
    private static final By NO_MATCHES_SUGGESTED_TEXT = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"" + escapeUiAutomator(SearchData.NO_RESULTS_SUGGESTED_TEXT) + "\")");

    public SearchPage() {
        this(DriverManager.getDriver());
    }

    public SearchPage(AndroidDriver driver) {
        super(driver);
    }

    public static SearchPage openFromHome() {
        HomePage homePage = new HomePage();
        homePage.waitForHomeScreen();
        homePage.openSearchTab();
        return new SearchPage().waitForSearchScreen();
    }

    public SearchPage waitForSearchScreen() {
        waitForVisible(CATEGORIES_TITLE);
        ReportLog.info("Search tab loaded");
        return this;
    }

    public boolean isSearchTabOpen() {
        boolean categories = isDisplayed(CATEGORIES_TITLE);
        ReportLog.check("Categories title visible on Search tab", categories);
        return categories;
    }

    public boolean isLandingCategoriesAndLifestylesVisible() {
        scrollToTextContains(SearchData.CATEGORIES_HEADER);
        boolean categoriesHeader = isDisplayed(textLocator(SearchData.CATEGORIES_HEADER));
        ReportLog.check("Categories section header", categoriesHeader);

        boolean allCategories = categoriesHeader;
        for (String category : SearchData.CATEGORY_TILES) {
            scrollToTextContains(category);
            boolean visible = isDisplayed(textLocator(category));
            ReportLog.check("Category tile: " + category, visible);
            allCategories = allCategories && visible;
        }

        scrollToTextContains(SearchData.LIFESTYLES_HEADER);
        boolean lifestylesHeader = isDisplayed(textLocator(SearchData.LIFESTYLES_HEADER));
        ReportLog.check("Lifestyles section header", lifestylesHeader);

        boolean allLifestyles = lifestylesHeader;
        for (String lifestyle : SearchData.LIFESTYLE_TILES) {
            scrollToTextContains(lifestyle);
            boolean visible = isDisplayed(textLocator(lifestyle));
            ReportLog.check("Lifestyle tile: " + lifestyle, visible);
            allLifestyles = allLifestyles && visible;
        }
        return allCategories && allLifestyles;
    }

    public SearchPage tapSearchBar() {
        click(SEARCH_BAR);
        ReportLog.info("Tapped search bar");
        return this;
    }

    public boolean isSearchInputActiveWithSuggestions() {
        boolean backVisible = isDisplayed(BACK_FROM_SEARCH);
        ReportLog.check("Back control visible (search input active)", backVisible);

        boolean recentHeader = isDisplayed(textLocator(SearchData.RECENT_SEARCHES_HEADER));
        boolean popularHeader = isDisplayed(textLocator(SearchData.POPULAR_SEARCHES_HEADER));
        ReportLog.check("Recent searches section header", recentHeader);
        ReportLog.check("Popular searches section header", popularHeader);

        return backVisible && recentHeader && popularHeader;
    }

    public boolean areRecentSearchTermsVisible() {
        tapSearchBar();
        scrollToTextContains(SearchData.RECENT_SEARCHES_HEADER);
        boolean header = isDisplayed(textLocator(SearchData.RECENT_SEARCHES_HEADER));
        ReportLog.check("Recent searches section header", header);

        boolean allTerms = header;
        for (String term : SearchData.RECENT_SEARCH_TERMS) {
            boolean visible = isDisplayed(textLocator(term));
            ReportLog.check("Recent search term: " + term, visible);
            allTerms = allTerms && visible;
        }
        return allTerms;
    }

    public boolean arePopularSearchTermsVisible() {
        tapSearchBar();
        scrollToTextContains(SearchData.POPULAR_SEARCHES_HEADER);
        boolean header = isDisplayed(textLocator(SearchData.POPULAR_SEARCHES_HEADER));
        ReportLog.check("Popular searches section header", header);

        boolean allTerms = header;
        for (String term : SearchData.POPULAR_SEARCH_TERMS) {
            boolean visible = isDisplayed(textLocator(term));
            ReportLog.check("Popular search term: " + term, visible);
            allTerms = allTerms && visible;
        }
        return allTerms;
    }

    public SearchPage searchFor(String query) {
        tapSearchBar();
        typeSearchQuery(query);
        return this;
    }

    public SearchPage typeSearchQuery(String query) {
        WebElement input = waitForVisible(SEARCH_INPUT, Duration.ofSeconds(10));
        input.clear();
        input.sendKeys(query);
        ReportLog.info("Typed search query: " + query);
        return this;
    }

    public boolean areSearchResultsDisplayedForValidTerm() {
        searchFor(SearchData.VALID_SEARCH_TERM);
        waitForVisible(textLocator(SearchData.VALID_SEARCH_RESULT_SNACK), Duration.ofSeconds(10));

        boolean name = isDisplayed(textLocator(SearchData.VALID_SEARCH_RESULT_SNACK));
        ReportLog.check("Search result snack name: " + SearchData.VALID_SEARCH_RESULT_SNACK, name);

        boolean tagline = isDisplayed(textLocator(SearchData.VALID_SEARCH_TAGLINE));
        ReportLog.check("Search result tagline visible", tagline);

        boolean price = isDisplayed(textContainsLocator(SearchData.VALID_SEARCH_PRICE));
        ReportLog.check("Search result price: " + SearchData.VALID_SEARCH_PRICE, price);

        return name && tagline && price;
    }

    public boolean isSearchResultCountCorrect() {
        searchFor(SearchData.VALID_SEARCH_TERM);
        waitForVisible(textLocator(SearchData.VALID_SEARCH_COUNT_LABEL), Duration.ofSeconds(10));

        boolean countLabel = isDisplayed(textLocator(SearchData.VALID_SEARCH_COUNT_LABEL));
        ReportLog.check("Search result count: " + SearchData.VALID_SEARCH_COUNT_LABEL, countLabel);
        return countLabel;
    }

    public boolean openSearchResultAndVerifyDetail() {
        searchFor(SearchData.VALID_SEARCH_TERM);
        waitForVisible(textLocator(SearchData.VALID_SEARCH_RESULT_SNACK), Duration.ofSeconds(10));
        click(textLocator(SearchData.VALID_SEARCH_RESULT_SNACK));
        ReportLog.info("Tapped search result: " + SearchData.VALID_SEARCH_RESULT_SNACK);

        SnackDetailPage detailPage = new SnackDetailPage();
        detailPage.waitForDetailScreen(SearchData.VALID_SEARCH_RESULT_SNACK);
        return detailPage.isSnackInformationDisplayed(
                SearchData.VALID_SEARCH_RESULT_SNACK,
                SearchData.VALID_SEARCH_TAGLINE,
                SearchData.VALID_SEARCH_PRICE)
                && detailPage.isAddToCartVisible();
    }

    public boolean isNoResultsEmptyStateDisplayed() {
        searchFor(SearchData.NO_RESULTS_TERM);
        dismissKeyboard();

        waitForVisible(NO_MATCHES_TEXT, Duration.ofSeconds(10));

        boolean image = isDisplayed(EMPTY_STATE_IMAGE);
        ReportLog.check("Empty state image (android.view.View instance 9)", image);

        boolean noMatches = isDisplayed(NO_MATCHES_TEXT);
        ReportLog.check("No matches message: " + SearchData.NO_RESULTS_MESSAGE, noMatches);

        boolean suggested = isDisplayed(NO_MATCHES_SUGGESTED_TEXT);
        ReportLog.check("Suggested text: " + SearchData.NO_RESULTS_SUGGESTED_TEXT, suggested);

        return image && noMatches && suggested;
    }

    private void dismissKeyboard() {
        try {
            driver.hideKeyboard();
            ReportLog.info("Keyboard dismissed");
        } catch (Exception e) {
            log.debug("hideKeyboard failed: {}", e.getMessage());
        }
    }

    private static String escapeUiAutomator(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
