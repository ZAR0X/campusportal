package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.pages.DrivesPage;
import com.placement.tests.pages.MyApplicationsPage;
import com.placement.tests.utils.Config;
import com.placement.tests.utils.DBUtil;
import org.openqa.selenium.Alert;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/** Apply, then cancel a withdraw (dismiss), then withdraw (accept). Methods depend on each other. */
public class ApplyWithdrawTest extends BaseTest {

    private static final int DRIVE_ID = 1;   // TCS, CSE (Aarav's branch)
    private static final String APP_SQL =
            "SELECT %s FROM applications a JOIN users u ON u.id = a.user_id WHERE u.email = ? AND a.drive_id = ?";

    @BeforeClass(alwaysRun = true)
    public void cleanUp() {
        DBUtil.update("DELETE a FROM applications a JOIN users u ON u.id = a.user_id WHERE u.email = ? AND a.drive_id = ?",
                Config.get("student.email"), DRIVE_ID);
        log.info("Removed old application of {} for drive {}", Config.get("student.email"), DRIVE_ID);
    }

    @AfterClass(alwaysRun = true)
    public void report() {
        log.info("Applications left for the student: {}", DBUtil.count(
                "SELECT COUNT(*) FROM applications a JOIN users u ON u.id = a.user_id WHERE u.email = ?",
                Config.get("student.email")));
    }

    private String applicationId() {
        return DBUtil.value(String.format(APP_SQL, "a.id"), Config.get("student.email"), DRIVE_ID);
    }

    // TC06: apply -> shows in My applications as APPLIED; DB row verified with a JOIN
    @Test(priority = 1, groups = {"smoke", "regression", "db"})
    public void tc06_applyToDrive() {
        DrivesPage drives = loginAsStudent();
        drives.apply(DRIVE_ID);
        Assert.assertEquals(drives.message(), "Applied successfully");
        Assert.assertFalse(drives.applyButton(DRIVE_ID).isEnabled(), "Apply button is disabled after applying");

        MyApplicationsPage myApps = drives.goToMyApplications();
        Assert.assertEquals(myApps.activeNavText(), "My applications");
        Assert.assertEquals(myApps.statusFor("TCS"), "APPLIED");
        Assert.assertEquals(DBUtil.value(String.format(APP_SQL, "a.status"), Config.get("student.email"), DRIVE_ID),
                "APPLIED");
    }

    // Dismissing the confirm alert keeps the application
    @Test(priority = 2, dependsOnMethods = "tc06_applyToDrive", groups = "regression")
    public void withdrawCancelKeepsApplication() {
        String appId = applicationId();
        loginAsStudent();
        MyApplicationsPage myApps = new MyApplicationsPage(driver()).open();

        Alert alert = myApps.clickWithdraw(appId);
        alert.dismiss();
        Assert.assertTrue(myApps.hasRow(appId), "Row stays after Cancel");
        Assert.assertNotNull(applicationId(), "DB row stays after Cancel");
    }

    // TC07: accept the alert -> row disappears and the DB row is removed
    @Test(priority = 3, dependsOnMethods = "tc06_applyToDrive", groups = {"smoke", "regression", "db"})
    public void tc07_withdrawApplication() {
        String appId = applicationId();
        Assert.assertNotNull(appId, "Application should exist before withdraw");
        loginAsStudent();
        MyApplicationsPage myApps = new MyApplicationsPage(driver()).open();

        Alert alert = myApps.clickWithdraw(appId);
        Assert.assertEquals(alert.getText(), "Are you sure you want to withdraw this application?");
        alert.accept();

        myApps.waitForRowToDisappear(appId);
        Assert.assertEquals(myApps.message(), "Application withdrawn");
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM applications WHERE id = ?", appId), 0);
    }
}
