package com.jetsnack.app.base;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.jetsnack.app.config.ConfigReader;
import com.jetsnack.app.driver.DriverFactory;
import com.jetsnack.app.driver.DriverManager;
import com.jetsnack.app.report.AllureReporter;
import com.jetsnack.app.utils.ScreenshotUtils;

import io.appium.java_client.android.AndroidDriver;

public abstract class BaseTest {

    private static final Logger LOG = LoggerFactory.getLogger(BaseTest.class);

    protected ConfigReader config;
    protected AndroidDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        config = new ConfigReader();
        driver = DriverFactory.createDriver(config);
        DriverManager.setDriver(driver);
        LOG.info("Driver session started: {}", driver.getSessionId());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        captureFailureScreenshot(result);
        DriverManager.quitDriver(config);
        config = null;
        driver = null;
        LOG.info("Test teardown complete (session quit, then adb force-stop)");
    }

    private void captureFailureScreenshot(ITestResult result) {
        if (result == null || result.getStatus() != ITestResult.FAILURE || driver == null) {
            return;
        }
        String className = result.getTestClass() != null
                ? result.getTestClass().getRealClass().getSimpleName()
                : getClass().getSimpleName();
        String methodName = result.getMethod() != null
                ? result.getMethod().getMethodName()
                : result.getName();
        String path = ScreenshotUtils.captureFailure(driver, className, methodName);
        if (path != null) {
            Reporter.log("Failure screenshot: " + path, true);
            AllureReporter.attachScreenshot(path);
        }
    }
}
