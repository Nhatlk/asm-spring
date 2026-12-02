package com.edu.selenium.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public final class ScreenshotUtils {

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern(
            "yyyyMMdd_HHmmss_SSS"
        );

    private ScreenshotUtils() {
    }

    public static Path capture(
            WebDriver driver,
            String testClass,
            String testName) throws IOException {

        if (!(driver instanceof TakesScreenshot camera)) {

            throw new IllegalArgumentException(
                "WebDriver không hỗ trợ Screenshot"
            );
        }

        // Tạo thư mục theo Test Class
        Path directory = TestRunContext
            .getScreenshotDirectory()
            .resolve(sanitize(testClass));

        Files.createDirectories(directory);

        // Tạo tên file
        String timestamp = LocalDateTime.now()
            .format(FORMATTER);

        String fileName =
            sanitize(testName)
            + "_" + timestamp
            + ".png";

        Path screenshotPath =
            directory.resolve(fileName);

        // Chụp ảnh
        byte[] image = camera.getScreenshotAs(
            OutputType.BYTES
        );

        Files.write(screenshotPath, image);

        return screenshotPath.toAbsolutePath();
    }

    private static String sanitize(String value) {

        return value.replaceAll(
            "[^a-zA-Z0-9._-]",
            "_"
        );
    }
}