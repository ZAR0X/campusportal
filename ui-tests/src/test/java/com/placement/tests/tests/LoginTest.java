package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.pages.DrivesPage;
import com.placement.tests.pages.LoginPage;
import com.placement.tests.utils.Config;
import com.placement.tests.utils.CsvDataReader;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    // TC02: valid student login -> drives page opens, student name shown in the sidebar
    @Test(priority = 1, groups = {"smoke", "regression"})
    public void tc02_validStudentLogin() {
        DrivesPage drives = loginAsStudent();
        Assert.assertTrue(drives.currentUrl().contains("drives.html"));
        Assert.assertEquals(drives.userName(), Config.get("student.name"));
        Assert.assertEquals(drives.avatarInitials(), "AS");
        Assert.assertEquals(drives.activeNavText(), "Drives");
    }

    // TC03: wrong password -> error message, stays on the login page
    @Test(priority = 2, groups = {"smoke", "regression"})
    public void tc03_wrongPasswordShowsError() {
        LoginPage login = openLogin();
        login.loginAs(Config.get("student.email"), "wrongPassword");
        Assert.assertEquals(login.errorText(), "Invalid email or password");
        Assert.assertTrue(login.currentUrl().contains("index.html"), "Should stay on the login page");
    }

    // Data-driven: every row of testdata/invalid-logins.csv is one run of this test
    @DataProvider(name = "invalidLogins")
    public Object[][] invalidLogins() {
        return CsvDataReader.read("testdata/invalid-logins.csv");
    }

    @Test(priority = 3, dataProvider = "invalidLogins", groups = "regression")
    public void invalidLoginsAreRejected(String email, String password, String expectedError) {
        LoginPage login = openLogin();
        login.loginAs(email, password);
        Assert.assertEquals(login.errorText(), expectedError);
    }

    // Keyboard events with the Actions class: TAB between fields and ENTER to submit
    @Test(priority = 4, groups = "regression")
    public void loginWithKeyboardOnly() {
        openLogin().loginWithKeyboard(Config.get("student.email"), Config.get("student.password"));
        explicitWait().until(ExpectedConditions.urlContains("drives.html"));
        Assert.assertEquals(new DrivesPage(driver()).waitUntilLoaded().userName(), Config.get("student.name"));
    }

    // WebElement methods: getAttribute, clear, isEnabled, isDisplayed; invocationCount runs it twice
    @Test(priority = 5, invocationCount = 2, groups = "regression")
    public void loginFormElements() {
        LoginPage login = openLogin();
        Assert.assertEquals(login.title(), "Log in | CampusHire");
        Assert.assertEquals(login.emailField().getAttribute("placeholder"), "you@college.edu");
        Assert.assertEquals(login.passwordField().getAttribute("type"), "password", "Password must be masked");
        Assert.assertTrue(login.loginButton().isEnabled() && login.loginButton().isDisplayed());

        login.emailField().sendKeys("temp@value.com");
        login.emailField().clear();
        Assert.assertEquals(login.emailField().getAttribute("value"), "", "clear() should empty the field");
    }
}
