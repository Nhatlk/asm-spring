package com.edu.selenium.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.edu.selenium.base.ConfigurationReader;

public abstract class BasePage {

  protected final WebDriver driver;
  protected final WebDriverWait wait;

  public BasePage(WebDriver driver) {

    this.driver = driver;

    this.wait = new WebDriverWait(
        driver,
        Duration.ofSeconds(
            ConfigurationReader.getInt("timeout")));
  }

  protected void openUrl(String path) {
    driver.get(
        ConfigurationReader.getProperty("base.url") + path);
  }

  protected WebElement find(By locator) {
    return wait.until(
        ExpectedConditions.visibilityOfElementLocated(locator));
  }

  protected void click(By locator) {
    wait.until(
        ExpectedConditions.elementToBeClickable(locator)).click();
  }

  protected void type(By locator, String text) {

    WebElement element = find(locator);

    element.clear();
    element.sendKeys(text);
  }

  protected String getText(By locator) {
    return find(locator).getText();
  }

  protected String getCurrentUrl() {
    return driver.getCurrentUrl();
  }
}