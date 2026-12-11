package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for /login (login.jsp).
 */
public class LoginPage extends BasePage {

    private static final By LOGIN_FORM = By.id("login-form");
    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("btn-login");
    private static final By REGISTER_LINK = By.id("link-register");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitForPageReady();
        waitVisible(LOGIN_FORM);
        return this;
    }

    public void waitForLoaded() {
        wait.until(ExpectedConditions.urlContains("/login"));
        waitVisible(LOGIN_FORM);
    }

    public void login(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        clickAndWaitForReload(LOGIN_BUTTON);
    }

    public void clickRegisterLink() {
        clickAndWaitForReload(REGISTER_LINK);
    }

    public boolean isLoginFormVisible() {
        return isElementDisplayed(LOGIN_FORM);
    }

    public boolean isErrorVisible() {
        return isElementDisplayed(ERROR_MSG);
    }

    public String getErrorMessage() {
        return getText(ERROR_MSG);
    }

    public boolean isSuccessVisible() {
        return isElementDisplayed(SUCCESS_MSG);
    }

    public String getSuccessMessage() {
        return getText(SUCCESS_MSG);
    }

    public String getUsernameValue() {
        return getValue(USERNAME_INPUT);
    }
}
