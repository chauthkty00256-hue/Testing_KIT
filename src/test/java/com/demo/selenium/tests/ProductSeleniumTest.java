package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import com.demo.selenium.utils.DataGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Product CRUD, Search & Auth Guard Tests (TC_SE_08..TC_SE_13)")
class ProductSeleniumTest extends BaseUiTest {

    private String productCodeToCleanup;

    @Override
    protected void beforeDriverQuit() {
        if (productCodeToCleanup != null) {
            try {
                ProductsPage productsPage = new ProductsPage(driver);
                if (!productsPage.getCurrentUrl().contains("/products")) {
                    productsPage.open(baseUrl);
                }
                if (productsPage.hasProductRow(productCodeToCleanup)) {
                    productsPage.clickDeleteByCode(productCodeToCleanup);
                }
            } catch (Exception ignored) {
            } finally {
                productCodeToCleanup = null;
            }
        }
    }

    @Test
    @DisplayName("TC_SE_08 / TC_PROD_04: Them san pham moi thanh cong tren UI va chuan hoa ma viet hoa")
    void testCreateProductSuccessOnUi() {
        String lowerCode = DataGenerator.uniqueProductCode("aut").toLowerCase();
        String expectedUpperCode = lowerCode.toUpperCase();
        productCodeToCleanup = expectedUpperCode;

        ProductsPage productsPage = loginAsAdmin();
        productsPage.submitProductForm(lowerCode, "San pham Auto UI", "150000", "10", "Phu kien");

        assertTrue(productsPage.isSuccessVisible(), "Phai hien thi #success-msg sau khi them san pham");
        assertEquals("Them san pham thanh cong!", productsPage.getSuccessMessage());
        assertTrue(productsPage.hasProductRow(expectedUpperCode),
                "Bang san pham phai hien thi dong moi voi ma da chuan hoa viet hoa: " + expectedUpperCode);
    }

    @Test
    @DisplayName("TC_SE_09 / TC_PROD_07: Them san pham that bai khi trung ma san pham (sp001)")
    void testCreateProductFailDuplicateCode() {
        ProductsPage productsPage = loginAsAdmin();
        productsPage.submitProductForm("sp001", "Trung ma tren UI", "500000", "5", "Phu kien");

        assertTrue(productsPage.isErrorVisible(), "Phai hien thi #error-msg khi trung ma san pham");
        assertTrue(productsPage.getErrorMessage().contains("Ma san pham da ton tai"),
                "Thong bao loi phai neu ro ma san pham da ton tai");
    }

    @Test
    @DisplayName("TC_SE_10 / TC_PROD_17-18: Tim kiem san pham theo danh muc, khong khop va lam moi")
    void testSearchProductsAndReset() {
        ProductsPage productsPage = loginAsAdmin();

        productsPage.search("phu kien");
        assertTrue(productsPage.hasProductRow("SP001"), "Tim 'phu kien' phai thay SP001");
        assertTrue(productsPage.hasProductRow("SP002"), "Tim 'phu kien' phai thay SP002");
        assertFalse(productsPage.hasProductRow("SP003"), "Tim 'phu kien' khong duoc hien SP003 (Man hinh)");

        productsPage.search("KHONGTONTAI999");
        assertEquals(0, productsPage.getProductRowCount(), "Tu khoa khong khop phai tra ve 0 dong");

        productsPage.clickReset();
        assertTrue(productsPage.getProductRowCount() >= 4, "Bam #btn-reset phai khoi phuc toan bo danh sach san pham");
    }

    @Test
    @DisplayName("TC_SE_11 / TC_PROD_19: Xoa san pham vua tao tren UI thanh cong")
    void testDeleteProductSuccessOnUi() {
        String code = DataGenerator.uniqueProductCode("DEL");
        productCodeToCleanup = code;
        ProductsPage productsPage = loginAsAdmin();

        productsPage.submitProductForm(code, "San pham Se Xoa", "200000", "3", "Phu kien");
        assertTrue(productsPage.hasProductRow(code), "San pham tam phai ton tai truoc khi xoa");

        productsPage.clickDeleteByCode(code);
        assertTrue(productsPage.isSuccessVisible(), "Phai hien thi #success-msg sau khi xoa");
        assertEquals("Xoa san pham thanh cong!", productsPage.getSuccessMessage());
        assertFalse(productsPage.hasProductRow(code), "Dong san pham da xoa khong con xuat hien trong bang");
    }

    @Test
    @DisplayName("TC_SE_12 / TC_PROD_02: Truy cap truc tiep /products khi chua dang nhap bi chuyen huong /login")
    void testUnauthenticatedDirectAccessToProductsRedirectsToLogin() {
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.open(baseUrl);

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForLoaded();
        assertTrue(loginPage.getCurrentUrl().contains("/login"),
                "Khach chua dang nhap truy cap /products phai bi redirect ve /login");
        assertTrue(loginPage.isLoginFormVisible(), "Phai hien thi form dang nhap #login-form");
    }

    @Test
    @DisplayName("TC_SE_13 / TC_PROD_15 [R-03]: Cap nhat san pham tren UI (giu nguyen ma, doi ten va gia)")
    void testUpdateProductKeepOwnCodeOnUi() {
        String code = DataGenerator.uniqueProductCode("EDT");
        productCodeToCleanup = code;

        ProductsPage productsPage = loginAsAdmin();
        productsPage.submitProductForm(code, "San pham Ban Dau", "150000", "5", "Phu kien");
        assertTrue(productsPage.hasProductRow(code), "San pham tam phai duoc tao thanh cong truoc khi sua");

        productsPage.clickEditByCode(code);
        productsPage.submitProductForm(code, "San pham Da Sua", "250000", "8", "Phu kien");

        // Theo BR-PROD-02: Khi cap nhat cho phep giu nguyen ma cua chinh minh va cap nhat thanh cong
        assertTrue(productsPage.isSuccessVisible(),
                "[BR-PROD-02 / R-03] Cap nhat san pham giu nguyen ma phai thanh cong (hien #success-msg), "
                        + "thuc te error=" + (productsPage.isErrorVisible() ? productsPage.getErrorMessage() : "none"));
        assertEquals("Cap nhat san pham thanh cong!", productsPage.getSuccessMessage());
        assertTrue(productsPage.getRowTextByCode(code).contains("San pham Da Sua"),
                "Dong san pham phai hien thi ten moi sau khi cap nhat");
    }
}
