package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for /products (products.jsp).
 */
public class ProductsPage extends BasePage {

    private static final By WELCOME_USER = By.id("welcome-user");
    private static final By LOGOUT_BUTTON = By.id("btn-logout");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");
    private static final By PRODUCT_CODE_INPUT = By.id("product-code");
    private static final By PRODUCT_NAME_INPUT = By.id("product-name");
    private static final By PRODUCT_PRICE_INPUT = By.id("product-price");
    private static final By PRODUCT_QUANTITY_INPUT = By.id("product-quantity");
    private static final By PRODUCT_CATEGORY_INPUT = By.id("product-category");
    private static final By SAVE_BUTTON = By.id("btn-save");
    private static final By RESET_BUTTON = By.id("btn-reset");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By SEARCH_BUTTON = By.id("btn-search");
    private static final By PRODUCT_TABLE = By.id("product-table");
    private static final By TABLE_ROWS = By.cssSelector("#product-table tbody tr");

    public ProductsPage(WebDriver driver) {
        super(driver);
    }

    public ProductsPage open(String baseUrl) {
        driver.get(baseUrl + "/products");
        waitForPageReady();
        return this;
    }

    public void waitForLoaded() {
        wait.until(ExpectedConditions.urlContains("/products"));
        waitVisible(PRODUCT_TABLE);
    }

    public String getWelcomeText() {
        return getText(WELCOME_USER);
    }

    public void clickLogout() {
        clickAndWaitForReload(LOGOUT_BUTTON);
    }

    public void submitProductForm(String code, String name, String price, String quantity, String category) {
        type(PRODUCT_CODE_INPUT, code);
        type(PRODUCT_NAME_INPUT, name);
        type(PRODUCT_PRICE_INPUT, price);
        type(PRODUCT_QUANTITY_INPUT, quantity);
        type(PRODUCT_CATEGORY_INPUT, category);
        clickAndWaitForReload(SAVE_BUTTON);
    }

    public void search(String keyword) {
        type(SEARCH_INPUT, keyword);
        clickAndWaitForReload(SEARCH_BUTTON);
    }

    public void clickReset() {
        clickAndWaitForReload(RESET_BUTTON);
    }

    public void clickEditByCode(String productCode) {
        By editBtn = By.cssSelector("tr[data-product-code='" + productCode.toUpperCase() + "'] a.btn-edit");
        clickAndWaitForReload(editBtn);
    }

    public void clickDeleteByCode(String productCode) {
        By deleteBtn = By.cssSelector("tr[data-product-code='" + productCode.toUpperCase() + "'] a.btn-delete");
        clickAndWaitForReload(deleteBtn);
    }

    public boolean hasProductRow(String productCode) {
        By rowLocator = By.cssSelector("tr[data-product-code='" + productCode.toUpperCase() + "']");
        return !driver.findElements(rowLocator).isEmpty();
    }

    public String getRowTextByCode(String productCode) {
        By rowLocator = By.cssSelector("tr[data-product-code='" + productCode.toUpperCase() + "']");
        return getText(rowLocator);
    }

    public int getProductRowCount() {
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        return rows.size();
    }

    public boolean isSuccessVisible() {
        return isElementDisplayed(SUCCESS_MSG);
    }

    public String getSuccessMessage() {
        return getText(SUCCESS_MSG);
    }

    public boolean isErrorVisible() {
        return isElementDisplayed(ERROR_MSG);
    }

    public String getErrorMessage() {
        return getText(ERROR_MSG);
    }
}
