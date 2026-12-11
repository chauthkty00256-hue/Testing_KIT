package com.demo.junit;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - DiscountService Unit Tests (TC_JU_23..TC_JU_30)")
class DiscountServiceTest {

    private static final double DELTA = 0.01;
    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    @Test
    @DisplayName("TC_JU_23 / TC_DISC_01-02: Nem ngoai le khi unitPrice <= 0 hoac quantity <= 0")
    void testCalculateFailInvalidUnitPriceOrQuantity() {
        for (double badPrice : new double[]{0.0, -50_000.0}) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> discountService.calculateFinalPrice(badPrice, 2, null),
                    "unitPrice <= 0 phai nem IllegalArgumentException"
            );
            assertEquals("Don gia phai lon hon 0", ex.getMessage());
        }

        for (int badQty : new int[]{0, -1}) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> discountService.calculateFinalPrice(100_000, badQty, null),
                    "quantity <= 0 phai nem IllegalArgumentException"
            );
            assertEquals("So luong mua phai lon hon 0", ex.getMessage());
        }
    }

    @ParameterizedTest(name = "price={0}, qty={1}, coupon={2} => expected={3}")
    @CsvSource(value = {
            "100000, 1, NULL, 100000",
            "100000, 4, '', 400000",
            "100000, 4, '   ', 400000"
    }, nullValues = "NULL")
    @DisplayName("TC_JU_24 / TC_DISC_04: So luong 1-4 khong giam (0%) khi khong dung ma")
    void testCalculateBulkZeroPercent(double unitPrice, int quantity, String coupon, double expected) {
        double actual = discountService.calculateFinalPrice(unitPrice, quantity, coupon);
        assertEquals(expected, actual, DELTA, "So luong 1-4 khong ap ma phai giam 0%");
    }

    @ParameterizedTest(name = "price={0}, qty={1}, coupon={2} => expected={3}")
    @CsvSource(value = {
            "100000, 5, '', 475000",
            "100000, 9, NULL, 855000",
            "100000, 10, NULL, 900000",
            "100000, 15, '', 1350000"
    }, nullValues = "NULL")
    @DisplayName("TC_JU_25 / TC_DISC_05-06: Giam theo so luong 5% (5-9) va 10% (>=10)")
    void testCalculateBulkFiveAndTenPercent(double unitPrice, int quantity, String coupon, double expected) {
        double actual = discountService.calculateFinalPrice(unitPrice, quantity, coupon);
        assertEquals(expected, actual, DELTA, "Giam theo so luong phai tinh dung theo bac 5% va 10%");
    }

    @Test
    @DisplayName("TC_JU_26 / TC_DISC_07-08: Ap ma SALE10 dat nguong 500k, bien the chu thuong va tran toi da 100k")
    void testCalculateSale10ThresholdLowercaseAndCap() {
        assertEquals(450_000.0, discountService.calculateFinalPrice(250_000, 2, "SALE10"), DELTA,
                "afterBulk=500.000 ap SALE10 phai giam 50.000 con 450.000");
        assertEquals(900_000.0, discountService.calculateFinalPrice(250_000, 4, " sale10 "), DELTA,
                "afterBulk=1.000.000 ap ' sale10 ' phai giam dung 100.000 con 900.000");
        assertEquals(1_700_000.0, discountService.calculateFinalPrice(200_000, 10, "SALE10"), DELTA,
                "afterBulk=1.800.000 ap SALE10 phai bi gioi han tran giam toi da 100.000 con 1.700.000");
    }

    @Test
    @DisplayName("TC_JU_27 / TC_DISC_09: Ap ma VIP50K dat nguong 500k va khong giam khi duoi nguong 499.999")
    void testCalculateVip50kAndBelowThreshold() {
        assertEquals(450_000.0, discountService.calculateFinalPrice(250_000, 2, "VIP50K"), DELTA,
                "afterBulk=500.000 ap VIP50K phai giam thang 50.000 con 450.000");
        assertEquals(499_999.0, discountService.calculateFinalPrice(499_999, 1, "SALE10"), DELTA,
                "afterBulk=499.999 < 500.000 khong duoc ap SALE10");
        assertEquals(499_999.0, discountService.calculateFinalPrice(499_999, 1, "VIP50K"), DELTA,
                "afterBulk=499.999 < 500.000 khong duoc ap VIP50K");
    }

    @Test
    @DisplayName("TC_JU_28 / TC_DISC_10: Ma giam gia khong hop le nem IllegalArgumentException")
    void testCalculateFailInvalidCoupon() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(300_000, 2, "FREE99"),
                "Ma giam gia khong hop le phai nem IllegalArgumentException"
        );
        assertTrue(ex.getMessage().contains("Ma giam gia khong hop le: FREE99"),
                "Thong bao loi phai neu ro ma giam gia khong hop le");
    }

    @Test
    @DisplayName("TC_JU_29 / TC_DISC_11 [R-01]: SALE10 khi subtotal >= 500k nhung afterBulk < 500k khong duoc giam them")
    void testCalculateSale10NotAppliedWhenAfterBulkBelow500k() {
        // subtotal = 100.000 * 5 = 500.000; bulk 5% => afterBulk = 475.000 (< 500.000)
        // Theo BR-DISC-03: afterBulk < 500.000 khong duoc giam them => ky vong 475.000
        double actual = discountService.calculateFinalPrice(100_000, 5, "SALE10");
        assertEquals(475_000.0, actual, DELTA,
                "[BR-DISC-03 / R-01] afterBulk=475.000 < 500.000 nen khong duoc ap ma SALE10 (ky vong 475.000)");
    }

    @Test
    @DisplayName("TC_JU_30 / TC_DISC_12 [R-01]: VIP50K khi subtotal >= 500k nhung afterBulk < 500k khong duoc giam them")
    void testCalculateVip50kNotAppliedWhenAfterBulkBelow500k() {
        // subtotal = 55.000 * 10 = 550.000; bulk 10% => afterBulk = 495.000 (< 500.000)
        // Theo BR-DISC-03: afterBulk < 500.000 khong duoc giam them => ky vong 495.000
        double actual = discountService.calculateFinalPrice(55_000, 10, "VIP50K");
        assertEquals(495_000.0, actual, DELTA,
                "[BR-DISC-03 / R-01] afterBulk=495.000 < 500.000 nen khong duoc ap ma VIP50K (ky vong 495.000)");
    }
}
