package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - ProductService Unit Tests (TC_JU_13..TC_JU_22)")
class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    @Test
    @DisplayName("TC_JU_13 / TC_PROD_04: Them san pham hop le va tu dong chuan hoa ma in hoa")
    void testCreateProductSuccessAndNormalizeCode() {
        Product created = productService.create("sp005", "Loa Bluetooth JBL", 1_250_000, 12, "Am thanh");
        assertEquals(5, created.getId(), "ID san pham moi phai tu tang thanh 5");
        assertEquals("SP005", created.getCode(), "Ma san pham phai duoc chuan hoa in hoa");
        assertEquals(5, productService.findAll().size(), "Tong so san pham phai tang len 5");
    }

    @Test
    @DisplayName("TC_JU_14 / TC_PROD_05: Them san pham thanh cong tai cac gia tri bien hop le")
    void testCreateProductValidBoundaries() {
        Product minBoundary = productService.create("SPB01", "ABC", 1, 0, "Test");
        assertEquals("ABC", minBoundary.getName(), "Bien duoi name=3, price=1, qty=0 phai hop le");
        assertEquals(1, minBoundary.getPrice(), 0.01);
        assertEquals(0, minBoundary.getQuantity());

        String name100 = "A".repeat(100);
        Product maxBoundary = productService.create("SPB02", name100, 1_000_000_000, 10_000, "Test");
        assertEquals(100, maxBoundary.getName().length(), "Bien tren name=100, price=1 ty, qty=10000 phai hop le");
        assertEquals(1_000_000_000, maxBoundary.getPrice(), 0.01);
        assertEquals(10_000, maxBoundary.getQuantity());
    }

    @Test
    @DisplayName("TC_JU_15 / TC_PROD_06-07: Them san pham that bai khi ma rong hoac trung ma (khong phan biet hoa/thuong)")
    void testCreateProductFailBlankOrDuplicateCode() {
        for (String blankCode : new String[]{null, "", "   "}) {
            IllegalArgumentException blankEx = assertThrows(
                    IllegalArgumentException.class,
                    () -> productService.create(blankCode, "Chuot Gaming", 500_000, 10, "Phu kien"),
                    "Ma san pham rong phai nem IllegalArgumentException"
            );
            assertEquals("Ma san pham khong duoc de trong", blankEx.getMessage());
        }

        IllegalArgumentException dupEx = assertThrows(
                IllegalArgumentException.class,
                () -> productService.create("sp001", "Ban phim trung ma", 900_000, 5, "Phu kien"),
                "Ma san pham trung (khac hoa/thuong) phai nem IllegalArgumentException"
        );
        assertEquals("Ma san pham da ton tai: sp001", dupEx.getMessage());
    }

    @Test
    @DisplayName("TC_JU_16 / TC_PROD_08: Them san pham that bai khi ten ngoai bien 3-100 ky tu")
    void testCreateProductFailNameLengthOutOfBounds() {
        for (String badName : new String[]{null, "AB", "A".repeat(101)}) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> productService.create("SP009", badName, 200_000, 5, "Phu kien"),
                    "Ten san pham ngoai bien 3-100 ky tu phai nem IllegalArgumentException"
            );
            assertEquals("Ten san pham phai tu 3-100 ky tu", ex.getMessage());
        }
    }

    @ParameterizedTest(name = "invalidPrice={0}")
    @ValueSource(doubles = {0.0, -1000.0, 1_000_000_001.0})
    @DisplayName("TC_JU_17 / TC_PROD_09: Them san pham that bai khi gia <= 0 hoac > 1 ty")
    void testCreateProductFailPriceOutOfBounds(double invalidPrice) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> productService.create("SP010", "San pham gia loi", invalidPrice, 5, "Phu kien"),
                "Gia ngoai mien (0, 1 ty] phai nem IllegalArgumentException"
        );
        assertEquals("Gia san pham phai lon hon 0 va <= 1 ty", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_18 / TC_PROD_12-13: Them san pham that bai khi so luong ngoai bien 0-10000 hoac danh muc rong")
    void testCreateProductFailQuantityOutOfBoundsOrBlankCategory() {
        for (int badQty : new int[]{-1, 10_001}) {
            IllegalArgumentException qtyEx = assertThrows(
                    IllegalArgumentException.class,
                    () -> productService.create("SP011", "San pham SL loi", 100_000, badQty, "Phu kien"),
                    "So luong ngoai bien 0..10000 phai nem IllegalArgumentException"
            );
            assertEquals("So luong phai tu 0 den 10000", qtyEx.getMessage());
        }

        for (String badCategory : new String[]{null, "", "   "}) {
            IllegalArgumentException catEx = assertThrows(
                    IllegalArgumentException.class,
                    () -> productService.create("SP012", "San pham khong danh muc", 100_000, 5, badCategory),
                    "Danh muc rong phai nem IllegalArgumentException"
            );
            assertEquals("Danh muc khong duoc de trong", catEx.getMessage());
        }
    }

    @Test
    @DisplayName("TC_JU_19 / TC_PROD_14: Cap nhat san pham giu nguyen ma cua chinh minh thanh cong")
    void testUpdateProductSuccessKeepOwnCode() {
        Product updated = productService.update(1, "sp001", "Keychron K2 Pro", 2_100_000, 20, "Phu kien");
        assertEquals("SP001", updated.getCode(), "Ma san pham van giu SP001 va chuan hoa in hoa");
        assertEquals("Keychron K2 Pro", updated.getName(), "Ten san pham phai duoc cap nhat");
        assertEquals(2_100_000, updated.getPrice(), 0.01, "Gia san pham phai duoc cap nhat");
        assertEquals(20, updated.getQuantity(), "So luong phai duoc cap nhat");
        assertEquals(4, productService.findAll().size(), "Cap nhat khong duoc lam tang tong so san pham");
    }

    @Test
    @DisplayName("TC_JU_20 / TC_PROD_16: Cap nhat san pham that bai khi trung ma SP khac hoac ID khong ton tai")
    void testUpdateProductFailDuplicateOtherCodeOrMissingId() {
        IllegalArgumentException dupEx = assertThrows(
                IllegalArgumentException.class,
                () -> productService.update(1, "SP002", "Ten moi", 1_000_000, 5, "Phu kien"),
                "Cap nhat trung ma san pham khac phai nem IllegalArgumentException"
        );
        assertEquals("Ma san pham da ton tai: SP002", dupEx.getMessage());

        IllegalArgumentException missingEx = assertThrows(
                IllegalArgumentException.class,
                () -> productService.update(999, "SP999", "Ten moi", 1_000_000, 5, "Phu kien"),
                "Cap nhat ID khong ton tai phai nem IllegalArgumentException"
        );
        assertEquals("Khong tim thay san pham co ID: 999", missingEx.getMessage());
    }

    @Test
    @DisplayName("TC_JU_21 / TC_PROD_17-18: Tim kiem san pham theo code, name, category, rong va khong khop")
    void testSearchProductsByCodeNameCategoryBlankAndNoMatch() {
        List<Product> byCode = productService.search("sp001");
        assertEquals(1, byCode.size(), "Tim theo ma 'sp001' phai tra ve 1 san pham");
        assertEquals("SP001", byCode.get(0).getCode());

        List<Product> byName = productService.search("dell");
        assertEquals(1, byName.size(), "Tim theo ten 'dell' phai tra ve SP003");
        assertEquals("SP003", byName.get(0).getCode());

        List<Product> byCategory = productService.search("phu kien");
        assertEquals(2, byCategory.size(), "Tim theo danh muc 'phu kien' phai tra ve 2 san pham");

        assertEquals(4, productService.search("").size(), "Tu khoa rong phai tra ve toan bo 4 san pham");
        assertEquals(4, productService.search(null).size(), "Tu khoa null phai tra ve toan bo 4 san pham");
        assertEquals(0, productService.search("KHONGTONTAI999").size(), "Tu khoa khong khop phai tra ve danh sach rong");
    }

    @Test
    @DisplayName("TC_JU_22 / TC_PROD_19: Xoa san pham ton tai (true) va ID khong ton tai (false)")
    void testDeleteExistingAndNonExistingProduct() {
        assertTrue(productService.delete(4), "Xoa san pham ID=4 ton tai phai tra ve true");
        assertEquals(3, productService.findAll().size(), "Sau khi xoa phai con 3 san pham");
        assertFalse(productService.delete(4), "Xoa lai ID=4 da xoa phai tra ve false");
        assertFalse(productService.delete(999), "Xoa ID=999 khong ton tai phai tra ve false");
    }
}
