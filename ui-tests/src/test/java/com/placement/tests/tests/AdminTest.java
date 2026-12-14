package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.utils.DBUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AdminTest extends BaseTest {

    private static final int PRIYA_INFOSYS_APP_ID = 1;   // seeded application

    @BeforeClass
    public void resetSeededApplication() {
        DBUtil.update("UPDATE applications SET status = 'APPLIED' WHERE id = ?", PRIYA_INFOSYS_APP_ID);
    }

    // TC10: admin adds a drive -> appears in the drives table (explicit wait)
    @Test
    public void tc10_adminAddsDrive() {
        String company = "Zoho " + System.currentTimeMillis();
        loginAsAdmin();

        driver.findElement(By.id("driveCompany")).sendKeys(company);
        driver.findElement(By.id("driveRole")).sendKeys("QA Engineer");
        new Select(driver.findElement(By.id("driveBranch"))).selectByValue("CSE");
        driver.findElement(By.id("drivePackage")).sendKeys("8.5");
        // Set the date with JavaScript (date inputs differ between browsers/locales)
        WebElement date = driver.findElement(By.id("driveLastDate"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = '2027-04-30';", date);
        driver.findElement(By.id("driveDescription")).sendKeys("Manual and automation testing with Selenium.");
        driver.findElement(By.id("addDriveBtn")).click();

        wait.until(ExpectedConditions.textToBe(By.id("adminMsg"), "Drive added successfully"));
        WebElement cell = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table[@id='adminDrivesTable']//td[text()='" + company + "']")));
        Assert.assertTrue(cell.isDisplayed());

        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM drives WHERE company = ? AND package_lpa = 8.5", company), 1);
    }

    // TC11: admin views applicants and shortlists one -> SHORTLISTED
    @Test
    public void tc11_adminShortlistsApplicant() {
        loginAsAdmin();
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("#applicantDriveSelect option[value='2']")));
        new Select(driver.findElement(By.id("applicantDriveSelect"))).selectByValue("2");   // Infosys

        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table[@id='applicantsTable']//tr[td[@class='student' and text()='Priya Nair']]")));
        Assert.assertEquals(row.findElement(By.cssSelector("td.status")).getText(), "APPLIED");

        driver.findElement(By.id("shortlistBtn-" + PRIYA_INFOSYS_APP_ID)).click();
        wait.until(ExpectedConditions.textToBe(By.id("appStatus-" + PRIYA_INFOSYS_APP_ID), "SHORTLISTED"));

        Assert.assertEquals(DBUtil.value("SELECT status FROM applications WHERE id = ?", PRIYA_INFOSYS_APP_ID),
                "SHORTLISTED");
    }
}
