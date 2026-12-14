package com.placement.tests.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;

/**
 * Creates a browser by name (cross-browser testing).
 * Selenium Manager (built into Selenium 4) downloads the matching driver, so no driver .exe is needed.
 */
public final class DriverFactory {

    private DriverFactory() { }

    public static WebDriver create(String browser, boolean headless) {
        return switch (browser.toLowerCase()) {
            case "chrome" -> {
                ChromeOptions o = new ChromeOptions();
                if (headless) o.addArguments("--headless=new", "--window-size=1440,900");
                yield new ChromeDriver(o);
            }
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("-headless");
                yield new FirefoxDriver(o);
            }
            case "edge" -> {
                EdgeOptions o = new EdgeOptions();
                if (headless) o.addArguments("--headless=new", "--window-size=1440,900");
                yield new EdgeDriver(o);
            }
            // Safari has no headless mode; run "safaridriver --enable" once first.
            case "safari" -> new SafariDriver();
            default -> throw new IllegalArgumentException("Unknown browser: " + browser);
        };
    }
}
