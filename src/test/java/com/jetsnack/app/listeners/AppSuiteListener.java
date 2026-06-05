package com.jetsnack.app.listeners;

import java.nio.file.Path;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;

import com.jetsnack.app.config.ConfigReader;
import com.jetsnack.app.driver.AppPackageManager;

/**
 * Before the suite: install JetSnack from {@code app.apk} when the package is not on the device.
 * After the suite: uninstall the app (when {@code app.uninstall.after.suite} is true).
 * <p>
 * Disabled when {@code app.apk} is unset — existing Appium-only flows are unchanged.
 */
public class AppSuiteListener implements ISuiteListener {

    private static final Logger LOG = LoggerFactory.getLogger(AppSuiteListener.class);
    private static final String APK_PATH_KEY = "app.apk";
    private static final String UNINSTALL_AFTER_SUITE_KEY = "app.uninstall.after.suite";

    private ConfigReader config;

    @Override
    public void onStart(ISuite suite) {
        config = new ConfigReader();
        String apkPath = config.get(APK_PATH_KEY);
        if (StringUtils.isBlank(apkPath) || apkPath.startsWith("<")) {
            LOG.info("{} not configured — suite app install/uninstall skipped", APK_PATH_KEY);
            config = null;
            return;
        }
        String udid = config.getRequired("udid");
        String appPackage = config.getRequired("appPackage");
        Path apk = AppPackageManager.resolveApkPath(apkPath);
        AppPackageManager.installIfMissing(udid, appPackage, apk);
    }

    @Override
    public void onFinish(ISuite suite) {
        if (config == null) {
            return;
        }
        String uninstall = config.get(UNINSTALL_AFTER_SUITE_KEY);
        if (StringUtils.isNotBlank(uninstall) && !Boolean.parseBoolean(uninstall)) {
            LOG.info("{}=false — skipping suite uninstall", UNINSTALL_AFTER_SUITE_KEY);
            config = null;
            return;
        }
        String udid = config.get("udid");
        String appPackage = config.get("appPackage");
        AppPackageManager.uninstall(udid, appPackage);
        config = null;
    }
}
