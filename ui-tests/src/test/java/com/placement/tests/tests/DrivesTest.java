package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.utils.DBUtil;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class DrivesTest extends BaseTest {

    // TC04: drives table loads all drives (row count by traversing the table == DB count)
    @Test
    public void tc04_drivesTableLoads() {
        loginAsStudent();
        waitForRows("drivesTable");

        List<WebElement> rows = driver.findElements(By.xpath("//table[@id='drivesTable']/tbody/tr"));
        int expected = DBUtil.count("SELECT COUNT(*) FROM drives");
        Assert.assertEquals(rows.size(), expected, "Table rows should match drives in the database");

        // Traverse every row and check the company cell is filled
        for (WebElement row : rows) {
            String company = row.findElement(By.cssSelector("td.company")).getText();
            Assert.assertFalse(company.isBlank(), "Company should not be empty");
        }
    }

    // TC05: filter by branch -> only that branch is listed
    @Test
    public void tc05_filterByBranch() {
        loginAsStudent();
        waitForRows("drivesTable");

        new Select(driver.findElement(By.id("branchFilter"))).selectByVisibleText("ECE");
        int expected = DBUtil.count("SELECT COUNT(*) FROM drives WHERE branch = 'ECE'");
        wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector("#drivesTable tbody tr"), expected));

        List<WebElement> branchCells = driver.findElements(By.cssSelector("#drivesTable tbody td.branch"));
        List<String> branches = new ArrayList<>();
        for (WebElement cell : branchCells) branches.add(cell.getText());
        Assert.assertFalse(branches.isEmpty());
        for (String b : branches) Assert.assertEquals(b, "ECE");
    }

    // TC08: job description inside the iframe
    @Test
    public void tc08_viewJobDescriptionInIframe() {
        loginAsStudent();
        waitForRows("drivesTable");

        driver.findElement(By.id("jdBtn-1")).click();
        driver.switchTo().frame("jdFrame");
        wait.until(ExpectedConditions.textToBe(By.id("jdTitle"), "TCS - Software Engineer"));
        String description = driver.findElement(By.id("jdDescription")).getText();
        Assert.assertTrue(description.contains("Core Java"), "Description text: " + description);

        driver.switchTo().defaultContent();
        Assert.assertTrue(driver.findElement(By.id("drivesTable")).isDisplayed(), "Back on the main page");
    }

    // TC09: company profile opens in a new window
    @Test
    public void tc09_companyProfileInNewWindow() {
        loginAsStudent();
        waitForRows("drivesTable");
        String mainWindow = driver.getWindowHandle();

        driver.findElement(By.id("companyLink-2")).click();
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> handles = driver.getWindowHandles();
        for (String handle : handles) {
            if (!handle.equals(mainWindow)) driver.switchTo().window(handle);
        }
        String heading = wait.until(ExpectedConditions.textToBe(By.id("companyName"), "Infosys"))
                ? driver.findElement(By.id("companyName")).getText() : "";
        Assert.assertEquals(heading, "Infosys");

        driver.close();
        driver.switchTo().window(mainWindow);
        Assert.assertTrue(driver.getCurrentUrl().contains("drives.html"));
    }

    // TC12: hover reveals hidden link; scroll the table with JavaScriptExecutor
    @Test
    public void tc12_hoverAndScroll() {
        loginAsStudent();
        waitForRows("drivesTable");

        WebElement quickLink = driver.findElement(By.id("quickLink-1"));
        Assert.assertFalse(quickLink.isDisplayed(), "Link is hidden before hover");

        new Actions(driver).moveToElement(driver.findElement(By.id("driveRow-1"))).perform();
        wait.until(ExpectedConditions.visibilityOf(quickLink));
        Assert.assertTrue(quickLink.isDisplayed(), "Link is visible on hover");

        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement wrap = driver.findElement(By.id("drivesTableWrap"));
        js.executeScript("arguments[0].scrollTop = arguments[0].scrollHeight;", wrap);
        long scrollTop = ((Number) js.executeScript("return arguments[0].scrollTop;", wrap)).longValue();
        Assert.assertTrue(scrollTop > 0, "Table should be scrolled down");

        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
        Assert.assertTrue(driver.findElement(By.id("jdFrame")).isDisplayed());
    }
}
