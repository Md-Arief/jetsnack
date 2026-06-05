package com.jetsnack.app.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.appium.java_client.android.AndroidDriver;

/**
 * Saves device screenshots to {@code test-output/screenshots/}.
 * TestNG reporting is handled by the caller (e.g. {@code BaseTest}).
 */
public final class ScreenshotUtils {

    private static final Logger LOG = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final Path SCREENSHOT_DIR = Path.of("test-output", "screenshots");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private ScreenshotUtils() {
    }

    /**
     * @return absolute path of the PNG, or {@code null} if not saved
     */
    public static String captureFailure(AndroidDriver driver, String className, String methodName) {
        if (driver == null) {
            return null;
        }
        try {
            Path path = saveScreenshot(driver, className, methodName);
            String absolute = path.toAbsolutePath().toString();
            LOG.info("Failure screenshot saved: {}", absolute);
            return absolute;
        } catch (Exception e) {
            LOG.warn("Failed to capture screenshot for {}.{}: {}", className, methodName, e.getMessage());
            return null;
        }
    }

    private static Path saveScreenshot(AndroidDriver driver, String className, String methodName)
            throws IOException {
        Files.createDirectories(SCREENSHOT_DIR);
        String fileName = className + "_" + methodName + "_" + STAMP.format(LocalDateTime.now()) + ".png";
        Path path = SCREENSHOT_DIR.resolve(fileName);
        byte[] png = driver.getScreenshotAs(OutputType.BYTES);
        Files.write(path, png);
        return path;
    }
}
