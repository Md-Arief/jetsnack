package com.jetsnack.app.listeners;

import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import io.qameta.allure.Allure;

/**
 * Adds test metadata to TestNG and Allure reports without cluttering test classes.
 */
public class TestReportListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        String description = result.getMethod().getDescription();
        if (description != null && !description.isBlank()) {
            Reporter.log(description, true);
            Allure.getLifecycle().updateTestCase(testCase -> testCase.setName(description));
        }
    }
}
