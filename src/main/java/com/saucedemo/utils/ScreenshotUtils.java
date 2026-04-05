package com.saucedemo.utils;

import com.saucedemo.config.FrameworkConfig;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utility for capturing browser screenshots.
 *
 * <p>Screenshots are saved to {@value FrameworkConfig#SCREENSHOTS_DIR} and named
 * {@code <testName>_<timestamp>.png}.  Used by {@link com.saucedemo.listeners.TestListener}
 * on every test failure so failures are always reproducible.
 */
public final class ScreenshotUtils {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {}

    /**
     * Captures a screenshot and writes it to the screenshots directory.
     *
     * @param driver   the current WebDriver instance
     * @param testName a label used as part of the filename (e.g. the test method name)
     * @return absolute path to the saved PNG file, or {@code null} if capture failed
     */
    public static String capture(WebDriver driver, String testName) {
        if (driver == null) {
            log.warn("Screenshot skipped – driver is null");
            return null;
        }
        try {
            Path dir = Paths.get(FrameworkConfig.SCREENSHOTS_DIR);
            Files.createDirectories(dir);

            String filename = sanitise(testName) + "_" + LocalDateTime.now().format(TIMESTAMP_FMT) + ".png";
            Path destination = dir.resolve(filename);

            byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(destination, bytes);

            String absolutePath = destination.toAbsolutePath().toString();
            log.info("Screenshot saved: {}", absolutePath);
            return absolutePath;

        } catch (IOException e) {
            log.error("Failed to save screenshot for test '{}': {}", testName, e.getMessage());
            return null;
        }
    }

    /** Replaces characters that are invalid in file names. */
    private static String sanitise(String name) {
        return name.replaceAll("[^a-zA-Z0-9_\\-]", "_");
    }
}
