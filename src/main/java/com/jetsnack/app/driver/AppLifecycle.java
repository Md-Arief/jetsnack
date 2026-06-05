package com.jetsnack.app.driver;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.jetsnack.app.config.ConfigReader;

/**
 * Force-stop the app after each test (post {@code driver.quit()} only — never on session start).
 */
public final class AppLifecycle {

    private static final Logger LOG = LoggerFactory.getLogger(AppLifecycle.class);
    private static final Duration ADB_TIMEOUT = Duration.ofSeconds(15);

    private AppLifecycle() {
    }

    public static void forceStopAfterSession(ConfigReader config) {
        if (config == null) {
            return;
        }
        forceStopViaAdb(config.get("udid"), config.get("appPackage"));
    }

    public static void forceStopViaAdb(String udid, String appPackage) {
        if (StringUtils.isBlank(appPackage)) {
            return;
        }
        String adb = AdbLocator.resolveAdbExecutable();
        if (adb == null) {
            LOG.warn("adb not found — app may stay open until next session");
            return;
        }
        List<String> command = new ArrayList<>();
        command.add(adb);
        if (StringUtils.isNotBlank(udid)) {
            command.add("-s");
            command.add(udid);
        }
        command.addAll(Arrays.asList("shell", "am", "force-stop", appPackage));
        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(ADB_TIMEOUT.toSeconds(), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                LOG.warn("adb force-stop timed out for {}", appPackage);
                return;
            }
            if (process.exitValue() == 0) {
                LOG.info("adb force-stop succeeded: {}", appPackage);
            } else {
                LOG.warn("adb force-stop exit code {} for {}", process.exitValue(), appPackage);
            }
        } catch (Exception e) {
            LOG.warn("adb force-stop failed for {}: {}", appPackage, e.getMessage());
        }
    }
}
