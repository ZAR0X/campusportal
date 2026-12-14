package com.placement.tests;

import io.github.cdimascio.dotenv.Dotenv;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * Student (user) flows: register, login, drives table, filters, iframe, new window,
 * hover and scroll, apply and withdraw.
 * Site URL and logins come from ui-tests/.env (TEST_ENV=local or deployed).
 */
public class UserTest {

    private static final Dotenv ENV = Dotenv.configure().ignoreIfMissing().load();

    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl;
    private String appliedCompany;   // set by applyToDrive, used by withdrawApplication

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

    // ---------- helpers ----------

    private void open(String page) {
        driver.get(baseUrl + "/" + page);
    }

    private void login(String email, String password) {
        open("index.html");
        driver.findElement(By.id("loginEmail")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys(password);
        driver.findElement(By.id("loginBtn")).click();
    }

    /** Logs in as the student from .env and waits for the drives table to load. */
    private void loginAsStudent() {
        login(env("STUDENT_EMAIL"), env("STUDENT_PASSWORD"));
        wait.until(ExpectedConditions.urlContains("drives.html"));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#drivesTable tbody tr")));
    }

    private List<WebElement> driveRows() {
        return driver.findElements(By.cssSelector("#drivesTable tbody tr"));
    }

    /** "driveRow-3" -> "3" */
    private String firstDriveId() {
        return driveRows().get(0).getAttribute("id").replace("driveRow-", "");
    }

    // ---------- registration ----------

    @Test(priority = 1)
    public void registerNewStudent() {
        open("register.html");
        driver.findElement(By.id("regName")).sendKeys("Test Student");
        driver.findElement(By.id("regEmail")).sendKeys("student" + System.currentTimeMillis() + "@test.com");
        driver.findElement(By.id("regPassword")).sendKeys("test123");
        new Select(driver.findElement(By.id("regBranch"))).selectByVisibleText("IT");
        driver.findElement(By.id("regTerms")).click();
        driver.findElement(By.id("registerBtn")).click();

        wait.until(ExpectedConditions.textToBe(By.id("regMsg"), "Registration successful. Please log in."));
    }

    @Test(priority = 2)
    public void registerWithoutTermsShowsError() {
        open("register.html");
        driver.findElement(By.id("regName")).sendKeys("No Terms");
        driver.findElement(By.id("regEmail")).sendKeys("noterms@test.com");
        driver.findElement(By.id("regPassword")).sendKeys("test123");
        new Select(driver.findElement(By.id("regBranch"))).selectByValue("CSE");
        driver.findElement(By.id("registerBtn")).click();

        Assert.assertFalse(driver.findElement(By.id("regTerms")).isSelected());
        Assert.assertEquals(driver.findElement(By.id("regMsg")).getText(), "Please accept the terms");
    }

    // ---------- login ----------

    @Test(priority = 3)
    public void loginWithWrongPasswordShowsError() {
        login(env("STUDENT_EMAIL"), "wrongPassword");
        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("loginError"))).getText();
        Assert.assertEquals(error, "Invalid email or password");
        Assert.assertTrue(driver.getCurrentUrl().contains("index.html"), "Should stay on the login page");
    }

    @Test(priority = 4)
    public void loginShowsStudentName() {
        loginAsStudent();
        wait.until(ExpectedConditions.textToBe(By.id("welcomeUser"), env("STUDENT_NAME")));
        Assert.assertEquals(driver.findElement(By.cssSelector(".nav__link.active")).getText(), "Drives");
    }

    // ---------- drives page ----------

    @Test(priority = 5)
    public void drivesTableLoads() {
        loginAsStudent();
        List<WebElement> headers = driver.findElements(By.xpath("//table[@id='drivesTable']/thead/tr/th"));
        Assert.assertEquals(headers.get(0).getText(), "Company");

        List<WebElement> rows = driveRows();
        Assert.assertEquals(driver.findElement(By.id("driveCount")).getText(), String.valueOf(rows.size()));
        for (WebElement row : rows) {
            Assert.assertFalse(row.findElement(By.className("company")).getText().isBlank(), "Company should not be empty");
        }
    }

    @Test(priority = 6)
    public void filterDrivesByBranch() {
        loginAsStudent();
        new Select(driver.findElement(By.id("branchFilter"))).selectByVisibleText("ECE");

        // Wait until the table shows only ECE drives
        wait.until(d -> {
            List<WebElement> cells = d.findElements(By.cssSelector("#drivesTable tbody td.branch"));
            return !cells.isEmpty() && cells.stream().allMatch(c -> c.getText().equals("ECE"));
        });
    }

    @Test(priority = 7)
    public void jobDescriptionInIframe() {
        loginAsStudent();
        String id = firstDriveId();
        String company = driveRows().get(0).findElement(By.className("company")).getText();
        driver.findElement(By.id("jdBtn-" + id)).click();

        driver.switchTo().frame("jdFrame");
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("jdTitle"), company));
        Assert.assertFalse(driver.findElement(By.id("jdDescription")).getText().isBlank());
        driver.switchTo().defaultContent();
        Assert.assertTrue(driver.findElement(By.id("drivesTable")).isDisplayed());
    }

    @Test(priority = 8)
    public void companyProfileInNewWindow() {
        loginAsStudent();
        String id = firstDriveId();
        String company = driveRows().get(0).findElement(By.className("company")).getText();
        String mainWindow = driver.getWindowHandle();

        driver.findElement(By.id("companyLink-" + id)).click();
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(mainWindow)) driver.switchTo().window(handle);
        }
        wait.until(ExpectedConditions.textToBe(By.id("companyName"), company));

        driver.close();
        driver.switchTo().window(mainWindow);
        Assert.assertTrue(driver.getCurrentUrl().contains("drives.html"));
    }

    @Test(priority = 9)
    public void hoverShowsQuickViewAndTableScrolls() {
        loginAsStudent();
        String id = firstDriveId();
        WebElement quickLink = driver.findElement(By.id("quickLink-" + id));
        Assert.assertFalse(quickLink.isDisplayed(), "Hidden before hover");

        new Actions(driver).moveToElement(driver.findElement(By.id("driveRow-" + id))).perform();
        wait.until(ExpectedConditions.visibilityOf(quickLink));

        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebElement wrap = driver.findElement(By.id("drivesTableWrap"));
        js.executeScript("arguments[0].scrollTop = arguments[0].scrollHeight;", wrap);
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
        Assert.assertTrue(driver.findElement(By.id("jdFrame")).isDisplayed());
    }

    // ---------- apply and withdraw ----------

    @Test(priority = 10)
    public void applyToDrive() {
        loginAsStudent();
        // First drive the student can still apply to (button text "Apply")
        WebElement apply = driver.findElement(By.xpath("//button[starts-with(@id,'applyBtn-') and text()='Apply']"));
        appliedCompany = apply.findElement(By.xpath("./ancestor::tr/td[@class='company']")).getText();
        String buttonId = apply.getAttribute("id");
        apply.click();

        wait.until(ExpectedConditions.textToBe(By.id(buttonId), "Applied"));
        Assert.assertEquals(driver.findElement(By.id("drivesMsg")).getText(), "Applied successfully");

        driver.findElement(By.linkText("My applications")).click();
        WebElement status = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(
                "//table[@id='myAppsTable']//td[@class='company' and text()='" + appliedCompany + "']"
                        + "/following-sibling::td[contains(@class,'status')]")));
        Assert.assertEquals(status.getText(), "APPLIED");
    }

    @Test(priority = 11, dependsOnMethods = "applyToDrive")
    public void withdrawApplication() {
        loginAsStudent();
        open("my-applications.html");
        By withdrawBtn = By.xpath("//td[@class='company' and text()='" + appliedCompany + "']"
                + "/ancestor::tr//button[starts-with(@id,'withdrawBtn-')]");
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(withdrawBtn));
        String rowId = button.findElement(By.xpath("./ancestor::tr")).getAttribute("id");
        button.click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "Are you sure you want to withdraw this application?");
        alert.accept();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id(rowId)));
        Assert.assertEquals(driver.findElement(By.id("appsMsg")).getText(), "Application withdrawn");
    }

    // ---------- access ----------

    @Test(priority = 12)
    public void studentCannotOpenAdminPage() {
        loginAsStudent();
        open("admin.html");
        wait.until(ExpectedConditions.urlContains("drives.html"));
    }
}
