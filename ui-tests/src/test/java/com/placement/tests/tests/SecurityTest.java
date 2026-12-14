package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.utils.Config;
import com.placement.tests.utils.DBUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Checks that the role and the session are decided by the server/database, not the browser. */
public class SecurityTest extends BaseTest {

    // A student who types admin.html in the address bar is sent back to the drives page
    @Test
    public void studentCannotOpenAdminPage() {
        loginAsStudent();
        open("admin.html");
        wait.until(ExpectedConditions.urlContains("drives.html"));
        Assert.assertTrue(driver.getCurrentUrl().contains("drives.html"));
    }

    // A made-up token in localStorage is rejected by the server -> back to login
    @Test
    public void fakeTokenIsRejected() {
        open("index.html");
        ((JavascriptExecutor) driver).executeScript("localStorage.setItem('token', 'fake-token-123');");
        open("drives.html");
        wait.until(ExpectedConditions.urlContains("index.html"));
        Assert.assertNull(((JavascriptExecutor) driver).executeScript("return localStorage.getItem('token');"),
                "Invalid token should be cleared");
    }

    // Logout deletes the session row from the database
    @Test
    public void logoutDeletesSessionInDatabase() {
        loginAsStudent();
        String token = (String) ((JavascriptExecutor) driver).executeScript("return localStorage.getItem('token');");
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM sessions WHERE token = ?", token), 1);

        wait.until(ExpectedConditions.textToBe(By.id("welcomeUser"), "Welcome, " + Config.get("student.name")));
        driver.findElement(By.id("logoutBtn")).click();
        wait.until(ExpectedConditions.urlContains("index.html"));
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM sessions WHERE token = ?", token), 0);
    }

    // Aarav is CSE, Infosys (drive 2) is for IT -> Apply is disabled
    @Test
    public void studentCannotApplyToOtherBranch() {
        loginAsStudent();
        waitForRows("drivesTable");
        WebElement button = driver.findElement(By.id("applyBtn-2"));
        Assert.assertEquals(button.getText(), "Not eligible");
        Assert.assertFalse(button.isEnabled());
    }
}
