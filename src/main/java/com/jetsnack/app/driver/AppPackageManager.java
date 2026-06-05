package com.jetsnack.app.driver;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Installs or removes the app under test via adb (suite-level; independent of Appium sessions).
 */
public final class AppPackageManager {

    private static final Logger LOG = LoggerFactory.getLogger(AppPackageManager.class);
    private static final Duration ADB_TIMEOUT = Duration.ofSeconds(120);

    private AppPackageManager() {
    }

    public static boolean isInstalled(String udid, String appPackage) {
        if (StringUtils.isBlank(appPackage)) {
            return false;
        }
        List<String> command = adbCommand(udid, "shell", "pm", "path", appPackage);
        AdbResult result = run(command, Duration.ofSeconds(15));
        return result.success() && result.output().contains("package:");
    }

    public static void installIfMissing(String udid, String appPackage, Path apkPath) {
        if (isInstalled(udid, appPackage)) {
            LOG.info("App already installed on device — skipping adb install: {}", appPackage);
            return;
        }
        LOG.info("App not found on device — installing from {}", apkPath);
        List<String> command = adbCommand(udid, "install", "-r", apkPath.toAbsolutePath().toString());
        AdbResult result = run(command, ADB_TIMEOUT);
        if (!result.success()) {
            throw new IllegalStateException(
                    "adb install failed (exit " + result.exitCode() + "): " + result.output());
        }
        LOG.info("adb install succeeded for {}", appPackage);
    }

    public static void uninstall(String udid, String appPackage) {
        if (StringUtils.isBlank(appPackage)) {
            return;
        }
        if (!isInstalled(udid, appPackage)) {
            LOG.info("App not installed — skipping adb uninstall: {}", appPackage);
            return;
        }
        List<String> command = adbCommand(udid, "uninstall", appPackage);
        AdbResult result = run(command, ADB_TIMEOUT);
        if (!result.success()) {
            LOG.warn("adb uninstall exit {} for {}: {}", result.exitCode(), appPackage, result.output());
            return;
        }
        LOG.info("adb uninstall succeeded for {}", appPackage);
    }

    /**
     * Resolves {@code configuredPath} as an absolute filesystem path (project path, absolute path, or classpath APK).
     */
    public static Path resolveApkPath(String configuredPath) {
        if (StringUtils.isBlank(configuredPath)) {
            throw new IllegalStateException("app.apk path is blank");
        }
        Path direct = tryExistingPath(Paths.get(configuredPath));
        if (direct != null) {
            return direct;
        }
        Path fromProject = tryExistingPath(Paths.get(System.getProperty("user.dir")).resolve(configuredPath));
        if (fromProject != null) {
            return fromProject;
        }
        return materializeFromClasspath(configuredPath);
    }

    private static Path tryExistingPath(Path path) {
        if (path.isAbsolute() && Files.isRegularFile(path)) {
            return path.toAbsolutePath().normalize();
        }
        if (Files.isRegularFile(path)) {
            return path.toAbsolutePath().normalize();
        }
        return null;
    }

    private static Path materializeFromClasspath(String configuredPath) throws IllegalStateException {
        String resourcePath = toClasspathResource(configuredPath);
        ClassLoader loader = AppPackageManager.class.getClassLoader();
        try (InputStream stream = loader.getResourceAsStream(resourcePath)) {
            if (stream == null) {
                throw new IllegalStateException(
                        "APK not found at path or classpath: " + configuredPath
                                + " (classpath resource tried: " + resourcePath + ")");
            }
            Path temp = Files.createTempFile("jetsnack-install-", ".apk");
            Files.copy(stream, temp, StandardCopyOption.REPLACE_EXISTING);
            temp.toFile().deleteOnExit();
            LOG.info("Using APK from classpath resource '{}' (materialized to {})", resourcePath, temp);
            return temp.toAbsolutePath();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read APK from classpath: " + resourcePath, e);
        }
    }

    private static String toClasspathResource(String configuredPath) {
        String normalized = configuredPath.replace('\\', '/');
        if (normalized.startsWith("src/test/resources/")) {
            return normalized.substring("src/test/resources/".length());
        }
        return normalized;
    }

    private static List<String> adbCommand(String udid, String... args) {
        String adb = AdbLocator.resolveAdbExecutable();
        if (adb == null) {
            throw new IllegalStateException("adb not found on PATH or under ANDROID_HOME / ANDROID_SDK_ROOT");
        }
        List<String> command = new ArrayList<>();
        command.add(adb);
        if (StringUtils.isNotBlank(udid)) {
            command.add("-s");
            command.add(udid);
        }
        for (String arg : args) {
            command.add(arg);
        }
        return command;
    }

    private static AdbResult run(List<String> command, Duration timeout) {
        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();
            boolean finished = process.waitFor(timeout.toSeconds(), TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return new AdbResult(-1, "adb command timed out: " + command);
            }
            String output = new String(process.getInputStream().readAllBytes());
            return new AdbResult(process.exitValue(), output.trim());
        } catch (Exception e) {
            return new AdbResult(-1, e.getMessage());
        }
    }

    private record AdbResult(int exitCode, String output) {
        boolean success() {
            return exitCode == 0;
        }
    }
}
