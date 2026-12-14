package com.placement.tests.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Self-healing element lookup (the idea behind AI "intelligent element identification"),
 * done here with simple rules rather than a trained model:
 *  1. try the primary locator,
 *  2. if it is broken, try the fallback locators in order,
 *  3. remember the locator that worked so later lookups use it first (smart maintenance),
 *  4. write every heal to test-output/healing-log.csv so a person can fix the page object.
 */
public final class SelfHealingLocator {

    private static final Logger LOG = LogManager.getLogger(SelfHealingLocator.class);
    private static final Map<String, By> LEARNED = new ConcurrentHashMap<>();

    private SelfHealingLocator() { }

    public static WebElement find(WebDriver driver, String elementName, By primary, By... fallbacks) {
        By learned = LEARNED.get(elementName);
        if (learned != null) {
            try {
                return driver.findElement(learned);
            } catch (NoSuchElementException ignored) {
                LEARNED.remove(elementName);
            }
        }
        try {
            return driver.findElement(primary);
        } catch (NoSuchElementException primaryFailed) {
            for (By fallback : fallbacks) {
                try {
                    WebElement element = driver.findElement(fallback);
                    LEARNED.put(elementName, fallback);
                    LOG.warn("Self-healed '{}': {} is broken, used {}", elementName, primary, fallback);
                    record(elementName, primary, fallback);
                    return element;
                } catch (NoSuchElementException ignored) {
                    // try the next one
                }
            }
            throw primaryFailed;
        }
    }

    public static By learnedLocator(String elementName) {
        return LEARNED.get(elementName);
    }

    private static synchronized void record(String name, By broken, By used) {
        java.io.File file = new java.io.File("test-output/healing-log.csv");
        file.getParentFile().mkdirs();
        boolean header = !file.exists();
        try (PrintWriter out = new PrintWriter(new FileWriter(file, true))) {
            if (header) out.println("time,element,brokenLocator,usedLocator");
            out.printf("%s,%s,\"%s\",\"%s\"%n", LocalDateTime.now().withNano(0), name, broken, used);
        } catch (IOException e) {
            LOG.error("Could not write healing log", e);
        }
    }
}
