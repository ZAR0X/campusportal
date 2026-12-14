package com.placement.tests.driver;

import org.openqa.selenium.WebDriver;

/** One WebDriver per thread, so tests can run in parallel without sharing a browser. */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() { }

    public static WebDriver get() { return DRIVER.get(); }

    public static void set(WebDriver driver) { DRIVER.set(driver); }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
