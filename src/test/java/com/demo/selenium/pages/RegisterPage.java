package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for /register (register.jsp).
 */
public class RegisterPage extends BasePage {

    private static final By REGISTER_FORM = By.id("register-form");
    private static final By USERNAME_INPUT = By.id("username");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By CONFIRM_PASSWORD_INPUT = By.id("confirmPassword");
    private static final By REGISTER_BUTTON = By.id("btn-register");
    private static final By LOGIN_LINK = By.id("link-login");
    private static final By ERROR_MSG = By.id("error-msg");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        waitForPageReady();
        waitVisible(REGISTER_FORM);
        return this;
    }

    public void waitForLoaded() {
        wait.until(ExpectedConditions.urlContains("/register"));
        waitVisible(REGISTER_FORM);
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(USERNAME_INPUT, username);
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        type(CONFIRM_PASSWORD_INPUT, confirmPassword);
        clickAndWaitForReload(REGISTER_BUTTON);
    }

    public void clickLoginLink() {
        clickAndWaitForReload(LOGIN_LINK);
    }

    public boolean isErrorVisible() {
        return isElementDisplayed(ERROR_MSG);
    }

    public String getErrorMessage() {
        return getText(ERROR_MSG);
    }

    public String getUsernameValue() {
        return getValue(USERNAME_INPUT);
    }

    public String getEmailValue() {
        return getValue(EMAIL_INPUT);
    }
}
