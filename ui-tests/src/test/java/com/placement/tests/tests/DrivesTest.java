package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.pages.CompanyPage;
import com.placement.tests.pages.DrivesPage;
import com.placement.tests.pages.JobDescriptionFrame;
import com.placement.tests.utils.DBUtil;
import com.placement.tests.utils.JsUtils;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;
import java.util.Set;

public class DrivesTest extends BaseTest {

    // TC04: table loads every drive: rows traversed and counted, compared with the database
    @Test(groups = {"smoke", "regression", "db"})
    public void tc04_drivesTableLoads() {
        DrivesPage page = loginAsStudent();

        Assert.assertEquals(page.headerTexts(),
                List.of("Company", "Role", "Branch", "Package (LPA)", "Last date", "Actions"));
        int expected = DBUtil.count("SELECT COUNT(*) FROM drives");
        Assert.assertEquals(page.rowCount(), expected, "Table rows should match drives in the database");
        Assert.assertEquals(page.shownCount(), expected, "The 'Showing N drives' text");

        for (String company : page.columnValues("company")) {
            Assert.assertFalse(company.isBlank(), "Company should not be empty");
        }
        // Row 1, column 1 by dynamic XPath, checked against the DB
        Assert.assertEquals(page.cell(1, 1), DBUtil.value("SELECT company FROM drives ORDER BY id LIMIT 1"));
    }

    // TC05: filter by branch (data-driven: one run per branch)
    @DataProvider(name = "branches")
    public Object[][] branches() {
        return new Object[][] {{"CSE"}, {"IT"}, {"ECE"}, {"MECH"}};
    }

    @Test(dataProvider = "branches", groups = {"regression", "db"})
    public void tc05_filterByBranch(String branch) {
        DrivesPage page = loginAsStudent();
        int expected = DBUtil.count("SELECT COUNT(*) FROM drives WHERE branch = ?", branch);
        page.filterByBranch(branch, expected);

        Assert.assertEquals(page.branchSelect().getFirstSelectedOption().getText(), branch);
        for (String b : page.columnValues("branch")) Assert.assertEquals(b, branch);
    }

    // Company dropdown is filled from the API (dynamic options)
    @Test(groups = "regression")
    public void filterByCompany() {
        DrivesPage page = loginAsStudent();
        page.filterByCompany("Wipro");
        Assert.assertEquals(page.columnValues("company"), List.of("Wipro"));
    }

    // TC08: job description inside the iframe (switch by WebElement, by name, back to parent)
    @Test(groups = {"smoke", "regression"})
    public void tc08_viewJobDescriptionInIframe() {
        DrivesPage page = loginAsStudent();
        page.viewJd(1);

        driver().switchTo().frame(page.jdFrameElement());          // switch by WebElement
        JobDescriptionFrame jd = new JobDescriptionFrame(driver());
        Assert.assertEquals(jd.waitForTitle("TCS - Software Engineer"), "TCS - Software Engineer");
        Assert.assertTrue(jd.description().contains("Core Java"), "Description: " + jd.description());
        driver().switchTo().defaultContent();

        page.viewJd(2);
        driver().switchTo().frame("jdFrame");                      // switch by name / id
        Assert.assertEquals(new JobDescriptionFrame(driver()).waitForTitle("Infosys - Systems Engineer"),
                "Infosys - Systems Engineer");
        driver().switchTo().parentFrame();
        Assert.assertTrue(page.isSidebarDisplayed(), "Back on the main page");
    }

    // TC09: company profile opens in a new window; soft assertions check every fact
    @Test(groups = {"smoke", "regression"})
    public void tc09_companyProfileInNewWindow() {
        DrivesPage page = loginAsStudent();
        String mainWindow = driver().getWindowHandle();

        Assert.assertEquals(page.companyLink(2).getAttribute("target"), "_blank");
        page.companyLink(2).click();
        explicitWait().until(ExpectedConditions.numberOfWindowsToBe(2));

        Set<String> handles = driver().getWindowHandles();
        for (String handle : handles) {
            if (!handle.equals(mainWindow)) driver().switchTo().window(handle);
        }
        CompanyPage company = new CompanyPage(driver()).waitForCompany("Infosys");

        SoftAssert soft = new SoftAssert();   // checks everything, reports all failures at the end
        soft.assertEquals(company.name(), "Infosys");
        soft.assertEquals(company.role(), "Systems Engineer");
        soft.assertEquals(company.branch(), "IT");
        soft.assertEquals(company.packageLpa(), "6.5");
        soft.assertEquals(company.lastDate(), "2027-02-10");
        soft.assertTrue(company.title().startsWith("Infosys"), "Window title");
        soft.assertAll();

        driver().close();
        driver().switchTo().window(mainWindow);
        Assert.assertTrue(driver().getCurrentUrl().contains("drives.html"));
    }

    // Opening a new tab from Selenium itself (WindowType.TAB)
    @Test(groups = "regression")
    public void openCompanyInNewTab() {
        loginAsStudent();
        String main = driver().getWindowHandle();
        driver().switchTo().newWindow(WindowType.TAB);
        driver().get(baseUrl + "/company.html?driveId=1");
        Assert.assertEquals(new CompanyPage(driver()).waitForCompany("TCS").name(), "TCS");
        Assert.assertEquals(driver().getWindowHandles().size(), 2);
        driver().close();
        driver().switchTo().window(main);
    }

    // TC12: hover shows a hidden link (Actions); scroll table and page (JavaScriptExecutor)
    @Test(groups = {"smoke", "regression"})
    public void tc12_hoverAndScroll() {
        DrivesPage page = loginAsStudent();

        WebElement quickLink = page.quickLink(1);
        Assert.assertFalse(quickLink.isDisplayed(), "Link is hidden before hover");
        page.hoverRow(1);
        explicitWait().until(ExpectedConditions.visibilityOf(quickLink));
        Assert.assertTrue(quickLink.isDisplayed(), "Link is visible on hover");

        Assert.assertTrue(page.scrollTableToBottom() > 0, "Table should be scrolled down");
        JsUtils.scrollPageToBottom(driver());
        Assert.assertTrue(JsUtils.pageScrollY(driver()) > 0, "Page should be scrolled down");
        Assert.assertTrue(page.jdFrameElement().isDisplayed());
    }

    // JavaScriptExecutor click on a hidden element (a normal click() would fail)
    @Test(groups = "regression")
    public void jsClickOnHiddenQuickLink() {
        DrivesPage page = loginAsStudent();
        WebElement hidden = page.quickLink(3);
        Assert.assertFalse(hidden.isDisplayed());
        Assert.assertEquals(JsUtils.hiddenText(driver(), hidden), "Quick view", "Text of a hidden element");

        JsUtils.click(driver(), hidden);
        driver().switchTo().frame(0);                               // switch by index
        Assert.assertEquals(new JobDescriptionFrame(driver()).waitForTitle("Wipro - Project Engineer"),
                "Wipro - Project Engineer");
        driver().switchTo().defaultContent();
    }
}
