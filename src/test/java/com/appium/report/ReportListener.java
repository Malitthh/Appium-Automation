package com.appium.report;

import com.appium.tests.BaseTest;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.appium.java_client.android.AndroidDriver;
import java.util.Arrays;
import java.util.Date;
import org.openqa.selenium.OutputType;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Writes target/report/index.html: every test under its risk, with a picture and the screen content when it failed. */
public final class ReportListener implements ITestListener {

    private static final String FILE = "target/report/index.html";

    private final ExtentReports report = new ExtentReports();

    public ReportListener() {
        ExtentSparkReporter html = new ExtentSparkReporter(FILE);
        html.config().setDocumentTitle("Swag Labs app test report");
        html.config().setReportName("Swag Labs app test report");
        report.attachReporter(html);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        addToReport(result).pass("Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest entry = addToReport(result).fail(result.getThrowable());
        AndroidDriver driver = ((BaseTest) result.getInstance()).driver();
        entry.addScreenCaptureFromBase64String(
                driver.getScreenshotAs(OutputType.BASE64), "The screen when the test failed");
        entry.info(MarkupHelper.createCodeBlock(driver.getPageSource(), CodeLanguage.XML));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        addToReport(result).skip(result.getThrowable().getMessage());
    }

    @Override
    public void onFinish(ITestContext context) {
        report.flush();
    }

    private ExtentTest addToReport(ITestResult result) {
        String parameters = result.getParameters().length == 0 ? "" : " " + Arrays.toString(result.getParameters());
        ExtentTest entry = report.createTest(
                result.getMethod().getMethodName() + parameters,
                result.getMethod().getDescription());
        entry.assignCategory(result.getMethod().getGroups());
        entry.getModel().setStartTime(new Date(result.getStartMillis()));
        entry.getModel().setEndTime(new Date(result.getEndMillis()));
        return entry;
    }
}
