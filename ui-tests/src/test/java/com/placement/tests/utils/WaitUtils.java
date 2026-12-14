package com.placement.tests.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/** Fluent waits and "intelligent" waits used across the framework. */
public final class WaitUtils {

    private WaitUtils() { }

    /** Fluent wait: custom timeout, polling interval and ignored exceptions. */
    public static Wait<WebDriver> fluent(WebDriver driver) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(Config.timeout()))
                .pollingEvery(Duration.ofMillis(250))
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .withMessage("Element did not appear in time");
    }

    public static WebElement fluentFind(WebDriver driver, By locator) {
        return fluent(driver).until(d -> d.findElement(locator));
    }

    /** Waits until the page has finished loading (document.readyState == complete). */
    public static void waitForPageReady(WebDriver driver) {
        fluent(driver).until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    /**
     * Intelligent wait for API-driven tables: waits until there is at least one row and the
     * row count has stayed the same for two polls in a row (the data has stopped arriving).
     */
    public static int waitForStableRowCount(WebDriver driver, By rows) {
        AtomicInteger last = new AtomicInteger(-1);
        return fluent(driver).until(d -> {
            int now = d.findElements(rows).size();
            boolean stable = now > 0 && now == last.get();
            last.set(now);
            return stable ? now : null;
        });
    }
}
