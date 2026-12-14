package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.pages.AdminPage;
import com.placement.tests.utils.DBUtil;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Parameters;
import org.testng.annotations.Optional;
import org.testng.annotations.Test;

public class AdminTest extends BaseTest {

    private static final String PRIYA_INFOSYS_APP_ID = "1";   // seeded application
    private String adminEmail;
    private String adminPassword;

    // Admin login comes from testng.xml parameters
    @Parameters({"adminEmail", "adminPassword"})
    @BeforeClass(alwaysRun = true)
    public void setUpData(@Optional("admin@portal.com") String email, @Optional("admin123") String password) {
        adminEmail = email;
        adminPassword = password;
        DBUtil.update("UPDATE applications SET status = 'APPLIED' WHERE id = ?", PRIYA_INFOSYS_APP_ID);
    }

    private AdminPage loginAsAdmin() {
        openLogin().loginAs(adminEmail, adminPassword);
        return new AdminPage(driver()).waitUntilLoaded();
    }

    // TC10: admin adds a drive -> appears in the drives table (explicit wait) and in the DB
    @Test(groups = {"smoke", "regression", "db"})
    public void tc10_adminAddsDrive() {
        String company = "Zoho " + System.currentTimeMillis();
        AdminPage admin = loginAsAdmin();
        Assert.assertEquals(admin.userRole(), "Placement officer");

        admin.addDrive(company, "QA Engineer", "CSE", "8.5", "2027-04-30",
                "Manual and automation testing with Selenium.");
        Assert.assertEquals(admin.message(), "Drive added successfully");
        Assert.assertTrue(admin.waitForDriveRow(company).isDisplayed());
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM drives WHERE company = ? AND package_lpa = 8.5", company), 1);
    }

    // TC11: admin views applicants and shortlists one -> SHORTLISTED in UI and DB
    @Test(groups = {"smoke", "regression", "db"}, retryAnalyzer = com.placement.tests.listeners.RetryAnalyzer.class)
    public void tc11_adminShortlistsApplicant() {
        AdminPage admin = loginAsAdmin();
        admin.showApplicantsFor("2");   // Infosys
        Assert.assertEquals(admin.applicantStatus("Priya Nair"), "APPLIED");

        admin.shortlist(PRIYA_INFOSYS_APP_ID);
        Assert.assertEquals(admin.applicantStatus("Priya Nair"), "SHORTLISTED");
        Assert.assertEquals(DBUtil.value("SELECT status FROM applications WHERE id = ?", PRIYA_INFOSYS_APP_ID),
                "SHORTLISTED");
    }
}
