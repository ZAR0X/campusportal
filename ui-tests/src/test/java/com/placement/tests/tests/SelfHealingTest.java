package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.utils.SelfHealingLocator;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;

/**
 * Self-healing locators. The old React CampusHire used id="login-email"; this UI uses id="loginEmail".
 * A test written for the old id still works: the locator falls back and records the heal.
 */
public class SelfHealingTest extends BaseTest {

    @Test(groups = {"ai", "regression"})
    public void brokenLocatorHealsToFallback() {
        openLogin();
        WebElement email = SelfHealingLocator.find(driver(), "loginEmail",
                By.id("login-email"),                       // old id: broken
                By.name("email"),                            // fallback 1
                By.cssSelector("input[type='email']"));      // fallback 2
        email.sendKeys("aarav@student.com");

        Assert.assertEquals(email.getAttribute("id"), "loginEmail");
        Assert.assertEquals(SelfHealingLocator.learnedLocator("loginEmail"), By.name("email"),
                "The working locator is remembered for next time");
        Assert.assertTrue(new File("test-output/healing-log.csv").exists(), "Heal is written to the log");
    }

    @Test(groups = {"ai", "regression"})
    public void workingLocatorNeedsNoHealing() {
        openLogin();
        WebElement button = SelfHealingLocator.find(driver(), "loginButton", By.id("loginBtn"), By.cssSelector("button"));
        Assert.assertEquals(button.getText(), "Log in");
        Assert.assertNull(SelfHealingLocator.learnedLocator("loginButton"), "Nothing to learn when the primary works");
    }
}
