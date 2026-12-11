package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - AuthService Unit Tests (TC_JU_01..TC_JU_12)")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01 / TC_AUTH_01: Dang nhap hop le voi tai khoan ADMIN")
    void testLoginSuccessAdmin() {
        User user = authService.login("admin", "Admin@123");
        assertNotNull(user, "User dang nhap thanh cong khong duoc null");
        assertEquals("admin", user.getUsername(), "Username phai la admin");
        assertEquals("ADMIN", user.getRole(), "Role phai la ADMIN");
        assertTrue(user.isActive(), "Tai khoan admin phai o trang thai active");
    }

    @Test
    @DisplayName("TC_JU_02 / TC_AUTH_02: Dang nhap hop le voi USER va username in hoa co khoang trang")
    void testLoginSuccessUserAndCaseInsensitiveUsername() {
        User normal = authService.login("sinhvien", "Sv@12345");
        assertEquals(2, normal.getId(), "ID cua sinhvien phai la 2");
        assertEquals("USER", normal.getRole(), "Role cua sinhvien phai la USER");

        User trimmedUpper = authService.login(" SINHVIEN ", "Sv@12345");
        assertEquals("sinhvien", trimmedUpper.getUsername(), "He thong phai nhan dien username khong phan biet hoa/thuong va trim");
    }

    @ParameterizedTest(name = "username=''{0}'', password=''{1}''")
    @CsvSource(value = {
            "NULL, Admin@123",
            "'', Admin@123",
            "'   ', Admin@123",
            "admin, NULL",
            "admin, ''",
            "admin, '   '"
    }, nullValues = "NULL")
    @DisplayName("TC_JU_03 / TC_AUTH_03-04: Dang nhap that bai khi username hoac password rong/null")
    void testLoginFailWhenUsernameOrPasswordBlank(String username, String password) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(username, password),
                "Phai nem IllegalArgumentException khi username hoac password rong/null"
        );
        assertEquals("Ten dang nhap va mat khau khong duoc de trong", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_04 / TC_AUTH_05: Dang nhap that bai voi tai khoan khong ton tai")
    void testLoginFailNonExistentUser() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("khongtontai", "Pass@123"),
                "Phai nem IllegalArgumentException khi tai khoan khong ton tai"
        );
        assertEquals("Tai khoan khong ton tai", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_05 / TC_AUTH_06: Tu choi dang nhap tai khoan bi khoa (lockeduser)")
    void testLoginFailLockedUser() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("lockeduser", "Lock@123"),
                "Tai khoan bi khoa phai nem IllegalStateException"
        );
        assertEquals("Tai khoan da bi khoa", ex.getMessage());
    }

    @ParameterizedTest(name = "wrongPassword=''{0}''")
    @ValueSource(strings = {"admin@123", "Wrong@999"})
    @DisplayName("TC_JU_06 / TC_AUTH_07: Dang nhap that bai khi sai mat khau hoac sai hoa/thuong")
    void testLoginFailWrongPasswordOrWrongCase(String wrongPassword) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("admin", wrongPassword),
                "Sai mat khau hoac sai hoa/thuong phai nem IllegalArgumentException"
        );
        assertEquals("Mat khau khong chinh xac", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_07 / TC_REG_01-02: Dang ky thanh cong du lieu chuan va cac bien hop le (4/20, 6/20)")
    void testRegisterSuccessNormalAndValidBoundaries() {
        User u1 = authService.register("user_moi01", "usermoi01@fpt.edu.vn", "Pass@123", "Pass@123");
        assertTrue(u1.getId() >= 4, "ID user moi phai tu tang tu 4 tro len");
        assertEquals("USER", u1.getRole(), "Role mac dinh sau dang ky phai la USER");
        assertTrue(u1.isActive(), "Tai khoan moi dang ky phai active=true");

        User minBoundary = authService.register("ab_1", "b1@fpt.vn", "Ab1234", "Ab1234");
        assertEquals("ab_1", minBoundary.getUsername(), "Bien duoi username 4 ky tu & password 6 ky tu phai hop le");

        User maxBoundary = authService.register(
                "user_123456789012345",
                "b2@fpt.vn",
                "Abcdefghij1234567890",
                "Abcdefghij1234567890"
        );
        assertEquals("user_123456789012345", maxBoundary.getUsername(), "Bien tren username 20 ky tu & password 20 ky tu phai hop le");
    }

    @ParameterizedTest(name = "invalidUsername=''{0}''")
    @CsvSource(value = {"NULL", "''", "'   '", "abc", "user_1234567890123456", "user@01", "'user 01'"}, nullValues = "NULL")
    @DisplayName("TC_JU_08 / TC_REG_03-04: Dang ky that bai khi username rong, ngoai bien 4-20 hoac co ky tu dac biet")
    void testRegisterFailInvalidUsername(String invalidUsername) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(invalidUsername, "valid@fpt.vn", "Pass@123", "Pass@123"),
                "Username khong hop le phai nem IllegalArgumentException"
        );
        assertEquals("Username phai tu 4-20 ky tu (chi gom chu, so, dau _)", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_09 / TC_REG_05: Dang ky that bai khi trung username (khong phan biet hoa/thuong)")
    void testRegisterFailDuplicateUsernameIgnoreCase() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("ADMIN", "newmail@fpt.vn", "Pass@123", "Pass@123"),
                "Trung username khac hoa/thuong phai bi tu choi"
        );
        assertEquals("Username da ton tai", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_10 / TC_REG_06-07: Dang ky that bai khi email sai dinh dang hoac da ton tai")
    void testRegisterFailInvalidOrDuplicateEmail() {
        for (String badEmail : new String[]{null, "", "abc.fpt.vn", "abc@domain", "a b@fpt.vn"}) {
            IllegalArgumentException formatEx = assertThrows(
                    IllegalArgumentException.class,
                    () -> authService.register("valid_u1", badEmail, "Pass@123", "Pass@123"),
                    "Email sai dinh dang phai bi tu choi: " + badEmail
            );
            assertEquals("Email khong dung dinh dang", formatEx.getMessage());
        }

        IllegalArgumentException dupEx = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("new_user02", "SV01@FPT.EDU.VN", "Pass@123", "Pass@123"),
                "Email trung (khac hoa/thuong) phai bi tu choi"
        );
        assertEquals("Email da duoc su dung", dupEx.getMessage());
    }

    @ParameterizedTest(name = "invalidPassword=''{0}''")
    @CsvSource(value = {"NULL", "Ab123", "Ab1234567890123456789", "abc12345", "Abcdefgh"}, nullValues = "NULL")
    @DisplayName("TC_JU_11 / TC_REG_08-10: Dang ky that bai khi password ngoai bien 6-20, thieu chu hoa hoac thieu so")
    void testRegisterFailInvalidPassword(String invalidPassword) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("valid_u2", "u2@fpt.vn", invalidPassword, invalidPassword),
                "Password sai quy tac phai nem IllegalArgumentException"
        );
        assertEquals("Mat khau phai tu 6-20 ky tu, chua it nhat 1 chu hoa va 1 chu so", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_12 / TC_REG_11: Dang ky that bai khi confirmPassword khong khop")
    void testRegisterFailConfirmPasswordMismatch() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("valid_u5", "u5@fpt.vn", "Pass@123", "Pass@124"),
                "Confirm password khong khop phai nem IllegalArgumentException"
        );
        assertEquals("Xac nhan mat khau khong khop", ex.getMessage());
    }
}
