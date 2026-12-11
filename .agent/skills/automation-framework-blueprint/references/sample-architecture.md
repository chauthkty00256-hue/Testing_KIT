# Kiến Trúc Automation Tham Chiếu (Kế Thừa Từ SOF309_SD21308_TY00256_THKChau)

Tài liệu tham chiếu này tổng hợp các mẫu thiết kế đã kiểm chứng từ dự án mẫu V-SPORT (`SOF309_SD21308_TY00256_THKChau`) để tái sử dụng nhanh ngay khi dự án mới có source code.

## 1. Cấu trúc thư mục chuẩn (`src/test/java/` & thư mục gốc)

```text
<project-root>/
├── .github/workflows/test.yml        # CI 2 Job: unit-test -> ui-test (Chrome Headless)
├── docs/
│   ├── SPECIFICATIONS.md             # Đặc tả chuẩn hóa (BR/NFR/AMB)
│   ├── TEST_PLAN.md                  # Kế hoạch kiểm thử (7 mục + bảng R-xx)
│   ├── TEST_CASES.md                 # Bộ kịch bản kiểm thử (10 cột)
│   └── BUG_REPORTS.md                # Nhật ký lỗi
├── mock-data/                        # Dữ liệu seed/mock gốc (không ghi trực tiếp khi chạy test)
├── reports/                          # Báo cáo Excel tự sinh (TestNG_Results.xlsx)
├── screenshots/                      # Ảnh chụp khi Fail (FAILED_<Class>_<method>_<ts>.png)
├── testng.xml                        # Khai báo Suite, Listeners & Groups (smoke, regression)
└── src/test/java/<base-package>/
    ├── controllers/                  # Unit Test Servlet / Controller (JUnit 5 + Mockito)
    ├── service/                      # Unit Test Business Logic (Pricing, Promo, Auth, ...)
    ├── util/                         # Unit Test tiện ích (Phone, Validation, RateLimiter, ...)
    └── ui/
        ├── pages/                    # BasePage + LoginPage + RegisterPage + <Feature>Page
        ├── tests/                    # BaseUiTest + LoginTest + <Feature>FlowTestNGTest
        ├── utils/                    # DriverManager (ThreadLocal) + DataGenerator
        └── listeners/                # ScreenshotListener + ExcelReportListener
```

## 2. Stack chuẩn (Java 17 + Maven) & Tách Profile

| Thành phần | Thư viện / Phiên bản mẫu | Mục đích |
| :--- | :--- | :--- |
| Build & JDK | JDK 17 + Maven (`UTF-8`) | Tách profile `unit-junit5` (mặc định) và `e2e-testng` |
| Unit & Mock | `junit-jupiter` (`5.10.2`) + `mockito-core` (`5.11.0`) | `@ParameterizedTest`, `@CsvSource`, `assertThrows`, `@Timeout` |
| UI Automation | `selenium-java` (`4.20.0`) + `testng` (`7.10.2`) | POM, `WebDriverWait`, `@DataProvider`, `groups`, `ITestListener` |
| Local Server & DB | Embedded Tomcat (`10.1.31`) + H2 In-Memory (`2.2.224`) | Chạy độc lập không phụ thuộc DB/dịch vụ ngoài trên CI |
| Báo cáo Excel | `ExcelReportListener` (OOXML `.xlsx` bằng JDK thuần) | Xuất 2 sheet `Summary` & `TestNG Results`, không cần thư viện ngoài |

### Lệnh chạy chuẩn
- **Unit Test:** `mvn -B test`
- **UI Headless (CI/Local):** `mvn -B test -Pe2e-testng -Dheadless=true -De2e.port=18080`
- **UI Headed (Debug/Demo):** `mvn -B test -Pe2e-testng -Dheadless=false`

## 3. Điểm nhấn thiết kế cốt lõi cần giữ nguyên
- **`BasePage`:** `WebDriverWait(driver, Duration.ofSeconds(15))`; `waitForPageReady()` kiểm tra `document.readyState`; hàm `type()` có fallback JS + dispatch event `input`/`change` nếu `sendKeys` bị rơi ký tự trên Headless.
- **`DriverManager`:** `ThreadLocal<WebDriver>`; tự nhận `CI=true` hoặc `-Dheadless=true` → `--headless=new --no-sandbox --disable-dev-shm-usage --disable-gpu --window-size=1440,900`; tắt Chrome Password Manager (`credentials_enable_service=false`, `profile.password_manager_enabled=false`, `--disable-save-password-bubble`).
- **`BaseUiTest`:** Khởi chạy **1 server duy nhất** cho cả suite (`@BeforeSuite` / `@AfterSuite`), cho phép ghi đè `-De2e.baseUrl=...`, copy file mock sang `target/test-mock-data/`, và dùng `FluentWait` kiểm tra HTTP ready (không `Thread.sleep`).
- **GitHub Actions (`.github/workflows/test.yml`):** `Job 1 (unit-test)` chạy JUnit 5 → `Job 2 (ui-test)` (`needs: unit-test`) setup Chrome qua `browser-actions/setup-chrome@v1` chạy TestNG Headless → luôn upload `target/surefire-reports/`, `screenshots/`, `reports/` (`if: always()`).
