package com.placement.tests.utils;

import com.placement.tests.base.BaseTest;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

/** Writes every result to test-output/results.csv and saves a screenshot when a test fails. */
public class ResultListener implements ITestListener {

    private static final File CSV = new File("test-output/results.csv");

    @Override
    public void onTestSuccess(ITestResult result) { write(result, "PASS"); }

    @Override
    public void onTestSkipped(ITestResult result) { write(result, "SKIP"); }

    @Override
    public void onTestFailure(ITestResult result) {
        write(result, "FAIL");
        if (result.getInstance() instanceof BaseTest test && test.getDriver() != null) {
            screenshot(test.getDriver(), result.getMethod().getMethodName());
        }
    }

    private void write(ITestResult result, String status) {
        try {
            CSV.getParentFile().mkdirs();
            boolean newFile = !CSV.exists();
            try (PrintWriter out = new PrintWriter(new FileWriter(CSV, true))) {
                if (newFile) out.println("time,class,test,status,durationMs");
                out.printf("%s,%s,%s,%s,%d%n", LocalDateTime.now().withNano(0),
                        result.getTestClass().getRealClass().getSimpleName(),
                        result.getMethod().getMethodName(), status,
                        result.getEndMillis() - result.getStartMillis());
            }
        } catch (IOException e) {
            System.err.println("Could not write results.csv: " + e.getMessage());
        }
    }

    private void screenshot(WebDriver driver, String name) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File dest = new File("test-output/screenshots/" + name + ".png");
            dest.getParentFile().mkdirs();
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Screenshot saved: " + dest.getPath());
        } catch (Exception e) {
            System.err.println("Could not save screenshot: " + e.getMessage());
        }
    }
}
