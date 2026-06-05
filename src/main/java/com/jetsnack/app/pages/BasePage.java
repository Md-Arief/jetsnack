package com.jetsnack.app.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import io.appium.java_client.AppiumBy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jetsnack.app.utils.WaitUtils;

import io.appium.java_client.android.AndroidDriver;

public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final AndroidDriver driver;

    protected BasePage(AndroidDriver driver) {
        this.driver = driver;
    }

    protected WebElement waitForVisible(By locator) {
        return WaitUtils.waitForVisible(driver, locator);
    }

    protected WebElement waitForVisible(By locator, Duration timeout) {
        return WaitUtils.createWait(driver, timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        WaitUtils.waitForClickable(driver, locator);
        driver.findElement(locator).click();
        log.debug("Clicked {}", locator);
    }

    protected void sendKeys(By locator, CharSequence text) {
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
        log.debug("Entered text into {}", locator);
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisible(locator, Duration.ofSeconds(5)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isTextVisible(String text) {
        return isDisplayed(textLocator(text));
    }

    protected By textLocator(String text) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + escapeUiAutomator(text) + "\")");
    }

    protected By textContainsLocator(String partialText) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + escapeUiAutomator(partialText) + "\")");
    }

    protected void scrollToTextContains(String partialText) {
        String escaped = escapeUiAutomator(partialText);
        By scrollTarget = AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().textContains(\"" + escaped + "\"))");
        waitForVisible(scrollTarget, Duration.ofSeconds(20));
        log.debug("Scrolled to text containing '{}'", partialText);
    }

    /** Exact snack/product name on home cards: {@code new UiSelector().text("Cupcake")}. */
    protected void scrollToSnackName(String snackName) {
        String escaped = escapeUiAutomator(snackName);
        By scrollTarget = AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().text(\"" + escaped + "\"))");
        waitForVisible(scrollTarget, Duration.ofSeconds(20));
        log.debug("Scrolled to snack name '{}'", snackName);
    }

    protected boolean isSnackNameVisible(String snackName) {
        return isDisplayed(textLocator(snackName));
    }

    private static String escapeUiAutomator(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
