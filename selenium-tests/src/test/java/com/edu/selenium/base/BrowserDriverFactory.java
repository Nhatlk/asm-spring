package com.edu.selenium.base;

import java.util.Locale;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;

public final class BrowserDriverFactory {

  private BrowserDriverFactory() {
  }

  public static WebDriver createDriver() {
    return createDriver(ConfigurationReader.getProperty("browser"));
  }

  public static WebDriver createDriver(String browserName) {
    String browser = (browserName == null || browserName.isBlank())
        ? "chrome"
        : browserName.trim().toLowerCase(Locale.ROOT);

    return switch (browser) {
      case "chrome" -> new ChromeDriver();

      case "edge" -> new EdgeDriver();

      case "firefox" -> new FirefoxDriver();

      case "chrome-headless" -> {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        yield new ChromeDriver(options);
      }

      case "edge-headless" -> {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        yield new EdgeDriver(options);
      }

      default -> throw new IllegalArgumentException(
          "Browser không được hỗ trợ: " + browser);
    };
  }
}