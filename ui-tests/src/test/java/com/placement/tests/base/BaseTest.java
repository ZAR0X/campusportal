package com.placement.tests.base;

import com.placement.tests.utils.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/** Launches Chrome before each test and closes it after. Run headless with -Dheadless=true. */
public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected final String baseUrl = Config.get("baseUrl");

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new", "--window-size=1366,900");
        }
        driver = new ChromeDriver(options);   // Selenium Manager downloads the driver
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) driver.quit();
    }

    public WebDriver getDriver() {
        return driver;
    }

    /** Opens a page of the frontend, e.g. open("drives.html"). */
    protected void open(String page) {
        driver.get(baseUrl + "/" + page);
    }

    /** Logs in through the UI and waits for the landing page. */
    protected void login(String email, String password) {
        open("index.html");
        driver.findElement(By.id("loginEmail")).sendKeys(email);
        driver.findElement(By.id("loginPassword")).sendKeys(password);
        driver.findElement(By.id("loginBtn")).click();
    }

    protected void loginAsStudent() {
        login(Config.get("student.email"), Config.get("student.password"));
        wait.until(ExpectedConditions.urlContains("drives.html"));
    }

    protected void loginAsAdmin() {
        login(Config.get("admin.email"), Config.get("admin.password"));
        wait.until(ExpectedConditions.urlContains("admin.html"));
    }

    /** Waits until the table body has at least one row (data comes from the API). */
    protected void waitForRows(String tableId) {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#" + tableId + " tbody tr")));
    }
}
