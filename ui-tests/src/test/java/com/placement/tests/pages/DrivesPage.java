package com.placement.tests.pages;

import com.placement.tests.utils.JsUtils;
import com.placement.tests.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;

public class DrivesPage extends AppShellPage {

    private static final By ROWS = By.cssSelector("#drivesTable tbody tr");

    @FindBy(id = "drivesTable") private WebElement table;
    @FindBy(css = "#drivesTable tbody tr") private List<WebElement> rows;
    @FindBy(xpath = "//table[@id='drivesTable']/thead/tr/th") private List<WebElement> headers;
    @FindBy(id = "branchFilter") private WebElement branchFilter;
    @FindBy(id = "companyFilter") private WebElement companyFilter;
    @FindBy(id = "drivesTableWrap") private WebElement tableWrap;
    @FindBy(id = "drivesMsg") private WebElement message;
    @FindBy(id = "driveCount") private WebElement driveCount;
    @FindBy(id = "jdFrame") private WebElement jdFrame;

    public DrivesPage(WebDriver driver) {
        super(driver);
    }

    public DrivesPage open() {
        driver.get(baseUrl + "/drives.html");
        return waitUntilLoaded();
    }

    /** Waits for the URL and for the API data to finish filling the table. */
    public DrivesPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("drives.html"));
        WaitUtils.waitForStableRowCount(driver, ROWS);
        return this;
    }

    // ---------- web table ----------
    public int rowCount() { return rows.size(); }

    public List<String> headerTexts() {
        List<String> texts = new ArrayList<>();
        for (WebElement th : headers) texts.add(th.getText());
        return texts;
    }

    /** All values of one column, read row by row (column traversal). */
    public List<String> columnValues(String cellClass) {
        List<String> values = new ArrayList<>();
        for (WebElement row : rows) values.add(row.findElement(By.className(cellClass)).getText());
        return values;
    }

    /** One cell by row and column number (1-based), using a dynamic XPath. */
    public String cell(int row, int column) {
        return driver.findElement(By.xpath("//table[@id='drivesTable']/tbody/tr[" + row + "]/td[" + column + "]")).getText();
    }

    public int shownCount() { return Integer.parseInt(driveCount.getText()); }

    // ---------- dropdown filters ----------
    public Select branchSelect() { return new Select(branchFilter); }

    public Select companySelect() { return new Select(companyFilter); }

    public void filterByBranch(String branch, int expectedRows) {
        branchSelect().selectByVisibleText(branch);
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, expectedRows));
    }

    public void filterByCompany(String company) {
        wait.until(d -> companySelect().getOptions().size() > 1);   // options come from the API
        companySelect().selectByValue(company);
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 1));
    }

    // ---------- row actions ----------
    public WebElement applyButton(long driveId) { return byId("applyBtn-" + driveId); }

    public void apply(long driveId) {
        click(applyButton(driveId));
        wait.until(ExpectedConditions.textToBe(By.id("applyBtn-" + driveId), "Applied"));
    }

    public String message() { return textOf(message); }

    public void viewJd(long driveId) { click(byId("jdBtn-" + driveId)); }

    public WebElement companyLink(long driveId) { return byId("companyLink-" + driveId); }

    public WebElement quickLink(long driveId) { return byId("quickLink-" + driveId); }

    public void hoverRow(long driveId) {
        new Actions(driver).moveToElement(byId("driveRow-" + driveId)).perform();
    }

    public WebElement jdFrameElement() { return jdFrame; }

    public long scrollTableToBottom() { return JsUtils.scrollElementToBottom(driver, tableWrap); }
}
