package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

/** Every locator type, absolute vs relative XPath, XPath axes, dynamic XPath and CSS selectors. */
public class LocatorsTest extends BaseTest {

    @Test(groups = "regression")
    public void basicLocatorsOnLoginPage() {
        openLogin();
        WebDriver d = driver();

        Assert.assertEquals(d.findElement(By.id("loginEmail")).getAttribute("type"), "email");          // id
        Assert.assertEquals(d.findElement(By.name("password")).getAttribute("id"), "loginPassword");    // name
        Assert.assertEquals(d.findElement(By.className("login__h2")).getText(), "Log in");              // className
        Assert.assertEquals(d.findElements(By.tagName("input")).size(), 2);                             // tagName
        Assert.assertTrue(d.findElement(By.linkText("Create an account")).isDisplayed());              // linkText
        Assert.assertEquals(d.findElement(By.partialLinkText("Create")).getAttribute("href"),           // partialLinkText
                baseUrl + "/register.html");
    }

    @Test(groups = "regression")
    public void absoluteVsRelativeXPath() {
        openLogin();
        // Absolute XPath: the full path from <html>. Breaks as soon as the layout changes.
        String absolute = driver().findElement(By.xpath("/html/body/main/section[2]/div/h2")).getText();
        // Relative XPath: starts anywhere with //, based on a stable attribute.
        String relative = driver().findElement(By.xpath("//h2[@class='login__h2']")).getText();
        Assert.assertEquals(absolute, "Log in");
        Assert.assertEquals(relative, absolute);

        // XPath functions: text(), contains(), starts-with(), and/or
        Assert.assertTrue(driver().findElement(By.xpath("//button[text()='Log in']")).isEnabled());
        Assert.assertEquals(driver().findElements(By.xpath("//input[contains(@class,'input--lg')]")).size(), 2);
        Assert.assertTrue(driver().findElement(By.xpath("//a[starts-with(@href,'register')]")).isDisplayed());
        Assert.assertEquals(driver().findElements(By.xpath("//input[@type='email' or @type='password']")).size(), 2);
    }

    @Test(groups = "regression")
    public void xpathAxesOnDrivesTable() {
        loginAsStudent();
        WebDriver d = driver();

        Assert.assertEquals(d.findElement(By.xpath("//td[text()='TCS']/parent::tr")).getAttribute("id"), "driveRow-1");
        Assert.assertEquals(d.findElement(By.xpath("//td[text()='TCS']/ancestor::table")).getAttribute("id"), "drivesTable");
        Assert.assertEquals(d.findElement(By.xpath("//td[text()='TCS']/following-sibling::td[2]")).getText(), "CSE");
        Assert.assertEquals(d.findElement(By.xpath("//td[text()='Software Engineer']/preceding-sibling::td")).getText(), "TCS");
        Assert.assertEquals(d.findElement(By.xpath("//tr[@id='driveRow-1']/child::td[1]")).getText(), "TCS");
        Assert.assertEquals(d.findElement(By.xpath("//tr[@id='driveRow-1']/following::tr[1]/td[1]")).getText(), "Infosys");
        Assert.assertEquals(d.findElement(By.xpath("//tr[@id='driveRow-2']/preceding::tr[1]")).getAttribute("id"), "driveRow-1");
        Assert.assertTrue(d.findElements(By.xpath("//tr[@id='driveRow-1']/descendant::button")).size() >= 2);
    }

    @Test(groups = "regression")
    public void dynamicXPath() {
        loginAsStudent();
        // Ids that contain the database id: built at runtime from a variable
        int driveId = 3;
        String company = driver().findElement(By.xpath("//tr[@id='driveRow-" + driveId + "']/td[@class='company']")).getText();
        Assert.assertEquals(company, "Wipro");

        List<?> applyButtons = driver().findElements(By.xpath("//button[starts-with(@id,'applyBtn-')]"));
        List<?> companyLinks = driver().findElements(By.xpath("//a[contains(@id,'companyLink-')]"));
        Assert.assertEquals(applyButtons.size(), companyLinks.size(), "One Apply button and one Company link per row");
    }

    @Test(groups = "regression")
    public void cssSelectors() {
        loginAsStudent();
        WebDriver d = driver();

        Assert.assertTrue(d.findElement(By.cssSelector("#drivesTable")).isDisplayed());                       // #id
        Assert.assertEquals(d.findElement(By.cssSelector(".nav__link.active")).getText(), "Drives");          // .class.class
        Assert.assertEquals(d.findElement(By.cssSelector("select[id='branchFilter']")).getTagName(), "select"); // [attr=value]
        int rows = d.findElements(By.cssSelector("tr[id^='driveRow-']")).size();                             // starts with
        Assert.assertEquals(d.findElements(By.cssSelector("a[id*='companyLink']")).size(), rows);             // contains
        Assert.assertEquals(d.findElement(By.cssSelector("#drivesTable tbody tr:nth-child(2) td.company")).getText(), "Infosys");
        Assert.assertEquals(d.findElement(By.cssSelector("#drivesTable > thead > tr > th:first-child")).getText(), "Company");
        Assert.assertEquals(d.findElements(By.cssSelector("#drivesTable th")).size(), 6);
    }
}
