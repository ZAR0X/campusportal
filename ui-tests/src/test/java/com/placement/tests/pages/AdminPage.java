package com.placement.tests.pages;

import com.placement.tests.utils.JsUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class AdminPage extends AppShellPage {

    @FindBy(id = "driveCompany") private WebElement company;
    @FindBy(id = "driveRole") private WebElement role;
    @FindBy(id = "driveBranch") private WebElement branch;
    @FindBy(id = "drivePackage") private WebElement packageLpa;
    @FindBy(id = "driveLastDate") private WebElement lastDate;
    @FindBy(id = "driveDescription") private WebElement description;
    @FindBy(id = "addDriveBtn") private WebElement addButton;
    @FindBy(id = "adminMsg") private WebElement message;
    @FindBy(id = "applicantDriveSelect") private WebElement applicantDrive;

    public AdminPage(WebDriver driver) {
        super(driver);
    }

    public AdminPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("admin.html"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#adminDrivesTable tbody tr")));
        return this;
    }

    public void addDrive(String companyName, String roleTitle, String branchValue, String pkg,
                         String isoDate, String text) {
        type(company, companyName);
        type(role, roleTitle);
        new Select(branch).selectByValue(branchValue);
        type(packageLpa, pkg);
        // Date inputs differ between browsers and locales, so the value is set with JavaScript
        JsUtils.setValue(driver, lastDate, isoDate);
        type(description, text);
        click(addButton);
    }

    public String message() { return textOf(message); }

    /** Waits (explicit wait) until a row with this company appears in the drives table. */
    public WebElement waitForDriveRow(String companyName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table[@id='adminDrivesTable']//td[text()='" + companyName + "']")));
    }

    public void showApplicantsFor(String driveId) {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("#applicantDriveSelect option[value='" + driveId + "']")));
        new Select(applicantDrive).selectByValue(driveId);
    }

    /** Status cell for a student: XPath with a predicate on a child cell, then a CSS class. */
    public String applicantStatus(String studentName) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table[@id='applicantsTable']//tr[td[@class='student' and text()='" + studentName + "']]")));
        return row.findElement(By.cssSelector("td.status")).getText();
    }

    public void shortlist(String applicationId) {
        click(byId("shortlistBtn-" + applicationId));
        wait.until(ExpectedConditions.textToBe(By.id("appStatus-" + applicationId), "SHORTLISTED"));
    }
}
