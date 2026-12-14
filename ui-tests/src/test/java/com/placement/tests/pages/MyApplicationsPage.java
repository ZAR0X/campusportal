package com.placement.tests.pages;

import com.placement.tests.utils.WaitUtils;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class MyApplicationsPage extends AppShellPage {

    public MyApplicationsPage(WebDriver driver) {
        super(driver);
    }

    public MyApplicationsPage open() {
        driver.get(baseUrl + "/my-applications.html");
        return waitUntilLoaded();
    }

    public MyApplicationsPage waitUntilLoaded() {
        wait.until(ExpectedConditions.urlContains("my-applications.html"));
        wait.until(d -> !d.findElements(By.cssSelector("#myAppsTable tbody tr")).isEmpty()
                || d.findElement(By.id("noApps")).isDisplayed());
        return this;
    }

    /** Status of the application for a company: XPath axis following-sibling from the company cell. */
    public String statusFor(String company) {
        return driver.findElement(By.xpath(
                "//table[@id='myAppsTable']//td[@class='company' and text()='" + company + "']"
                        + "/following-sibling::td[contains(@class,'status')]")).getText();
    }

    public boolean hasRow(String applicationId) {
        return !driver.findElements(By.id("appRow-" + applicationId)).isEmpty();
    }

    /** Clicks Withdraw and returns the JavaScript confirm alert. */
    public Alert clickWithdraw(String applicationId) {
        click(byId("withdrawBtn-" + applicationId));
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    public void waitForRowToDisappear(String applicationId) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("appRow-" + applicationId)));
    }

    public String message() { return textOf(byId("appsMsg")); }
}
