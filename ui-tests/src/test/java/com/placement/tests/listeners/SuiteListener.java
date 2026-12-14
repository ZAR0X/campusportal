package com.placement.tests.listeners;

import com.placement.tests.utils.Config;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/** ISuiteListener: runs once before and after the whole suite. */
public class SuiteListener implements ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(SuiteListener.class);
    private long start;

    @Override
    public void onStart(ISuite suite) {
        start = System.currentTimeMillis();
        LOG.info("##### Suite '{}' started (env={}, site={}, parallel={}, browser={}) #####", suite.getName(),
                Config.envName(), Config.baseUrl(), suite.getParallel(), Config.browser());
    }

    @Override
    public void onFinish(ISuite suite) {
        long seconds = (System.currentTimeMillis() - start) / 1000;
        LOG.info("##### Suite '{}' finished in {} s #####", suite.getName(), seconds);
    }
}
