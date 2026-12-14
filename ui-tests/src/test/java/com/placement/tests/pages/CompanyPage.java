package com.placement.tests.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/** company.html, opened in a new window from the drives table. */
public class CompanyPage extends BasePage {

    @FindBy(id = "companyName") private WebElement name;
    @FindBy(id = "companyRole") private WebElement role;
    @FindBy(id = "companyBranch") private WebElement branch;
    @FindBy(id = "companyPackage") private WebElement packageLpa;
    @FindBy(id = "companyLastDate") private WebElement lastDate;

    public CompanyPage(WebDriver driver) {
        super(driver);
    }

    public CompanyPage waitForCompany(String company) {
        wait.until(d -> company.equals(name.getText()));
        return this;
    }

    public String name() { return name.getText(); }
    public String role() { return role.getText(); }
    public String branch() { return branch.getText(); }
    public String packageLpa() { return packageLpa.getText(); }
    public String lastDate() { return lastDate.getText(); }
}
