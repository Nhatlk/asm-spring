package com.edu.selenium.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.AfterMethod;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Listeners(TestListener.class)
public abstract class BaseTest {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    protected final Logger log = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setup() {

        log.info(
                "Khởi tạo trình duyệt: {}",
                ConfigurationReader.getProperty("browser"));

        WebDriver driver = BrowserDriverFactory.createDriver();

        driverThreadLocal.set(driver);

        if (!ConfigurationReader.getProperty("browser")
                .equalsIgnoreCase("chrome-headless")) {

            driver.manage().window().maximize();
        }

        log.info("WebDriver initialized successfully");
    }

    protected WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        WebDriver driver = getDriver();

        try {

            if (driver != null) {

                driver.quit();

                log.info("WebDriver closed");
            }

        } finally {
            driverThreadLocal.remove();
        }
    }
}