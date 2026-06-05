package com.jetsnack.app.driver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class AdbLocator {

    private static final Logger LOG = LoggerFactory.getLogger(AdbLocator.class);

    private AdbLocator() {
    }

    static String resolveAdbExecutable() {
        if (isRunnable("adb")) {
            return "adb";
        }
        List<Path> candidates = new ArrayList<>();
        addIfPresent(candidates, System.getenv("ANDROID_HOME"), "platform-tools", "adb.exe");
        addIfPresent(candidates, System.getenv("ANDROID_SDK_ROOT"), "platform-tools", "adb.exe");
        addIfPresent(candidates, System.getenv("LOCALAPPDATA"), "Android", "Sdk", "platform-tools", "adb.exe");
        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                LOG.debug("Using adb at {}", candidate);
                return candidate.toString();
            }
        }
        return null;
    }

    private static void addIfPresent(List<Path> candidates, String base, String... parts) {
        if (StringUtils.isBlank(base)) {
            return;
        }
        Path path = Paths.get(base, parts);
        candidates.add(path);
    }

    private static boolean isRunnable(String command) {
        try {
            Process process = new ProcessBuilder(command, "version")
                    .redirectErrorStream(true)
                    .start();
            return process.waitFor() == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
