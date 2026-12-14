package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.pages.DrivesPage;
import com.placement.tests.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

/** WebDriver basics: navigation and browser commands, plus implicit, explicit and fluent waits. */
public class BrowserCommandsTest extends BaseTest {

    @Test(groups = {"smoke", "regression"})
    public void navigationCommands() {
        driver().get(baseUrl + "/index.html");
        Assert.assertEquals(driver().getTitle(), "Log in | CampusHire");

        driver().navigate().to(baseUrl + "/register.html");
        Assert.assertEquals(driver().getTitle(), "Create account | CampusHire");

        driver().navigate().back();
        Assert.assertTrue(driver().getCurrentUrl().endsWith("index.html"));
        driver().navigate().forward();
        Assert.assertTrue(driver().getCurrentUrl().endsWith("register.html"));
        driver().navigate().refresh();
        Assert.assertTrue(driver().getPageSource().contains("Create your student account"));
    }

    @Test(groups = "regression")
    public void windowCommands() {
        driver().get(baseUrl + "/index.html");
        driver().manage().window().setSize(new Dimension(1024, 768));
        driver().manage().window().setPosition(new Point(20, 20));
        Dimension size = driver().manage().window().getSize();
        Assert.assertEquals(size.getWidth(), 1024);
        Assert.assertEquals(driver().manage().window().getPosition().getX(), 20);
        driver().manage().window().maximize();
        Assert.assertTrue(driver().manage().window().getSize().getWidth() >= 1024);
    }

    // Implicit wait: every findElement retries for up to N seconds (set once on the driver)
    @Test(groups = "regression")
    public void implicitWait() {
        driver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        try {
            openLogin().loginAs("aarav@student.com", "pass123");
            // No explicit wait: the implicit wait keeps looking until the API has filled the table
            WebElement firstApply = driver().findElement(By.id("applyBtn-1"));
            Assert.assertTrue(firstApply.isDisplayed());
        } finally {
            driver().manage().timeouts().implicitlyWait(Duration.ZERO);
        }
    }

    // Explicit wait: waits for one condition on one element
    @Test(groups = "regression")
    public void explicitWaitForUserName() {
        openLogin().loginAs("aarav@student.com", "pass123");
        WebElement name = explicitWait().until(ExpectedConditions.visibilityOfElementLocated(By.id("welcomeUser")));
        explicitWait().until(ExpectedConditions.textToBePresentInElement(name, "Aarav"));
        Assert.assertEquals(name.getText(), "Aarav Sharma");
    }

    // Fluent wait: own timeout, polling interval and ignored exceptions; plus the "stable rows" smart wait
    @Test(groups = "regression")
    public void fluentAndSmartWait() {
        openLogin().loginAs("aarav@student.com", "pass123");
        WebElement company = WaitUtils.fluentFind(driver(), By.id("companyLink-1"));
        Assert.assertEquals(company.getText(), "Company");

        int rows = WaitUtils.waitForStableRowCount(driver(), By.cssSelector("#drivesTable tbody tr"));
        Assert.assertEquals(rows, new DrivesPage(driver()).rowCount());
        WaitUtils.waitForPageReady(driver());
    }
}
