package com.placement.tests.pages;

import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.How;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

    @FindBy(id = "loginEmail") private WebElement email;
    @FindBy(how = How.NAME, using = "password") private WebElement password;   // located by name
    @FindBy(id = "loginBtn") private WebElement loginButton;
    @FindBy(id = "loginError") private WebElement error;
    @FindBy(linkText = "Create an account") private WebElement registerLink;
    @FindBy(css = ".login__title") private WebElement headline;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(baseUrl + "/index.html");
        wait.until(ExpectedConditions.visibilityOf(email));
        return this;
    }

    public void loginAs(String userEmail, String userPassword) {
        type(email, userEmail);
        type(password, userPassword);
        click(loginButton);
    }

    /** Fills the form with the keyboard only: TAB to move, ENTER to submit (Actions keyboard events). */
    public void loginWithKeyboard(String userEmail, String userPassword) {
        email.click();
        new Actions(driver)
                .sendKeys(userEmail)
                .sendKeys(Keys.TAB)
                .sendKeys(userPassword)
                .sendKeys(Keys.ENTER)
                .perform();
    }

    public String errorText() { return textOf(error); }

    public RegisterPage goToRegister() {
        click(registerLink);
        return new RegisterPage(driver);
    }

    public String headline() { return headline.getText(); }

    public WebElement emailField() { return email; }

    public WebElement passwordField() { return password; }

    public WebElement loginButton() { return loginButton; }
}
