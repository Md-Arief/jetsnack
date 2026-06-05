package com.jetsnack.app.driver;

import com.jetsnack.app.config.ConfigReader;

import io.appium.java_client.android.AndroidDriver;

public final class DriverManager {

    private static final ThreadLocal<AndroidDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void setDriver(AndroidDriver driver) {
        DRIVER.set(driver);
    }

    public static AndroidDriver getDriver() {
        AndroidDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("AndroidDriver is not initialized for this thread");
        }
        return driver;
    }

    public static void quitDriver() {
        quitDriver(null);
    }

    public static void quitDriver(ConfigReader config) {
        AndroidDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                // session may already be closed
            }
        }
        DRIVER.remove();
        AppLifecycle.forceStopAfterSession(config);
    }
}
