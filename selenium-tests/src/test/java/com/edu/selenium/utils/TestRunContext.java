package com.edu.selenium.utils;

import java.nio.file.Path;

public final class TestRunContext {

    private static final Path RUN_DIRECTORY =
        Path.of(
            System.getProperty(
                "run.dir",
                "reports/local"
            )
        ).toAbsolutePath().normalize();

    private TestRunContext() {
    }

    public static Path getRunDirectory() {
        return RUN_DIRECTORY;
    }

    public static Path getScreenshotDirectory() {

        return RUN_DIRECTORY.resolve("screenshots");
    }

    public static Path getLogDirectory() {

        return RUN_DIRECTORY.resolve("logs");
    }

    public static Path getSummaryFile() {

        return RUN_DIRECTORY.resolve("summary.txt");
    }
}