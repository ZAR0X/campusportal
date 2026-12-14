package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.utils.DBUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegisterTest extends BaseTest {

    // TC01: Register a new student -> success message; row exists in the database
    @Test
    public void tc01_registerNewStudent() {
        String email = "student" + System.currentTimeMillis() + "@test.com";
        open("register.html");

        driver.findElement(By.id("regName")).sendKeys("Test Student");
        driver.findElement(By.name("email")).sendKeys(email);              // locate by name
        driver.findElement(By.id("regPassword")).sendKeys("test123");
        new Select(driver.findElement(By.id("regBranch"))).selectByVisibleText("IT");
        driver.findElement(By.cssSelector("input#regTerms")).click();       // CSS selector
        driver.findElement(By.id("registerBtn")).click();

        String msg = wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.id("regMsg"), "successful")) ? driver.findElement(By.id("regMsg")).getText() : "";
        Assert.assertEquals(msg, "Registration successful. Please log in.");

        int rows = DBUtil.count("SELECT COUNT(*) FROM users WHERE email = ? AND branch = 'IT' AND role = 'STUDENT'", email);
        Assert.assertEquals(rows, 1, "User row should exist in the database");

        // The password must be stored as a BCrypt hash, never as plain text
        String stored = DBUtil.value("SELECT password FROM users WHERE email = ?", email);
        Assert.assertNotEquals(stored, "test123", "Password must not be stored in plain text");
        Assert.assertTrue(stored.startsWith("$2a$"), "Password should be a BCrypt hash");
    }

    // Extra: terms checkbox is required (form validation)
    @Test
    public void registerWithoutTermsShowsError() {
        open("register.html");
        driver.findElement(By.id("regName")).sendKeys("No Terms");
        driver.findElement(By.id("regEmail")).sendKeys("noterms@test.com");
        driver.findElement(By.id("regPassword")).sendKeys("test123");
        new Select(driver.findElement(By.id("regBranch"))).selectByValue("CSE");
        driver.findElement(By.id("registerBtn")).click();

        Assert.assertEquals(driver.findElement(By.id("regMsg")).getText(), "Please accept the terms");
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM users WHERE email = 'noterms@test.com'"), 0);
    }
}
