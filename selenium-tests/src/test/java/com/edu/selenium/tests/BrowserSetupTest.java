package com.edu.selenium.tests;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;

import com.edu.selenium.base.BrowserDriverFactory;
import com.edu.selenium.base.ConfigurationReader;

import org.testng.Assert;

public class BrowserSetupTest {

    private String baseUrl = ConfigurationReader.getProperty("base.url");


    @Test(groups = { "smoke" })
    public void testBrowserSetup() {
        //WebDriver driver =  new ChromeDriver();
        WebDriver driver = BrowserDriverFactory.createDriver();

        try {
            //driver.get("http://localhost:8080/system/status");
            driver.get(baseUrl + "/system/status");
            Assert.assertTrue(
                    driver.getPageSource()
                            .contains("CareerPath Booking Portal"));

        } finally {
            driver.quit();
        }
    }
}