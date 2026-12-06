package com.edu.selenium.base;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Locale;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.edu.selenium.utils.ScreenshotUtils;
import com.edu.selenium.utils.TestRunContext;

import io.qameta.allure.Allure;

public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    private static final Logger failureLog = LogManager.getLogger("FailureDetails");

    private static final Object SUMMARY_LOCK = new Object();

    // =====================================
    // TEST LIFECYCLE
    // =====================================

    @Override
    public void onStart(ITestContext context) {

        log.info(
                "[RUN DIRECTORY] {}",
                TestRunContext.getRunDirectory());

        log.info(
                "[BROWSER] {}",
                resolveBrowser(context));
    }

    @Override
    public void onTestStart(ITestResult result) {

        log.info("========================");

        log.info(
                "[START] {}",
                getTestName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        log.info(
                "[PASS] {}",
                getTestName(result));
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        log.warn(
                "[SKIP] {}",
                getTestName(result));
    }

    // =====================================
    // HANDLE FAILURE
    // =====================================

    @Override
    public void onTestFailure(ITestResult result) {

        String testName = getTestName(result);

        String testClass = result.getTestClass()
                .getRealClass()
                .getSimpleName();

        Throwable error = result.getThrowable();

        String errorType = error == null
                ? "Unknown"
                : error.getClass().getSimpleName();

        String message = error == null
                ? "No error message"
                : firstLine(error.getMessage());

        String location = findErrorLocation(error);

        String screenshot = captureScreenshot(
                result, testClass, testName);

        long duration = result.getEndMillis() - result.getStartMillis();

        failureLog.error("""

                ========================================
                [FAIL] {}
                [CLASS] {}
                [ERROR TYPE] {}
                [ERROR MESSAGE] {}
                [LOCATION] {}
                [DURATION] {} ms
                [SCREENSHOT] {}
                ========================================
                """,
                testName,
                testClass,
                errorType,
                message,
                location,
                duration,
                screenshot);
    }

    // =====================================
    // SCREENSHOT
    // =====================================

    private String captureScreenshot(
            ITestResult result,
            String testClass,
            String testName) {

        try {
            if (result.getInstance() instanceof BaseTest test) {

                Path path = ScreenshotUtils.capture(
                        test.getDriver(),
                        testClass,
                        testName);

                result.setAttribute("screenshotPath", path.toString());

                // Đính kèm ảnh chụp màn hình vào Allure Report
                byte[] imageBytes = Files.readAllBytes(path);
                Allure.addAttachment(
                        "Failure Screenshot - " + testName,
                        "image/png",
                        new ByteArrayInputStream(imageBytes),
                        ".png");

                return path.toString();
            }

            return "Unavailable: not a BaseTest";

        } catch (Exception e) {
            return "Capture failed: " + firstLine(e.getMessage());
        }
    }

    // =====================================
    // HELPER METHODS
    // =====================================

    private String resolveBrowser(ITestContext context) {

        if (context != null && context.getCurrentXmlTest() != null) {
            String xmlBrowser = context.getCurrentXmlTest()
                    .getLocalParameters()
                    .get("xmlBrowser");

            if (xmlBrowser != null && !xmlBrowser.isBlank()) {
                return xmlBrowser.trim();
            }
        }

        String configBrowser = ConfigurationReader.getProperty("browser");
        if (configBrowser != null && !configBrowser.isBlank()) {
            return configBrowser.trim();
        }

        return System.getProperty("browser", "chrome");
    }

    private String getTestName(ITestResult result) {

        Object[] parameters = result.getParameters();

        if (parameters != null
                && parameters.length > 0
                && parameters[0] instanceof String id
                && id.startsWith("TC_")) {

            return id + " - "
                    + result.getName();
        }

        return result.getName();
    }

    private String firstLine(String message) {

        if (message == null || message.isBlank()) {
            return "No message";
        }

        return message.split("\\R", 2)[0];
    }

    private String findErrorLocation(Throwable error) {

        if (error == null) {
            return "Unknown";
        }

        return Arrays.stream(error.getStackTrace())
                .filter(frame -> frame.getClassName()
                        .startsWith("com.edu.selenium"))
                .findFirst()
                .map(StackTraceElement::toString)
                .orElse("Unknown");
    }

    // =====================================
    // SUMMARY REPORT
    // =====================================

    @Override
    public void onFinish(ITestContext context) {

        int passed = context.getPassedTests().size();
        int failed = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();

        int total = passed + failed + skipped;

        double passRate = passed + failed == 0
                ? 0
                : passed * 100.0 / (passed + failed);

        String browser = resolveBrowser(context);

        StringBuilder report = new StringBuilder();

        report.append("""
                ========================================
                CAREERPATH - SELENIUM TEST SUMMARY
                ========================================
                """);

        report.append("Context: ")
                .append(context.getName())
                .append("\n");

        report.append("Browser: ")
                .append(browser)
                .append("\n");

        report.append("Total: ")
                .append(total).append("\n");

        report.append("Passed: ")
                .append(passed).append("\n");

        report.append("Failed: ")
                .append(failed).append("\n");

        report.append("Skipped: ")
                .append(skipped).append("\n");

        report.append(
                String.format(
                        Locale.ROOT,
                        "Pass rate: %.2f%%%n",
                        passRate));

        report.append("\nFAILED TEST CASES:\n");

        context.getFailedTests()
                .getAllResults()
                .stream()
                .map(this::getTestName)
                .sorted()
                .forEach(name -> report.append("- ")
                        .append(name)
                        .append("\n"));

        report.append(
                "\n========================================\n");

        log.info("\n{}", report.toString());

        synchronized (SUMMARY_LOCK) {
            try {
                Files.createDirectories(
                        TestRunContext.getRunDirectory());

                Files.writeString(
                        TestRunContext.getSummaryFile(),
                        report.toString(),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);

            } catch (IOException e) {
                log.error(
                        "Không thể ghi Summary: {}",
                        e.getMessage());
            }
        }
    }
}