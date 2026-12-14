package com.placement.tests.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** The jd.html page shown inside the drives page iframe. Only use while switched into the frame. */
public class JobDescriptionFrame extends BasePage {

    public JobDescriptionFrame(WebDriver driver) {
        super(driver);
    }

    public String waitForTitle(String expected) {
        wait.until(ExpectedConditions.textToBe(By.id("jdTitle"), expected));
        return driver.findElement(By.id("jdTitle")).getText();
    }

    public String description() {
        return driver.findElement(By.tagName("p")).getText();   // located by tag name
    }
}
