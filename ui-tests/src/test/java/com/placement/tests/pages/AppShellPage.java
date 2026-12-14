package com.placement.tests.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** The sidebar shared by every logged-in page (brand, navigation, user block, log out). */
public abstract class AppShellPage extends BasePage {

    @FindBy(id = "welcomeUser") private WebElement userName;
    @FindBy(id = "userAvatar") private WebElement avatar;
    @FindBy(id = "userRole") private WebElement userRole;
    @FindBy(id = "logoutBtn") private WebElement logoutButton;
    @FindBy(className = "sidebar") private WebElement sidebar;

    protected AppShellPage(WebDriver driver) {
        super(driver);
    }

    public String userName() { return textOf(userName); }

    public String avatarInitials() { return textOf(avatar); }

    public String userRole() { return userRole.getText(); }

    public boolean isSidebarDisplayed() { return sidebar.isDisplayed(); }

    /** The nav link that has the "active" class. */
    public String activeNavText() {
        return driver.findElement(By.cssSelector(".nav__link.active")).getText();
    }

    public MyApplicationsPage goToMyApplications() {
        click(driver.findElement(By.linkText("My applications")));
        return new MyApplicationsPage(driver).waitUntilLoaded();
    }

    public DrivesPage goToDrives() {
        click(driver.findElement(By.partialLinkText("Drives")));
        return new DrivesPage(driver).waitUntilLoaded();
    }

    public LoginPage logout() {
        textOf(userName);   // the page has finished loading the user
        click(logoutButton);
        wait.until(ExpectedConditions.urlContains("index.html"));
        return new LoginPage(driver);
    }
}
