package com.edu.selenium.pages;

import java.net.URI;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    // Locators
    private final By usernameInput = By.name("username");
    private final By fullnameInput = By.name("fullname");
    private final By emailInput = By.name("email");
    private final By passwordInput = By.name("password");
    private final By confirmInput = By.name("confirmPassword");

    private final By registerButton = By.cssSelector("main form button[type='submit']");

    private final By successMessage = By.cssSelector("main .alert-success");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        openUrl("/account/sign-up");
    }

    public String getFieldValue(String fieldName) {

        return find(By.name(fieldName))
                .getDomProperty("value");
    }

    public void register(
            String username,
            String fullname,
            String email,
            String password,
            String confirmPassword) {

        type(usernameInput, username);
        type(fullnameInput, fullname);
        type(emailInput, email);
        type(passwordInput, password);
        type(confirmInput, confirmPassword);

        click(registerButton);
    }

    public String getFieldError(String fieldName) {

        By locator = By.cssSelector(
                "main input[name='" + fieldName
                        + "'] ~ .invalid-feedback");

        return getText(locator);
    }

    public String getSuccessMessage() {
        return getText(successMessage);
    }

    public String getCurrentPath() {

        return URI.create(getCurrentUrl())
                .getPath()
                .replaceAll(";jsessionid=[^/;]*", "");
    }
}