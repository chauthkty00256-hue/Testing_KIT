package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Base Page Object providing explicit wait helpers (zero Thread.sleep, zero assertions).
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void waitForPageReady() {
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    /**
     * Clicks a submit/navigation trigger and waits deterministically for a full JSP page reload
     * using a window marker (avoids Chromium CDP -32000 stalenessOf race, zero Thread.sleep).
     */
    protected void clickAndWaitForReload(By locator) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.__navMarker = 1;");
        waitClickable(locator).click();
        wait.until(d -> {
            Object ready = ((JavascriptExecutor) d).executeScript(
                    "return window.__navMarker !== 1 && document.readyState === 'complete';"
            );
            return Boolean.TRUE.equals(ready);
        });
    }

    protected void type(By locator, String value) {
        WebElement element = waitVisible(locator);
        element.clear();
        if (value != null && !value.isEmpty()) {
            element.sendKeys(value);
            String current = element.getDomProperty("value");
            if (!value.equals(current)) {
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript(
                        "arguments[0].value = arguments[1];"
                                + "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                                + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                        element, value
                );
            }
        }
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected String getValue(By locator) {
        return waitVisible(locator).getDomProperty("value");
    }

    protected boolean isElementDisplayed(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
