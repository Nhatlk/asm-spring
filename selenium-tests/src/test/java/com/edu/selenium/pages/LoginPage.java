package com.edu.selenium.pages;

import java.net.URI;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

  // Locators
  private final By usernameInput = By.name("username");

  private final By passwordInput = By.name("password");

  private final By rememberMe = By.id("rememberMe");

  private final By loginButton = By.cssSelector(
      "form[action='/auth/login'] button[type='submit']");

  private final By errorMessage = By.cssSelector("main .alert-danger");

  private final By logoutButton = By.cssSelector("nav a[href='/auth/logout']");

  private final By userRole = By.cssSelector(".navbar-text span.small");

  public LoginPage(WebDriver driver) {
    super(driver);
  }

  public void open() {
    openUrl("/auth/login");
  }

  public void enterUsername(String username) {
    type(usernameInput, username);
  }

  public void enterPassword(String password) {
    type(passwordInput, password);
  }

  public void setRememberMe(boolean remember) {

    if (find(rememberMe).isSelected() != remember) {
      click(rememberMe);
    }
  }

  public void submit() {
    click(loginButton);
  }

  public void login(String username, String password) {
    enterUsername(username);
    enterPassword(password);
    submit();
  }

  public String getErrorMessage() {
    return getText(errorMessage);
  }

  public String getUserRole() {
    return getText(userRole);
  }

  public boolean isLoggedIn() {
    try {
        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(
                logoutButton
            )
        ).isDisplayed();

    } catch (TimeoutException e) {
        return false;
    }
}

  public String getCurrentPath() {
    //return URI.create(getCurrentUrl()).getPath();
    // return URI.create(getCurrentUrl())
    //           .getPath()
    //           .replaceAll(";jsessionid=[^/;]*", "");
    String path = URI.create(getCurrentUrl()).getPath();
    String result = path.replaceAll(";jsessionid=[^/;]*", "");

    System.out.println("Before" + path);
    System.out.println("after" + result);
    return result;
  }

  public void logout() {
    click(logoutButton);
  }



  // ==================
  public String getUsernameValue() {
    return find(usernameInput).getDomProperty("value");
}

public String getPasswordValue() {
    return find(passwordInput).getDomProperty("value");
}

public boolean isRememberMeSelected() {
    return find(rememberMe).isSelected();
}

public String getUsernameValidationMessage() {
    return find(usernameInput)
            .getDomProperty("validationMessage");
}

public String getPasswordValidationMessage() {
    return find(passwordInput)
            .getDomProperty("validationMessage");
}

public void openBookingList() {
    openUrl("/booking/list");
}

public boolean isConsultantMenuDisplayed() {
    return find(By.cssSelector(
        "nav a[href='/consultant/schedule']"
    )).isDisplayed();
}


}