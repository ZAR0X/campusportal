package com.placement.tests.listeners;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Re-runs a failed test once (stability for timing-sensitive UI tests).
 * Assertion failures are NOT retried: those are real bugs, not flakiness.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRIES = 1;
    private int count = 0;

    @Override
    public boolean retry(ITestResult result) {
        if (result.getThrowable() instanceof AssertionError) return false;
        if (count < MAX_RETRIES) {
            count++;
            LOG.warn("Retrying {} (attempt {})", result.getMethod().getMethodName(), count + 1);
            return true;
        }
        return false;
    }
}
