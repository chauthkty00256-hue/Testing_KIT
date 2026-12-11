package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.utils.DataGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Register Flow Tests (TC_SE_01..TC_SE_03)")
class RegisterSeleniumTest extends BaseUiTest {

    @Test
    @DisplayName("TC_SE_01 / TC_REG_01: Dang ky tai khoan moi thanh cong va dang nhap lai duoc ngay")
    void testRegisterSuccessAndCanLoginImmediately() {
        String username = DataGenerator.uniqueUsername("reg");
        String email = DataGenerator.uniqueEmail("reg");

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass@123", "Pass@123");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForLoaded();
        assertTrue(loginPage.getCurrentUrl().contains("registered=true"),
                "Sau khi dang ky thanh cong URL phai chua registered=true");
        assertTrue(loginPage.isSuccessVisible(), "Phai hien thi #success-msg sau khi dang ky");
        assertEquals("Dang ky thanh cong! Vui long dang nhap.", loginPage.getSuccessMessage());

        loginPage.login(username, "Pass@123");
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.waitForLoaded();
        assertTrue(productsPage.getWelcomeText().contains(username),
                "Tai khoan moi dang ky phai dang nhap duoc ngay vao /products");
    }

    @Test
    @DisplayName("TC_SE_02 / TC_REG_05: Dang ky that bai khi trung username (ADMIN)")
    void testRegisterFailDuplicateUsername() {
        String email = DataGenerator.uniqueEmail("dup");

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register("ADMIN", email, "Pass@123", "Pass@123");

        assertTrue(registerPage.getCurrentUrl().contains("/register"), "Dang ky loi phai o lai trang /register");
        assertTrue(registerPage.isErrorVisible(), "Phai hien thi #error-msg khi trung username");
        assertEquals("Username da ton tai", registerPage.getErrorMessage());
        assertEquals("ADMIN", registerPage.getUsernameValue(), "Gia tri #username phai duoc giu lai tren form");
    }

    @Test
    @DisplayName("TC_SE_03 / TC_REG_11: Dang ky that bai khi xac nhan mat khau khong khop")
    void testRegisterFailConfirmPasswordMismatch() {
        String username = DataGenerator.uniqueUsername("mm");
        String email = DataGenerator.uniqueEmail("mm");

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass@123", "Pass@124");

        assertTrue(registerPage.getCurrentUrl().contains("/register"), "Dang ky loi phai o lai trang /register");
        assertTrue(registerPage.isErrorVisible(), "Phai hien thi #error-msg khi mat khau khong khop");
        assertEquals("Xac nhan mat khau khong khop", registerPage.getErrorMessage());
    }
}
