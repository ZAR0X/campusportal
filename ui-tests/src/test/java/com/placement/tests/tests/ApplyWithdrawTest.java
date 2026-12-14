package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.utils.Config;
import com.placement.tests.utils.DBUtil;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ApplyWithdrawTest extends BaseTest {

    private static final int DRIVE_ID = 1;   // TCS, CSE
    private static final String APP_SQL =
            "SELECT %s FROM applications a JOIN users u ON u.id = a.user_id " +
            "WHERE u.email = ? AND a.drive_id = ?";

    // Start clean so the test can be re-run
    @BeforeClass
    public void cleanUp() {
        DBUtil.update("DELETE a FROM applications a JOIN users u ON u.id = a.user_id WHERE u.email = ? AND a.drive_id = ?",
                Config.get("student.email"), DRIVE_ID);
    }

    // TC06: apply -> appears in My Applications as APPLIED; DB row verified (join)
    @Test
    public void tc06_applyToDrive() {
        loginAsStudent();
        waitForRows("drivesTable");

        driver.findElement(By.id("applyBtn-" + DRIVE_ID)).click();
        wait.until(ExpectedConditions.textToBe(By.id("drivesMsg"), "Applied successfully"));
        wait.until(ExpectedConditions.textToBe(By.id("applyBtn-" + DRIVE_ID), "Applied"));

        driver.findElement(By.linkText("My Applications")).click();
        waitForRows("myAppsTable");
        String status = driver.findElement(
                By.xpath("//table[@id='myAppsTable']//td[@class='company' and text()='TCS']/following-sibling::td[contains(@class,'status')]"))
                .getText();
        Assert.assertEquals(status, "APPLIED");

        String dbStatus = DBUtil.value(String.format(APP_SQL, "a.status"), Config.get("student.email"), DRIVE_ID);
        Assert.assertEquals(dbStatus, "APPLIED");
    }

    // TC07: withdraw -> accept alert; row disappears; DB row removed
    @Test(dependsOnMethods = "tc06_applyToDrive")
    public void tc07_withdrawApplication() {
        String appId = DBUtil.value(String.format(APP_SQL, "a.id"), Config.get("student.email"), DRIVE_ID);
        Assert.assertNotNull(appId, "Application should exist before withdraw");

        loginAsStudent();
        open("my-applications.html");
        waitForRows("myAppsTable");

        driver.findElement(By.id("withdrawBtn-" + appId)).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "Are you sure you want to withdraw this application?");
        alert.accept();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("appRow-" + appId)));
        Assert.assertEquals(driver.findElement(By.id("appsMsg")).getText(), "Application withdrawn");
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM applications WHERE id = ?", appId), 0);
    }
}
