package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.pages.RegisterPage;
import com.placement.tests.utils.DBUtil;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import java.util.List;

public class RegisterTest extends BaseTest {

    // TC01: register a new student -> success message; row in the DB; password stored hashed.
    // The branch comes from testng.xml (<parameter name="registerBranch">): parameterization using XML.
    @Parameters("registerBranch")
    @Test(groups = {"smoke", "regression", "db"})
    public void tc01_registerNewStudent(@Optional("IT") String branch) {
        String email = "student" + System.currentTimeMillis() + "@test.com";
        RegisterPage page = openLogin().goToRegister();
        page.fill("Test Student", email, "test123", branch).setTerms(true).submit();

        Assert.assertEquals(page.message(), "Registration successful. Please log in.");
        Assert.assertEquals(page.messageType(), "success");

        Assert.assertEquals(DBUtil.count(
                "SELECT COUNT(*) FROM users WHERE email = ? AND branch = ? AND role = 'STUDENT'", email, branch), 1,
                "User row should exist in the database");
        String stored = DBUtil.value("SELECT password FROM users WHERE email = ?", email);
        Assert.assertNotEquals(stored, "test123", "Password must not be stored in plain text");
        Assert.assertTrue(stored.startsWith("$2a$"), "Password should be a BCrypt hash");
    }

    // Checkbox validation: terms not accepted -> error and no DB row
    @Test(groups = "regression")
    public void registerWithoutTermsShowsError() {
        RegisterPage page = RegisterPage.open(driver(), baseUrl);
        page.fill("No Terms", "noterms@test.com", "test123", "CSE").setTerms(false).submit();

        Assert.assertFalse(page.termsCheckbox().isSelected());
        Assert.assertEquals(page.message(), "Please accept the terms");
        Assert.assertEquals(page.messageType(), "error");
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM users WHERE email = 'noterms@test.com'"), 0);
    }

    // Select class methods on the branch dropdown
    @Test(groups = "regression")
    public void branchDropdownSelectMethods() {
        Select branch = RegisterPage.open(driver(), baseUrl).branchSelect();

        Assert.assertFalse(branch.isMultiple(), "Branch is a single-select dropdown");
        List<WebElement> options = branch.getOptions();
        Assert.assertEquals(options.size(), 5);
        Assert.assertEquals(branch.getFirstSelectedOption().getText(), "Select branch");

        branch.selectByIndex(1);
        Assert.assertEquals(branch.getFirstSelectedOption().getText(), "CSE");
        branch.selectByValue("ECE");
        Assert.assertEquals(branch.getFirstSelectedOption().getAttribute("value"), "ECE");
        branch.selectByVisibleText("MECH");
        Assert.assertEquals(branch.getFirstSelectedOption().getText(), "MECH");
    }
}
