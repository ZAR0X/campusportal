package com.placement.tests.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class RegisterPage extends BasePage {

    @FindBy(id = "regName") private WebElement name;
    @FindBy(name = "email") private WebElement email;
    @FindBy(id = "regPassword") private WebElement password;
    @FindBy(id = "regBranch") private WebElement branch;
    @FindBy(css = "input#regTerms") private WebElement terms;
    @FindBy(id = "registerBtn") private WebElement registerButton;
    @FindBy(id = "regMsg") private WebElement message;

    public RegisterPage(WebDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.visibilityOf(name));
    }

    public static RegisterPage open(WebDriver driver, String baseUrl) {
        driver.get(baseUrl + "/register.html");
        return new RegisterPage(driver);
    }

    public RegisterPage fill(String fullName, String userEmail, String userPassword, String branchText) {
        type(name, fullName);
        type(email, userEmail);
        type(password, userPassword);
        branchSelect().selectByVisibleText(branchText);
        return this;
    }

    public RegisterPage setTerms(boolean accept) {
        if (terms.isSelected() != accept) terms.click();
        return this;
    }

    public void submit() { click(registerButton); }

    public String message() { return textOf(message); }

    /** Message element's class: "success" or "error". */
    public String messageType() { return message.getAttribute("class"); }

    public Select branchSelect() { return new Select(branch); }

    public WebElement termsCheckbox() { return terms; }
}
