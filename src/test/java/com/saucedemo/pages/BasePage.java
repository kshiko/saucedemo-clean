package com.saucedemo.pages;

import com.saucedemo.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Abstract base for all Page Object classes.
 *
 * <p>Initialises {@link PageFactory} annotations and exposes shared
 * helpers (waits, clicks, text retrieval) so concrete pages stay lean.
 */
public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    // ── Protected helpers ─────────────────────────────────────────────────────

    protected WebElement waitAndClick(By locator) {
        WebElement element = WaitUtils.waitForClickable(driver, locator);
        element.click();
        return element;
    }

    protected WebElement waitForVisible(By locator) {
        return WaitUtils.waitForVisible(driver, locator);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    protected void type(By locator, String text) {
        WebElement el = WaitUtils.waitForVisible(driver, locator);
        el.clear();
        el.sendKeys(text);
    }

    protected boolean isElementPresent(By locator) {
        return WaitUtils.elementExists(driver, locator);
    }

    protected void waitForUrl(String url) {
        WaitUtils.waitForUrl(driver, url);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
