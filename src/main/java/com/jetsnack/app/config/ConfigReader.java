package com.jetsnack.app.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigReader {

    private static final Logger LOG = LoggerFactory.getLogger(ConfigReader.class);
    private static final String CAPABILITIES_FILE = "config/android-capabilities.properties";

    private static final String[] PLACEHOLDER_UDID_VALUES = {
            "<your-device-udid-from-adb-devices>",
            "add-your-device-udid",
            "your_device_udid",
            "YOUR_DEVICE_UDID"
    };

    private final Properties properties;

    public ConfigReader() {
        properties = new Properties();
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(CAPABILITIES_FILE)) {
            if (stream == null) {
                throw new IllegalStateException("Capabilities file not found on classpath: " + CAPABILITIES_FILE);
            }
            properties.load(stream);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load capabilities from " + CAPABILITIES_FILE, e);
        }
        applySystemPropertyOverrides();
    }

    private void applySystemPropertyOverrides() {
        overrideIfPresent("udid");
        overrideIfPresent("deviceName");
        overrideIfPresent("appPackage");
        overrideIfPresent("appActivity");
        overrideIfPresent("app");
        overrideIfPresent("app.apk");
        overrideIfPresent("app.uninstall.after.suite");
        overrideIfPresent("platformName");
        overrideIfPresent("automationName");
        overrideIfPresent("appium.server.url");
    }

    private void overrideIfPresent(String key) {
        String value = System.getProperty(key);
        if (StringUtils.isNotBlank(value)) {
            properties.setProperty(key, value);
            LOG.info("Overriding '{}' from system property", key);
        }
    }

    public String get(String key) {
        return properties.getProperty(key);
    }

    public String getRequired(String key) {
        String value = get(key);
        if (isMissingOrPlaceholder(key, value)) {
            throw new IllegalStateException(
                    "Missing or placeholder value for '" + key + "'. Set it in " + CAPABILITIES_FILE
                            + " (see android-capabilities.properties.template) or pass -D" + key + "=...");
        }
        return value;
    }

    private static boolean isMissingOrPlaceholder(String key, String value) {
        if (StringUtils.isBlank(value) || value.startsWith("<")) {
            return true;
        }
        if ("udid".equals(key)) {
            String normalized = value.trim().toLowerCase();
            for (String placeholder : PLACEHOLDER_UDID_VALUES) {
                if (normalized.equals(placeholder.toLowerCase()) || normalized.contains("your-device")) {
                    return true;
                }
            }
        }
        return false;
    }

    public String getAppiumServerUrl() {
        String url = get("appium.server.url");
        return StringUtils.isNotBlank(url) ? url : "http://127.0.0.1:4723";
    }

    public Properties getProperties() {
        Properties copy = new Properties();
        copy.putAll(properties);
        return copy;
    }
}
