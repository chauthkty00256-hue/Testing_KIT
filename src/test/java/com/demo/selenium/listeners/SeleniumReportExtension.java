package com.demo.selenium.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.demo.common.SimpleExcelReportWriter;
import com.demo.common.SimpleExcelReportWriter.TestRecord;
import com.demo.selenium.utils.DriverManager;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JUnit 5 Extension for Selenium tests:
 * - Captures screenshot BEFORE WebDriver quits (FAILED_* on failure, PASS_* on key pass).
 * - Exports Extent HTML Report (reports/extent-selenium-report.html).
 * - Exports Excel Report (reports/Selenium_Results.xlsx).
 */
public class SeleniumReportExtension implements BeforeAllCallback, BeforeTestExecutionCallback, AfterTestExecutionCallback {

    private static final String REPORT_KEY = "MINISHOP_SELENIUM_REPORT_RESOURCE";
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private static volatile ExtentReports extent;
    private static final List<TestRecord> RECORDS = Collections.synchronizedList(new ArrayList<>());
    private static final ThreadLocal<Long> START_TIME = new ThreadLocal<>();

    @Override
    public void beforeAll(ExtensionContext context) {
        context.getRoot()
                .getStore(ExtensionContext.Namespace.GLOBAL)
                .getOrComputeIfAbsent(REPORT_KEY, key -> new SuiteReportResource(), SuiteReportResource.class);
    }

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        START_TIME.set(System.currentTimeMillis());
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        long start = START_TIME.get() == null ? System.currentTimeMillis() : START_TIME.get();
        long duration = Math.max(0L, System.currentTimeMillis() - start);
        START_TIME.remove();

        String className = context.getRequiredTestClass().getSimpleName();
        String methodName = context.getRequiredTestMethod().getName();
        String displayName = context.getDisplayName();
        Throwable failure = context.getExecutionException().orElse(null);

        ExtentTest test = extent.createTest(displayName).assignCategory(className);
        String prefix = failure != null ? "FAILED" : "PASS";
        Path screenshotPath = captureScreenshot(prefix, className, methodName);
        String extentRelativePath = screenshotPath == null ? null : "../" + screenshotPath.toString().replace("\\", "/");

        if (failure != null) {
            String errMsg = failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage();
            if (extentRelativePath != null) {
                test.fail(errMsg, MediaEntityBuilder.createScreenCaptureFromPath(extentRelativePath).build());
            } else {
                test.fail(failure);
            }
            RECORDS.add(new TestRecord(className, displayName, "selenium", "FAIL", duration, errMsg));
        } else {
            if (extentRelativePath != null) {
                test.pass("PASSED", MediaEntityBuilder.createScreenCaptureFromPath(extentRelativePath).build());
            } else {
                test.pass("PASSED");
            }
            RECORDS.add(new TestRecord(className, displayName, "selenium", "PASS", duration, ""));
        }
    }

    private Path captureScreenshot(String prefix, String className, String methodName) {
        WebDriver driver = DriverManager.getDriver();
        if (!(driver instanceof TakesScreenshot takesScreenshot)) {
            return null;
        }
        try {
            Path dir = Path.of("screenshots");
            Files.createDirectories(dir);
            String fileName = String.format("%s_%s_%s_%s.png",
                    prefix, className, methodName, LocalDateTime.now().format(TS_FMT));
            Path dest = dir.resolve(fileName);
            byte[] bytes = takesScreenshot.getScreenshotAs(OutputType.BYTES);
            Files.write(dest, bytes);
            return dest;
        } catch (Exception e) {
            System.err.println("[SeleniumReportExtension] Failed to capture screenshot: " + e.getMessage());
            return null;
        }
    }

    private static final class SuiteReportResource implements ExtensionContext.Store.CloseableResource {
        SuiteReportResource() {
            try {
                Files.createDirectories(Path.of("reports"));
            } catch (IOException ignored) {
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/extent-selenium-report.html");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Mini Shop - Selenium UI Report");
            spark.config().setReportName("Mini Shop Selenium 4 POM Suite");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Mini Shop (SOF309)");
            extent.setSystemInfo("Layer", "UI E2E Automation (Selenium 4 POM)");
            extent.setSystemInfo("Headless", String.valueOf(DriverManager.isHeadless()));
            RECORDS.clear();
        }

        @Override
        public void close() {
            if (extent != null) {
                extent.flush();
            }
            try {
                SimpleExcelReportWriter.writeReport(
                        Path.of("reports/Selenium_Results.xlsx"),
                        "MiniShop-Selenium-POM-Suite",
                        RECORDS
                );
            } catch (IOException e) {
                System.err.println("[SeleniumReportExtension] Failed to write Excel report: " + e.getMessage());
            }
        }
    }
}
