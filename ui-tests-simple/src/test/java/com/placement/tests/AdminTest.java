package com.placement.tests;

import io.github.cdimascio.dotenv.Dotenv;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * Admin (placement officer) flows: login, add a drive, view applicants and shortlist one.
 * Site URL and logins come from ui-tests/.env (TEST_ENV=local or deployed).
 */
public class AdminTest {

    private static final Dotenv ENV = Dotenv.configure().ignoreIfMissing().load();

    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl;

    /** A value from .env; -DKEY=value on the command line overrides it. */
    static String env(String key) {
        String value = System.getProperty(key, ENV.get(key, ""));
        if (value.isBlank()) throw new IllegalStateException(key + " is missing in ui-tests/.env");
        return value.trim();
    }

    /** LOCAL_URL or DEPLOYED_URL, picked by TEST_ENV. */
    static String siteUrl() {
        String url = env(env("TEST_ENV").toUpperCase() + "_URL");
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    @BeforeMethod
    public void setUp() {
        baseUrl = siteUrl();
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("HEADLESS", ENV.get("HEADLESS", "false")))) {
            options.addArguments("--headless=new", "--window-size=1440,900");
        }
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    /** Logs in as the admin from .env and waits for the drives table on admin.html. */
    private void loginAsAdmin() {
        driver.get(baseUrl + "/index.html");
        driver.findElement(By.id("loginEmail")).sendKeys(env("ADMIN_EMAIL"));
        driver.findElement(By.id("loginPassword")).sendKeys(env("ADMIN_PASSWORD"));
        driver.findElement(By.id("loginBtn")).click();
        wait.until(ExpectedConditions.urlContains("admin.html"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#adminDrivesTable tbody tr")));
    }

    @Test(priority = 1)
    public void adminLoginOpensPlacementOffice() {
        loginAsAdmin();
        Assert.assertEquals(driver.findElement(By.id("userRole")).getText(), "Placement officer");
        Assert.assertEquals(driver.findElement(By.id("adminHeading")).getText(), "Drives and applicants");
    }

    @Test(priority = 2)
    public void addNewDrive() {
        String company = "Zoho " + System.currentTimeMillis();
        loginAsAdmin();

        driver.findElement(By.id("driveCompany")).sendKeys(company);
        driver.findElement(By.id("driveRole")).sendKeys("QA Engineer");
        new Select(driver.findElement(By.id("driveBranch"))).selectByValue("CSE");
        driver.findElement(By.id("drivePackage")).sendKeys("8.5");
        // Date inputs differ between browsers, so the value is set with JavaScript
        ((JavascriptExecutor) driver).executeScript("arguments[0].value = '2027-04-30';",
                driver.findElement(By.id("driveLastDate")));
        driver.findElement(By.id("driveDescription")).sendKeys("Manual and automation testing with Selenium.");
        driver.findElement(By.id("addDriveBtn")).click();

        wait.until(ExpectedConditions.textToBe(By.id("adminMsg"), "Drive added successfully"));
        // Explicit wait until the new drive shows in the table
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table[@id='adminDrivesTable']//td[text()='" + company + "']")));
    }

    @Test(priority = 3)
    public void shortlistAnApplicant() {
        loginAsAdmin();
        Select driveSelect = new Select(driver.findElement(By.id("applicantDriveSelect")));
        int options = driveSelect.getOptions().size();

        // Go through the drives until one has an applicant that can be shortlisted
        for (int i = 1; i < options; i++) {
            List<WebElement> oldRows = driver.findElements(By.cssSelector("#applicantsTable tbody tr"));
            driveSelect.selectByIndex(i);
            if (oldRows.isEmpty()) {
                wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#applicantsTable tbody tr")));
            } else {
                wait.until(ExpectedConditions.stalenessOf(oldRows.get(0)));   // table was re-drawn
            }

            List<WebElement> buttons = driver.findElements(By.cssSelector("button[id^='shortlistBtn-']"));
            if (!buttons.isEmpty()) {
                String appId = buttons.get(0).getAttribute("id").replace("shortlistBtn-", "");
                buttons.get(0).click();
                wait.until(ExpectedConditions.textToBe(By.id("appStatus-" + appId), "SHORTLISTED"));
                Assert.assertEquals(driver.findElement(By.id("applicantsMsg")).getText(), "Applicant shortlisted");
                return;
            }
        }
        throw new SkipException("No applicant with status APPLIED left. Re-run database/seed.sql to reset the data.");
    }

    @Test(priority = 4)
    public void adminLogout() {
        loginAsAdmin();
        driver.findElement(By.id("logoutBtn")).click();
        wait.until(ExpectedConditions.urlContains("index.html"));
    }
}
