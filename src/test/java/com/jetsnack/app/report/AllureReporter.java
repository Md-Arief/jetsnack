package com.jetsnack.app.report;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.qameta.allure.Allure;

/**
 * Attaches artifacts to the current Allure test case (e.g. failure screenshots).
 */
public final class AllureReporter {

    private static final Logger LOG = LoggerFactory.getLogger(AllureReporter.class);

    private AllureReporter() {
    }

    public static void attachScreenshot(String absolutePath) {
        if (absolutePath == null || absolutePath.isBlank()) {
            return;
        }
        Path path = Paths.get(absolutePath);
        if (!Files.isRegularFile(path)) {
            LOG.warn("Screenshot not found for Allure attachment: {}", absolutePath);
            return;
        }
        try {
            byte[] png = Files.readAllBytes(path);
            Allure.getLifecycle().addAttachment("Failure screenshot", "image/png", "png", png);
            LOG.debug("Attached failure screenshot to Allure: {}", absolutePath);
        } catch (IOException e) {
            LOG.warn("Failed to attach screenshot to Allure: {}", e.getMessage());
        }
    }
}
