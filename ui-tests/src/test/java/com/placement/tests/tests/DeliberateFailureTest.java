package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.pages.DrivesPage;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Fails on purpose (for the demo): shows the screenshot on failure, the failure analysis
 * in results.csv / custom-report.html, and the log. Only in testng-failure-demo.xml.
 */
public class DeliberateFailureTest extends BaseTest {

    @Test(groups = "demo-failure")
    public void wrongExpectedDriveCount() {
        DrivesPage page = loginAsStudent();
        Assert.assertEquals(page.rowCount(), 99, "Deliberately wrong expected value");
    }

    @Test(groups = "demo-failure")
    public void locatorThatNoLongerExists() {
        loginAsStudent();
        driver().findElement(By.id("drives-table"));   // the old React id
    }
}
