package com.placement.tests.listeners;

import com.placement.tests.driver.DriverManager;
import com.placement.tests.utils.FailureAnalyzer;
import com.placement.tests.utils.ScreenshotUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.Reporter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

/**
 * ITestListener: logs each test, saves a screenshot on failure, analyses the failure
 * and appends every result to test-output/results.csv (Java file handling).
 */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);
    private static final File CSV = new File("test-output/results.csv");

    @Override
    public void onStart(ITestContext context) {
        LOG.info("=== <test> '{}' started ===", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START {}", name(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS  {} ({} ms)", name(result), duration(result));
        write(result, "PASS", "", "");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP  {}", name(result));
        write(result, "SKIP", "", "");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        FailureAnalyzer.Analysis analysis = FailureAnalyzer.analyze(result.getThrowable());
        LOG.error("FAIL  {} -> {}: {}", name(result), analysis.category(), analysis.hint());
        result.setAttribute("failureCategory", analysis.category());
        result.setAttribute("failureHint", analysis.hint());
        if (DriverManager.get() != null) {
            String path = ScreenshotUtil.capture(DriverManager.get(), result.getMethod().getMethodName());
            if (path != null) {
                LOG.error("Screenshot: {}", path);
                result.setAttribute("screenshot", path);
                Reporter.log("Screenshot: " + path);   // shows up in the TestNG default report
            }
        }
        write(result, "FAIL", analysis.category(), analysis.hint());
    }

    private static String name(ITestResult r) {
        return r.getTestClass().getRealClass().getSimpleName() + "." + r.getMethod().getMethodName();
    }

    private static long duration(ITestResult r) {
        return r.getEndMillis() - r.getStartMillis();
    }

    private static synchronized void write(ITestResult r, String status, String category, String hint) {
        CSV.getParentFile().mkdirs();
        boolean header = !CSV.exists();
        try (PrintWriter out = new PrintWriter(new FileWriter(CSV, true))) {
            if (header) out.println("time,class,test,status,durationMs,failureCategory,hint");
            out.printf("%s,%s,%s,%s,%d,%s,\"%s\"%n", LocalDateTime.now().withNano(0),
                    r.getTestClass().getRealClass().getSimpleName(), r.getMethod().getMethodName(),
                    status, duration(r), category, hint);
        } catch (IOException e) {
            LOG.error("Could not write results.csv", e);
        }
    }
}
