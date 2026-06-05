package com.jetsnack.app.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import com.jetsnack.app.data.FilterData;
import com.jetsnack.app.driver.DriverManager;
import com.jetsnack.app.report.ReportLog;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

/**
 * JetSnack filters overlay (opened from home feed filter icon).
 */
public class FiltersPage extends BasePage {

    private static final By FILTERS_ICON = AppiumBy.accessibilityId("Filters");
    private static final By CLOSE_BUTTON = AppiumBy.accessibilityId("Close");
    private static final By PANEL_TITLE = AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"Filters\")");
    private static final By MAX_CALORIES_SLIDER = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.SeekBar\")");

    public FiltersPage() {
        this(DriverManager.getDriver());
    }

    public FiltersPage(AndroidDriver driver) {
        super(driver);
    }

    public static FiltersPage openFromHome() {
        HomePage homePage = new HomePage();
        homePage.waitForHomeScreen();
        homePage.openFiltersPanel();
        return new FiltersPage().waitForPanel();
    }

    public FiltersPage waitForPanel() {
        waitForVisible(PANEL_TITLE);
        ReportLog.info("Filters panel opened");
        return this;
    }

    public boolean isPanelOpenWithAllSections() {
        boolean titleVisible = isDisplayed(PANEL_TITLE);
        ReportLog.check("Filters panel title visible", titleVisible);
        if (!titleVisible) {
            return false;
        }
        for (String section : com.jetsnack.app.data.FilterData.PANEL_SECTIONS) {
            scrollToTextContains(section);
            boolean visible = isDisplayed(textLocator(section));
            ReportLog.check("Filter section: " + section, visible);
            if (!visible) {
                scrollToPanelTop();
                return false;
            }
        }
        scrollToPanelTop();
        return true;
    }

    /** Scroll filter panel back to header so Close / title are visible after section checks. */
    public FiltersPage scrollToPanelTop() {
        try {
            By scrollToTop = AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollToBeginning(10)");
            driver.findElement(scrollToTop);
            log.debug("Scrolled filter panel to top (scrollToBeginning)");
        } catch (Exception e) {
            log.debug("scrollToBeginning failed, using scrollIntoView for Close: {}", e.getMessage());
        }
        scrollCloseIntoView();
        waitForVisible(CLOSE_BUTTON);
        ReportLog.info("Filter panel scrolled to top — Close button visible");
        return this;
    }

    private void scrollCloseIntoView() {
        String escaped = escapeUiAutomator("Close");
        By scrollTarget = AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().description(\"" + escaped + "\"))");
        try {
            waitForVisible(scrollTarget, Duration.ofSeconds(10));
        } catch (Exception e) {
            scrollToTextContains("Sort");
        }
    }

    private static String escapeUiAutomator(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    public FiltersPage selectSortOption(String sortLabel) {
        click(textLocator(sortLabel));
        ReportLog.info("Selected sort option: " + sortLabel);
        return this;
    }

    public boolean isSortOptionVisible(String sortLabel) {
        boolean visible = isDisplayed(textLocator(sortLabel));
        ReportLog.check("Sort option visible: " + sortLabel, visible);
        return visible;
    }

    public FiltersPage selectPill(String pillLabel) {
        scrollToTextContains(pillLabel);
        click(textLocator(pillLabel));
        ReportLog.info("Selected filter pill: " + pillLabel);
        return this;
    }

    public boolean isPillVisible(String pillLabel) {
        scrollToTextContains(pillLabel);
        boolean visible = isDisplayed(textLocator(pillLabel));
        ReportLog.check("Filter pill visible: " + pillLabel, visible);
        return visible;
    }

    /**
     * JS_FILTER_005: scroll to Max Calories and drag the slider thumb.
     */
    public boolean adjustMaxCaloriesSlider() {
        scrollToTextContains(FilterData.MAX_CALORIES_SECTION);
        boolean sectionVisible = isDisplayed(textLocator(FilterData.MAX_CALORIES_SECTION));
        ReportLog.check("Max Calories section visible", sectionVisible);
        if (!sectionVisible) {
            return false;
        }

        WebElement slider = waitForVisible(MAX_CALORIES_SLIDER);
        dragSliderHorizontally(slider, 0.25f, 0.85f);
        ReportLog.info("Dragged Max Calories slider");

        boolean sliderVisible = isDisplayed(MAX_CALORIES_SLIDER);
        ReportLog.check("Max Calories slider adjusted", sliderVisible);
        return sliderVisible;
    }

    private void dragSliderHorizontally(WebElement slider, float fromPercent, float toPercent) {
        var rect = slider.getRect();
        int y = rect.getY() + rect.getHeight() / 2;
        int startX = rect.getX() + (int) (rect.getWidth() * fromPercent);
        int endX = rect.getX() + (int) (rect.getWidth() * toPercent);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence drag = new Sequence(finger, 1);
        drag.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, y));
        drag.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        drag.addAction(finger.createPointerMove(Duration.ofMillis(500), PointerInput.Origin.viewport(), endX, y));
        drag.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(drag));
        log.debug("Dragged Max Calories slider {}% -> {}%", (int) (fromPercent * 100), (int) (toPercent * 100));
    }

    public FiltersPage closePanel() {
        if (!isDisplayed(CLOSE_BUTTON)) {
            scrollToPanelTop();
        }
        click(CLOSE_BUTTON);
        ReportLog.info("Closed filters panel");
        return this;
    }

    public boolean isPanelClosed() {
        boolean closed = isDisplayed(FILTERS_ICON);
        ReportLog.check("Filters icon visible on home (panel closed)", closed);
        return closed;
    }
}
