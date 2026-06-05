package com.jetsnack.app.utils;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class WaitUtils {

    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);
    public static final Duration POLL_INTERVAL = Duration.ofMillis(500);

    private WaitUtils() {
    }

    public static WebDriverWait createWait(WebDriver driver) {
        return createWait(driver, DEFAULT_TIMEOUT);
    }

    public static WebDriverWait createWait(WebDriver driver, Duration timeout) {
        return new WebDriverWait(driver, timeout, POLL_INTERVAL);
    }

    public static WebElement waitForVisible(WebDriver driver, ExpectedCondition<WebElement> condition) {
        return createWait(driver).until(condition);
    }

    public static WebElement waitForVisible(WebDriver driver, org.openqa.selenium.By locator) {
        return waitForVisible(driver, ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static void waitForClickable(WebDriver driver, org.openqa.selenium.By locator) {
        createWait(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }
}
