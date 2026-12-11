package com.demo.testng.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.demo.common.SimpleExcelReportWriter;
import com.demo.common.SimpleExcelReportWriter.TestRecord;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * TestNG listener exporting both Extent HTML Report and Excel (.xlsx) Report.
 */
public class TestNGReportListener implements ISuiteListener, ITestListener {

    private ExtentReports extent;
    private final ThreadLocal<ExtentTest> currentTest = new ThreadLocal<>();
    private final List<TestRecord> records = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void onStart(ISuite suite) {
        try {
            Files.createDirectories(Path.of("reports"));
        } catch (IOException ignored) {
        }
        ExtentSparkReporter spark = new ExtentSparkReporter("reports/extent-testng-report.html");
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Mini Shop - TestNG Servlet Report");
        spark.config().setReportName(suite.getName());

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Project", "Mini Shop (SOF309)");
        extent.setSystemInfo("Layer", "Servlet / Integration (TestNG + Mockito)");
        records.clear();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = resolveName(result);
        ExtentTest test = extent.createTest(name);
        String[] groups = result.getMethod().getGroups();
        if (groups != null && groups.length > 0) {
            test.assignCategory(groups);
        }
        currentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.pass("PASSED");
        }
        addRecord(result, "PASS", "");
        currentTest.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable t = result.getThrowable();
        String msg = t == null ? "Assertion failed" : t.getMessage();
        ExtentTest test = currentTest.get();
        if (test != null) {
            if (t != null) {
                test.fail(t);
            } else {
                test.fail("FAILED");
            }
        }
        addRecord(result, "FAIL", msg);
        currentTest.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Throwable t = result.getThrowable();
        String msg = t == null ? "Skipped" : t.getMessage();
        ExtentTest test = currentTest.get();
        if (test != null) {
            test.skip(msg);
        }
        addRecord(result, "SKIP", msg);
        currentTest.remove();
    }

    @Override
    public void onFinish(ISuite suite) {
        if (extent != null) {
            extent.flush();
        }
        try {
            SimpleExcelReportWriter.writeReport(
                    Path.of("reports/TestNG_Results.xlsx"),
                    suite.getName(),
                    records
            );
        } catch (IOException e) {
            System.err.println("[TestNGReportListener] Failed to write Excel report: " + e.getMessage());
        }
    }

    private void addRecord(ITestResult result, String status, String message) {
        String className = result.getTestClass().getRealClass().getSimpleName();
        String groups = String.join(", ", result.getMethod().getGroups());
        long duration = Math.max(0L, result.getEndMillis() - result.getStartMillis());
        records.add(new TestRecord(className, resolveName(result), groups, status, duration, message));
    }

    private String resolveName(ITestResult result) {
        String desc = result.getMethod().getDescription();
        return (desc != null && !desc.isBlank()) ? desc : result.getMethod().getMethodName();
    }
}
