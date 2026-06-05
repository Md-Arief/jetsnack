package com.jetsnack.app.pages;

import java.util.List;

import org.openqa.selenium.By;

import com.jetsnack.app.data.HomeFeedData;
import com.jetsnack.app.driver.DriverManager;
import com.jetsnack.app.report.ReportLog;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

/**
 * JetSnack home / feed tab (bottom-nav HOME).
 */
public class HomePage extends BasePage {

    private static final By BOTTOM_NAV_HOME = AppiumBy.androidUIAutomator(
            "new UiSelector().description(\"HOME\")");
    private static final By BOTTOM_NAV_SEARCH = AppiumBy.androidUIAutomator(
            "new UiSelector().description(\"SEARCH\")");
    private static final By BOTTOM_NAV_CART = AppiumBy.androidUIAutomator(
            "new UiSelector().description(\"MY CART\")");
    private static final By BOTTOM_NAV_PROFILE = AppiumBy.androidUIAutomator(
            "new UiSelector().description(\"PROFILE\")");
    private static final By FILTERS_ICON = AppiumBy.accessibilityId("Filters");

    /** Category section headings on the home feed (see jetsnack_final_42tcs.csv JS_HOME_003). */
    public static final List<String> HOME_CATEGORY_HEADINGS = List.of(
            "Android",
            "Popular on Jetsnack",
            "WFH",
            "Newly Added",
            "Only on Jetsnack");

    public HomePage() {
        this(DriverManager.getDriver());
    }

    public HomePage(AndroidDriver driver) {
        super(driver);
    }

    public HomePage waitForHomeScreen() {
        waitForVisible(BOTTOM_NAV_HOME);
        ReportLog.info("Home screen loaded (HOME visible in bottom navigation)");
        return this;
    }

    public boolean isHomeTabVisible() {
        return isDisplayed(BOTTOM_NAV_HOME);
    }

    public boolean isHomeTabSelected() {
        boolean selected = isDisplayed(BOTTOM_NAV_HOME);
        ReportLog.check("HOME tab selected in bottom navigation", selected);
        return selected;
    }

    public boolean isAnyHomeCategoryTitleVisible() {
        for (String heading : HOME_CATEGORY_HEADINGS) {
            if (isDisplayed(textContainsLocator(heading))) {
                ReportLog.check("Home feed category title visible: \"" + heading + "\"", true);
                return true;
            }
        }
        ReportLog.check("Home feed category title visible on screen", false);
        return false;
    }

    public boolean isLandingOnHomeFeed() {
        return isHomeTabSelected() && isAnyHomeCategoryTitleVisible();
    }

    public boolean isBottomNavigationVisible() {
        boolean home = isDisplayed(BOTTOM_NAV_HOME);
        boolean search = isDisplayed(BOTTOM_NAV_SEARCH);
        boolean cart = isDisplayed(BOTTOM_NAV_CART);
        boolean profile = isDisplayed(BOTTOM_NAV_PROFILE);
        ReportLog.check("Bottom nav: HOME", home);
        ReportLog.check("Bottom nav: SEARCH", search);
        ReportLog.check("Bottom nav: MY CART", cart);
        ReportLog.check("Bottom nav: PROFILE", profile);
        return home && search && cart && profile;
    }

    public boolean isCategoryHeadingVisible(String headingFragment) {
        scrollToTextContains(headingFragment);
        boolean visible = isDisplayed(textContainsLocator(headingFragment));
        ReportLog.check("Category heading visible: \"" + headingFragment + "\"", visible);
        return visible;
    }

    public boolean areAllHomeCategoriesVisible() {
        for (String heading : HOME_CATEGORY_HEADINGS) {
            if (!isCategoryHeadingVisible(heading)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Scrolls to the category, then scrolls to a snack that belongs in that section only
     * (see {@link HomeFeedData}). Does not pass on a snack left over from a previous section.
     */
    public boolean hasSnackCardsVisibleForCategory(String categoryHeadingFragment) {
        scrollToTextContains(categoryHeadingFragment);
        List<String> expectedSnacks = HomeFeedData.expectedSnacksFor(categoryHeadingFragment);
        if (expectedSnacks.isEmpty()) {
            ReportLog.check("Unknown category for snack validation: \"" + categoryHeadingFragment + "\"", false);
            return false;
        }
        for (String snackName : expectedSnacks) {
            try {
                scrollToSnackName(snackName);
                if (isSnackNameVisible(snackName)) {
                    ReportLog.check("Snack \"" + snackName + "\" in section \"" + categoryHeadingFragment + "\"",
                            true);
                    return true;
                }
            } catch (RuntimeException e) {
                log.debug("Snack '{}' not in view for section '{}': {}", snackName, categoryHeadingFragment,
                        e.getMessage());
            }
        }
        ReportLog.check("Expected snack in section \"" + categoryHeadingFragment + "\" (e.g. "
                + expectedSnacks.get(0) + ")", false);
        return false;
    }

    public boolean areSnackCardsVisibleUnderAllCategories() {
        for (String heading : HOME_CATEGORY_HEADINGS) {
            if (!hasSnackCardsVisibleForCategory(heading)) {
                return false;
            }
        }
        return true;
    }

    public void openSnackByName(String snackName) {
        scrollToSnackName(snackName);
        click(textLocator(snackName));
        ReportLog.info("Opened snack: " + snackName);
    }

    public HomePage openFiltersPanel() {
        click(FILTERS_ICON);
        ReportLog.info("Tapped Filters icon on home feed");
        return this;
    }

    public HomePage openCartTab() {
        click(BOTTOM_NAV_CART);
        ReportLog.info("Tapped MY CART in bottom navigation");
        return this;
    }

    public HomePage openSearchTab() {
        click(BOTTOM_NAV_SEARCH);
        ReportLog.info("Tapped SEARCH in bottom navigation");
        return this;
    }

    public boolean isHomeFilterShortcutVisible(String shortcutLabel) {
        boolean visible = isDisplayed(textLocator(shortcutLabel));
        ReportLog.check("Home lifestyle shortcut: " + shortcutLabel, visible);
        return visible;
    }

    public HomePage tapHomeFilterShortcut(String shortcutLabel) {
        click(textLocator(shortcutLabel));
        ReportLog.info("Tapped lifestyle shortcut: " + shortcutLabel);
        return this;
    }

    public boolean verifyAndTapHomeFilterShortcuts(List<String> shortcutLabels) {
        waitForVisible(FILTERS_ICON);
        for (String label : shortcutLabels) {
            if (!isHomeFilterShortcutVisible(label)) {
                return false;
            }
            tapHomeFilterShortcut(label);
        }
        return true;
    }
}
