package com.jetsnack.app.driver;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jetsnack.app.config.ConfigReader;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);
    private static final Duration NEW_COMMAND_TIMEOUT = Duration.ofSeconds(120);

    private DriverFactory() {
    }

    public static AndroidDriver createDriver(ConfigReader config) {
        UiAutomator2Options options = buildOptions(config);
        URL serverUrl = toUrl(config.getAppiumServerUrl());

        LOG.info("Connecting to Appium at {} for device {}", serverUrl, options.getUdid());
        AndroidDriver driver = new AndroidDriver(serverUrl, options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        LOG.info("Session ready — app launched by Appium from capabilities");
        return driver;
    }

    private static UiAutomator2Options buildOptions(ConfigReader config) {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName(config.getRequired("platformName"));
        options.setAutomationName(config.getRequired("automationName"));
        options.setDeviceName(config.getRequired("deviceName"));
        options.setUdid(config.getRequired("udid"));
        options.setAppPackage(config.getRequired("appPackage"));
        options.setAppActivity(config.getRequired("appActivity"));
        options.setNewCommandTimeout(NEW_COMMAND_TIMEOUT);

        String noReset = config.get("noReset");
        if (StringUtils.isNotBlank(noReset)) {
            options.setNoReset(Boolean.parseBoolean(noReset));
        }

        String appPath = config.get("app");
        if (StringUtils.isNotBlank(appPath) && !appPath.startsWith("<")) {
            options.setApp(appPath);
        }

        return options;
    }

    private static URL toUrl(String serverUrl) {
        try {
            return new URL(serverUrl);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Appium server URL: " + serverUrl, e);
        }
    }
}
