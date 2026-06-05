package com.jetsnack.app.report;

import org.testng.Reporter;

/**
 * Writes validation lines to the TestNG HTML report (Reporter Output in {@code test-output/index.html}).
 */
public final class ReportLog {

    private ReportLog() {
    }

    public static void check(String message, boolean passed) {
        Reporter.log((passed ? "PASS | " : "FAIL | ") + message, true);
    }

    public static void info(String message) {
        Reporter.log(message, true);
    }
}
