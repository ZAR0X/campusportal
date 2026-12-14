package com.placement.tests.tests;

import com.placement.tests.base.BaseTest;
import com.placement.tests.utils.JsUtils;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * Syllabus topics the portal does not need: drag and drop, multi-select, static table, simple alert
 * and prompt, double/right click, keyboard modifiers, nested frames, hidden elements.
 * Runs on src/test/resources/practice/widgets.html (part of the test project, not of the app).
 */
public class PracticeWidgetsTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)   // runs after BaseTest.setUp (parent first)
    public void openPracticePage() {
        driver().get(getClass().getClassLoader().getResource("practice/widgets.html").toString());
    }

    @Test(groups = "widgets")
    public void dragAndDrop() {
        WebElement source = driver().findElement(By.id("draggable"));
        WebElement target = driver().findElement(By.id("dropzone"));
        new Actions(driver()).dragAndDrop(source, target).perform();
        Assert.assertEquals(target.getText(), "Dropped!");
    }

    @Test(groups = "widgets")
    public void dragStepByStep() {
        WebElement source = driver().findElement(By.id("draggable"));
        WebElement target = driver().findElement(By.id("dropzone"));
        new Actions(driver())
                .clickAndHold(source)
                .moveToElement(target)
                .release()
                .perform();
        Assert.assertTrue(target.getAttribute("class").contains("dropped"));
    }

    @Test(groups = "widgets")
    public void multiSelectDropdown() {
        Select skills = new Select(driver().findElement(By.id("skills")));
        Assert.assertTrue(skills.isMultiple());

        skills.selectByVisibleText("Java");
        skills.selectByValue("selenium");
        skills.selectByIndex(3);   // TestNG
        List<String> selected = new ArrayList<>();
        for (WebElement o : skills.getAllSelectedOptions()) selected.add(o.getText());
        Assert.assertEquals(selected, List.of("Java", "Selenium", "TestNG"));

        skills.deselectByValue("selenium");
        Assert.assertEquals(skills.getAllSelectedOptions().size(), 2);
        skills.deselectAll();
        Assert.assertTrue(skills.getAllSelectedOptions().isEmpty());
    }

    @Test(groups = "widgets")
    public void staticTableTraversal() {
        List<WebElement> rows = driver().findElements(By.xpath("//table[@id='staticTable']/tbody/tr"));
        int columns = driver().findElements(By.xpath("//table[@id='staticTable']/thead/tr/th")).size();
        Assert.assertEquals(rows.size(), 4);
        Assert.assertEquals(columns, 3);

        String topName = "";
        double topCgpa = 0;
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            double cgpa = Double.parseDouble(cells.get(2).getText());
            if (cgpa > topCgpa) {
                topCgpa = cgpa;
                topName = cells.get(0).getText();
            }
        }
        Assert.assertEquals(topName, "Priya");
    }

    @Test(groups = "widgets")
    public void simpleAlertAndPrompt() {
        driver().findElement(By.id("alertBtn")).click();
        Alert alert = explicitWait().until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alert.getText(), "Hello from a simple alert");
        alert.accept();

        driver().findElement(By.id("promptBtn")).click();
        Alert prompt = explicitWait().until(ExpectedConditions.alertIsPresent());
        prompt.sendKeys("Aarav");
        prompt.accept();
        Assert.assertEquals(driver().findElement(By.id("promptResult")).getText(), "You typed: Aarav");
    }

    @Test(groups = "widgets")
    public void doubleAndRightClick() {
        Actions actions = new Actions(driver());
        actions.doubleClick(driver().findElement(By.id("dblClickBtn"))).perform();
        Assert.assertEquals(driver().findElement(By.id("mouseResult")).getText(), "Double clicked");

        actions.contextClick(driver().findElement(By.id("rightClickBtn"))).perform();
        Assert.assertEquals(driver().findElement(By.id("mouseResult")).getText(), "Right clicked");
    }

    @Test(groups = "widgets")
    public void keyboardModifiers() {
        WebElement input = driver().findElement(By.id("keysInput"));
        new Actions(driver())
                .click(input)
                .keyDown(Keys.SHIFT).sendKeys("selenium").keyUp(Keys.SHIFT)
                .sendKeys(" testng")
                .perform();
        Assert.assertEquals(input.getAttribute("value"), "SELENIUM testng");
    }

    @Test(groups = "widgets")
    public void nestedFrames() {
        driver().switchTo().frame("outerFrame");
        Assert.assertEquals(driver().findElement(By.id("outerTitle")).getText(), "Outer frame");
        driver().switchTo().frame("innerFrame");
        Assert.assertEquals(driver().findElement(By.id("innerText")).getText(), "Inner frame");
        driver().switchTo().parentFrame();     // back to the outer frame
        Assert.assertEquals(driver().findElement(By.id("outerTitle")).getText(), "Outer frame");
        driver().switchTo().defaultContent();  // back to the page
        Assert.assertTrue(driver().findElement(By.id("skills")).isDisplayed());
    }

    @Test(groups = "widgets")
    public void hiddenElementWithJavaScript() {
        WebElement hidden = driver().findElement(By.id("hiddenText"));
        Assert.assertFalse(hidden.isDisplayed());
        Assert.assertEquals(hidden.getText(), "", "getText() is empty for hidden elements");
        Assert.assertEquals(JsUtils.hiddenText(driver(), hidden), "Text hidden with display:none");
    }
}
