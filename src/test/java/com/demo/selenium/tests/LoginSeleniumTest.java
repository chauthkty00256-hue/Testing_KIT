package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Login & Logout Flow Tests (TC_SE_04..TC_SE_07)")
class LoginSeleniumTest extends BaseUiTest {

    @Test
    @DisplayName("TC_SE_04 / TC_AUTH_01: Dang nhap thanh cong voi admin / Admin@123")
    void testLoginSuccessAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin@123");

        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.waitForLoaded();
        assertTrue(productsPage.getCurrentUrl().contains("/products"), "Sau khi login thanh cong phai chuyen sang /products");
        assertEquals("Xin chao, admin", productsPage.getWelcomeText(), "Thanh dieu huong phai hien thi ten nguoi dung admin");
        assertTrue(productsPage.getProductRowCount() >= 4, "Bang san pham phai hien thi it nhat 4 san pham mau");
    }

    @Test
    @DisplayName("TC_SE_05 / TC_AUTH_07: Dang nhap that bai khi sai chu hoa/thuong mat khau")
    void testLoginFailWrongPasswordCase() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "admin@123");

        assertTrue(loginPage.getCurrentUrl().contains("/login"), "Dang nhap sai mat khau phai o lai /login");
        assertTrue(loginPage.isErrorVisible(), "Phai hien thi #error-msg");
        assertEquals("Mat khau khong chinh xac", loginPage.getErrorMessage());
        assertEquals("admin", loginPage.getUsernameValue(), "O nhap #username phai giu lai gia tri da nhap");
    }

    @Test
    @DisplayName("TC_SE_06 / TC_AUTH_06: Dang nhap that bai voi tai khoan bi khoa (lockeduser)")
    void testLoginFailLockedUser() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("lockeduser", "Lock@123");

        assertTrue(loginPage.getCurrentUrl().contains("/login"), "Tai khoan bi khoa phai o lai /login");
        assertTrue(loginPage.isErrorVisible(), "Phai hien thi #error-msg");
        assertEquals("Tai khoan da bi khoa", loginPage.getErrorMessage());
    }

    @Test
    @DisplayName("TC_SE_07 / TC_AUTH_09: Dang xuat qua #btn-logout huy phien va chan truy cap lai /products")
    void testLogoutInvalidatesSessionAndBlocksProducts() {
        ProductsPage productsPage = loginAsAdmin();
        productsPage.clickLogout();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForLoaded();
        assertTrue(loginPage.isLoginFormVisible(), "Sau khi dang xuat phai chuyen ve trang /login");

        productsPage.open(baseUrl);
        loginPage.waitForLoaded();
        assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Sau khi dang xuat, truy cap truc tiep /products phai bi chuyen huong ve /login");
    }
}
