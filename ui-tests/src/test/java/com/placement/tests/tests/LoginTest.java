package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.utils.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    // TC02: valid student login -> drives page opens and student name is shown
    @Test
    public void tc02_validStudentLogin() {
        loginAsStudent();
        Assert.assertTrue(driver.getCurrentUrl().contains("drives.html"));
        String welcome = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("welcomeUser"))).getText();
        Assert.assertEquals(welcome, "Welcome, " + Config.get("student.name"));
    }

    // TC03: wrong password -> error message, stays on login page
    @Test
    public void tc03_wrongPasswordShowsError() {
        login(Config.get("student.email"), "wrongPassword");
        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginError"))).getText();
        Assert.assertEquals(error, "Invalid email or password");
        Assert.assertTrue(driver.getCurrentUrl().contains("index.html"), "Should stay on the login page");
    }
}
