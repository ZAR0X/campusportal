package com.placement.tests.base;

import com.placement.tests.driver.DriverFactory;
import com.placement.tests.driver.DriverManager;
import com.placement.tests.pages.DrivesPage;
import com.placement.tests.pages.LoginPage;
import com.placement.tests.utils.Config;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.time.Duration;

/**
 * Every test class extends this. Before each test it opens a fresh browser,
 * after each test it closes it. The browser comes from testng.xml (<parameter name="browser">)
 * or from -Dbrowser=..., default chrome.
 */
public class BaseTest {

    protected final Logger log = LogManager.getLogger(getClass());
    protected final String baseUrl = Config.get("baseUrl");

    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void setUp(@Optional("") String xmlBrowser) {
        String browser = xmlBrowser.isBlank() ? System.getProperty("browser", "chrome") : xmlBrowser;
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        log.debug("Launching {} (headless={})", browser, headless);
        WebDriver driver = DriverFactory.create(browser, headless);
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        // No implicit wait by default: the framework uses explicit waits (mixing both gives odd timings).
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        DriverManager.set(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.get();
    }

    protected WebDriverWait explicitWait() {
        return new WebDriverWait(driver(), Duration.ofSeconds(Config.timeout()));
    }

    protected LoginPage openLogin() {
        return new LoginPage(driver()).open();
    }

    protected DrivesPage loginAsStudent() {
        openLogin().loginAs(Config.get("student.email"), Config.get("student.password"));
        return new DrivesPage(driver()).waitUntilLoaded();
    }
}
