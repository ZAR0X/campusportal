package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.pages.DrivesPage;
import com.placement.tests.utils.DBUtil;
import com.placement.tests.utils.JsUtils;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/** The role and the session are decided by the server and the database, not the browser. */
public class SecurityTest extends BaseTest {

    @Test(groups = {"security", "regression"})
    public void studentCannotOpenAdminPage() {
        loginAsStudent();
        driver().navigate().to(baseUrl + "/admin.html");
        explicitWait().until(ExpectedConditions.urlContains("drives.html"));
        Assert.assertTrue(driver().getCurrentUrl().contains("drives.html"));
    }

    @Test(groups = {"security", "regression"})
    public void fakeTokenIsRejected() {
        openLogin();
        JsUtils.setLocalStorage(driver(), "token", "fake-token-123");
        driver().get(baseUrl + "/drives.html");
        explicitWait().until(ExpectedConditions.urlContains("index.html"));
        Assert.assertNull(JsUtils.localStorage(driver(), "token"), "Invalid token should be cleared");
    }

    @Test(groups = {"security", "regression", "db"})
    public void logoutDeletesSessionInDatabase() {
        DrivesPage drives = loginAsStudent();
        String token = JsUtils.localStorage(driver(), "token");
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM sessions WHERE token = ?", token), 1);

        drives.logout();
        Assert.assertEquals(DBUtil.count("SELECT COUNT(*) FROM sessions WHERE token = ?", token), 0);
    }

    // Aarav is CSE, Infosys (drive 2) is for IT -> Apply is disabled
    @Test(groups = {"security", "regression"})
    public void studentCannotApplyToOtherBranch() {
        WebElement button = loginAsStudent().applyButton(2);
        Assert.assertEquals(button.getText(), "Not eligible");
        Assert.assertFalse(button.isEnabled());
        Assert.assertEquals(button.getAttribute("title"), "Open to IT only");
    }
}
