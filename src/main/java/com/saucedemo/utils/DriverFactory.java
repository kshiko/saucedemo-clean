package com.saucedemo.utils;

import com.saucedemo.config.FrameworkConfig;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Factory that creates {@link WebDriver} instances for supported browsers.
 *
 * <p>Uses <a href="https://bonigarcia.dev/webdrivermanager/">WebDriverManager</a>
 * to automatically download and configure the correct driver binary – no
 * hardcoded paths or manual driver management required.
 *
 * <p>The browser is resolved from {@link FrameworkConfig#getBrowser()} and
 * can be overridden at runtime:
 * <pre>
 *   mvn test -Dbrowser=firefox -Dheadless=true
 * </pre>
 *
 * <p>Supported values: {@code chrome} (default), {@code firefox}, {@code edge}.
 */
public final class DriverFactory {

    private static final Logger log = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {}

    /**
     * Creates and returns a configured {@link WebDriver} for the browser
     * specified in {@link FrameworkConfig#getBrowser()}.
     */
    public static WebDriver createDriver() {
        String browser = FrameworkConfig.getBrowser().toLowerCase().trim();
        boolean headless = FrameworkConfig.isHeadless();

        log.info("Creating WebDriver – browser={}, headless={}", browser, headless);

        WebDriver driver = switch (browser) {
            case "firefox" -> createFirefoxDriver(headless);
            case "edge"    -> createEdgeDriver(headless);
            default        -> createChromeDriver(headless);
        };

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(FrameworkConfig.IMPLICIT_WAIT_SEC));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(FrameworkConfig.PAGE_LOAD_SEC));

        log.info("WebDriver created successfully");
        return driver;
    }

    // ── Browser-specific builders ────────────────────────────────────────────

    private static WebDriver createChromeDriver(boolean headless) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
                "--disable-notifications",
                "--disable-extensions",
                "--no-sandbox",
                "--disable-dev-shm-usage"
        );
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefoxDriver(boolean headless) {
        WebDriverManager.firefoxdriver().setup();
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("--headless");
            options.addArguments("--width=1920", "--height=1080");
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver createEdgeDriver(boolean headless) {
        WebDriverManager.edgedriver().setup();
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--disable-notifications");
        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        return new EdgeDriver(options);
    }
}
