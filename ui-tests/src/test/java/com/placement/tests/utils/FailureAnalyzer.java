package com.placement.tests.utils;

import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.NoSuchFrameException;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriverException;

/**
 * Smart failure analysis: sorts a failure into a likely cause and a hint, so the report says
 * more than just "failed". Rule-based (a starting point for AI-assisted analysis).
 */
public final class FailureAnalyzer {

    private FailureAnalyzer() { }

    public record Analysis(String category, String hint) { }

    public static Analysis analyze(Throwable t) {
        if (t == null) return new Analysis("UNKNOWN", "No exception recorded");
        if (t instanceof AssertionError) {
            return new Analysis("PRODUCT_BUG", "The app behaved differently from the expected result: check the feature");
        }
        if (t instanceof NoSuchElementException) {
            return new Analysis("LOCATOR_CHANGED", "Element not found: the page or its id may have changed");
        }
        if (t instanceof TimeoutException) {
            return new Analysis("SLOW_OR_MISSING_DATA", "Waited too long: backend down, slow API or data missing");
        }
        if (t instanceof StaleElementReferenceException) {
            return new Analysis("FLAKY_DOM_REFRESH", "The table re-rendered while reading it: re-find the element");
        }
        if (t instanceof NoAlertPresentException || t instanceof NoSuchFrameException || t instanceof NoSuchWindowException) {
            return new Analysis("CONTEXT_SWITCH", "Expected alert, frame or window was not there");
        }
        if (t instanceof WebDriverException && String.valueOf(t.getMessage()).contains("ERR_CONNECTION_REFUSED")) {
            return new Analysis("ENVIRONMENT", "Frontend server is not running on the base URL");
        }
        if (String.valueOf(t.getMessage()).contains("Communications link failure") || t.getClass().getName().contains("SQL")) {
            return new Analysis("ENVIRONMENT", "Database not reachable or DB_PASSWORD wrong");
        }
        return new Analysis("OTHER", t.getClass().getSimpleName());
    }
}
