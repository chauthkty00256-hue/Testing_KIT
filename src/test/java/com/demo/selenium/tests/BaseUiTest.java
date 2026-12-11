package com.demo.selenium.tests;

import com.demo.selenium.listeners.SeleniumReportExtension;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import com.demo.selenium.utils.DriverManager;
import com.demo.selenium.utils.EmbeddedServerHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;

/**
 * Base class for all Selenium 4 POM E2E tests.
 */
@ExtendWith(SeleniumReportExtension.class)
public abstract class BaseUiTest {

    protected static String baseUrl;
    protected WebDriver driver;

    @BeforeAll
    static void startServerIfNeeded() {
        baseUrl = EmbeddedServerHelper.ensureServerRunning();
    }

    @BeforeEach
    void initBrowser() {
        driver = DriverManager.initDriver();
    }

    @AfterEach
    void tearDownBrowser() {
        try {
            beforeDriverQuit();
        } finally {
            DriverManager.quitDriver();
        }
    }

    /**
     * Hook executed after screenshot capture and before closing the browser (for UI cleanup).
     */
    protected void beforeDriverQuit() {
    }

    protected ProductsPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin@123");
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.waitForLoaded();
        return productsPage;
    }
}
