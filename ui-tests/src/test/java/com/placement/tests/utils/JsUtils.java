package com.placement.tests.utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** JavaScriptExecutor helpers: scrolling, JS click, reading hidden elements, localStorage. */
public final class JsUtils {

    private JsUtils() { }

    private static JavascriptExecutor js(WebDriver driver) {
        return (JavascriptExecutor) driver;
    }

    public static void scrollIntoView(WebDriver driver, WebElement element) {
        js(driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }

    public static void scrollPageToBottom(WebDriver driver) {
        js(driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    /** Scrolls a scrollable element to its bottom and returns its scrollTop. */
    public static long scrollElementToBottom(WebDriver driver, WebElement element) {
        js(driver).executeScript("arguments[0].scrollTop = arguments[0].scrollHeight;", element);
        return ((Number) js(driver).executeScript("return arguments[0].scrollTop;", element)).longValue();
    }

    public static long pageScrollY(WebDriver driver) {
        return ((Number) js(driver).executeScript("return window.scrollY;")).longValue();
    }

    /** Clicks with JavaScript: works even when the element is hidden or covered. */
    public static void click(WebDriver driver, WebElement element) {
        js(driver).executeScript("arguments[0].click();", element);
    }

    /** getText() returns "" for hidden elements; textContent still has the text. */
    public static String hiddenText(WebDriver driver, WebElement element) {
        return (String) js(driver).executeScript("return arguments[0].textContent;", element);
    }

    public static void setValue(WebDriver driver, WebElement element, String value) {
        js(driver).executeScript("arguments[0].value = arguments[1];", element, value);
    }

    public static String localStorage(WebDriver driver, String key) {
        return (String) js(driver).executeScript("return localStorage.getItem(arguments[0]);", key);
    }

    public static void setLocalStorage(WebDriver driver, String key, String value) {
        js(driver).executeScript("localStorage.setItem(arguments[0], arguments[1]);", key, value);
    }
}
