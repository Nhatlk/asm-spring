package com.edu.selenium.base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.AfterMethod;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Listeners(TestListener.class)
public abstract class BaseTest {

    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    protected final Logger log = LogManager.getLogger(getClass());

    // 1. Khai báo thêm 2 biến này ở đầu class BaseTest
    private static final java.util.concurrent.atomic.AtomicInteger SLOT_COUNTER = new java.util.concurrent.atomic.AtomicInteger(
            0);

    private static final ThreadLocal<Integer> THREAD_SLOT = ThreadLocal
            .withInitial(() -> SLOT_COUNTER.getAndIncrement() % 2);

    @BeforeMethod(alwaysRun = true)
    // thêm @Parameters("browser") để nhận tham số từ testng.xml
    @Parameters ("xmlBrowser")
    public void setup(@Optional String browserParam) {
        String browser = (browserParam != null && !browserParam.isBlank())
            ? browserParam
            : ConfigurationReader.getProperty("browser");
        log.info("Khởi tạo trình duyệt: {}", browser);

        WebDriver driver = BrowserDriverFactory.createDriver(browser);
        driverThreadLocal.set(driver);

        if (browser == null || !browser.toLowerCase().contains("headless")) {
            java.awt.Dimension screen = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
            int halfWidth = screen.width / 2;
            int height = screen.height - 40; // trừ thanh Taskbar Windows

            driver.manage().window().setSize(new org.openqa.selenium.Dimension(halfWidth, height));
            int xPos = (THREAD_SLOT.get() == 0) ? 0 : halfWidth;
            driver.manage().window().setPosition(new org.openqa.selenium.Point(xPos, 0));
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