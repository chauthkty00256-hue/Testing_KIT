---
trigger: model_decision
description: Quy chuẩn mã nguồn Automation Testing (Unit Test JUnit 5, UI POM Selenium 4 + TestNG hoặc Playwright, Listeners, Cô lập dữ liệu, Self-Fix và CI/CD) — áp dụng khi dự án đã có source code.
---

# Quy Chuẩn Mã Nguồn Automation Testing (Automation Rules)

Kết hợp chuẩn **Page Object Model & Self-Fix (Anh Tester)** với kiến trúc đã kiểm chứng từ dự án mẫu **SOF309 (`SOF309_SD21308_TY00256_THKChau`)**.

## 1. Kiến trúc Page Object Model (POM) bắt buộc
- Tách bạch tuyệt đối 4 thành phần:
  1. **`pages/` (`BasePage` + `<Feature>Page`):** Khai báo `private static final By` locator và các phương thức thao tác UI. **KHÔNG đặt assertion nghiệp vụ trong Page class.**
  2. **`tests/` (`BaseUiTest` + `<Feature>Test`):** Chứa kịch bản kiểm thử, `@DataProvider`, và assertion đối chiếu trực tiếp với `TC_<MODULE>_<XX>`.
  3. **`utils/` (`DriverManager`, `DataGenerator`):** Quản lý `ThreadLocal<WebDriver>` tập trung và sinh dữ liệu test động, unique, traceable.
  4. **`listeners/` (`ScreenshotListener`, `ExcelReportListener`):** Tự động ghi log vòng đời `[START]/[PASS]/[FAIL]/[SKIP]`, chụp ảnh lỗi vào `screenshots/` và xuất báo cáo `.xlsx` vào `reports/`.

## 2. Quy ước đặt tên Code
- **Java (Stack mặc định SOF309):**
  - Page class: `PascalCase` + `Page` (`LoginPage.java`, `RegisterPage.java`, `CrudPage.java`)
  - Test class: `PascalCase` + `Test` (`LoginTest.java`, `AuthDataDrivenTestNGTest.java`, `DangNhapControllerTest.java`)
  - Test method: `test<HanhVi>()` hoặc `@DisplayName("TC_AUTH_01: ...")`
  - Locator biến: `lowerCamelCase` + hậu tố phần tử (`loginButton`, `emailInput`, `otpModal`)
- **TypeScript / Playwright (nếu dự án dùng JS/TS):**
  - Page class: `LoginPage.ts` · Test file: `login.spec.ts` · Locator: `readonly loginButton`

## 3. Chiến lược Wait & Thiết lập Browser
- **NGHIÊM CẤM `Thread.sleep()` / `waitForTimeout()`** trong mọi trường hợp.
- Bắt buộc dùng **`WebDriverWait` + `ExpectedConditions`** cho tương tác UI (`visibilityOfElementLocated`, `elementToBeClickable`, `urlContains`, `textToBePresentInElementLocated`) và **`FluentWait`** để chờ server local khởi động sẵn sàng.
- **Viewport & Chế độ chạy:**
  - Debug local: mở Chrome thật (`-Dheadless=false`) với desktop viewport cố định (`1440x900` hoặc `1920x1080`).
  - CI/CD & chạy hồi quy sau khi đã PASS trên GUI: mặc định Chrome Headless (`--headless=new --no-sandbox --disable-dev-shm-usage --disable-gpu`).
  - Luôn tắt trình quản lý mật khẩu của Chrome (`credentials_enable_service=false`, `profile.password_manager_enabled=false`, `--disable-save-password-bubble`) để không chiếm focus làm rỗng `sendKeys()`.

## 4. Cô lập dữ liệu & Tính độc lập của Test
- Mỗi test method phải **độc lập hoàn toàn**, không phụ thuộc thứ tự chạy test khác.
- Dữ liệu tạo mới bắt buộc **unique & traceable**: `auto_<testName>_<yyyyMMddHHmmss>_<rand>@test.com`.
- Nếu ứng dụng dùng file mock JSON/H2, phải sao chép sang `target/test-mock-data/` trước khi chạy test để không làm bẩn file mẫu gốc.
- Tách tài khoản riêng cho ca Rate Limit / khóa OTP (`ratelimit_user_*`), không dùng tài khoản mẫu chính (`admin`, `khach1`...).

## 5. Assertions, Unit Test & TestNG Groups
- **Unit Test (JUnit 5 + Mockito):** Dùng `@ParameterizedTest` + `@CsvSource` cho `EP`/`BVA`, `assertThrows` cho `Negative`, `@Timeout` cho kiểm soát thời gian.
- **UI Test (TestNG):** Phân nhóm bắt buộc `groups = {"smoke"}` (ca `P1`) và `groups = {"regression"}` (ca `P2`); mỗi test method có ít nhất **1 assertion kèm message mô tả rõ ràng**.

## 6. Quy tắc Self-Fix & Cleanup trước khi bàn giao
- Khi test FAIL: đọc log + mở `screenshots/FAILED_*.png` → xác định nguyên nhân gốc.
- **Giới hạn tối đa 3 vòng tự sửa**; nếu vẫn FAIL phải dừng lại báo cáo nguyên nhân cho người dùng.
- **KHÔNG sửa/xóa assertion để ép Pass** khi phát hiện lỗi thật của ứng dụng — giữ nguyên Fail và dùng `/log-bug`.
- Xóa toàn bộ `System.out.println` debug tạm, commented-out code, unused imports/locators và đảm bảo PASS ổn định 2 lần liên tiếp trước khi bàn giao.
