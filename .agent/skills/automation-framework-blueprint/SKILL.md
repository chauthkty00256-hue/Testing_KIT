---
name: automation-framework-blueprint
description: >-
  Thiết kế và khởi tạo nhanh khung Automation Testing (Unit Test JUnit 5 + Mockito, UI POM Selenium 4 + TestNG
  hoặc Playwright, Screenshot & Excel Report Listeners, GitHub Actions CI/CD 2-Job Headless) kế thừa chuẩn từ
  dự án mẫu SOF309_SD21308_TY00256_THKChau và quy trình 6 bước của Anh Tester. Sử dụng khi dự án đã có source code.
---

# Kỹ Năng Định Hướng & Triển Khai Automation Testing (Automation Framework Blueprint)

> Đọc chi tiết cấu trúc thư mục, Maven profiles (`unit-junit5` / `e2e-testng`), Listeners và CI/CD mẫu tại [sample-architecture.md](./references/sample-architecture.md) trước khi sinh mã nguồn framework.

## Quy trình 6 bước triển khai khi dự án có Source Code

### Bước 1: Context & Khảo sát Stack thực tế
1. Kiểm tra công nghệ dự án mới (`pom.xml`, `build.gradle`, `package.json`, `pyproject.toml`...):
   - **Java (Maven/Gradle — Stack mặc định SOF309):** `JUnit 5 + Mockito` (Unit/Integ) + `Selenium 4 + TestNG POM` (UI) + `ScreenshotListener` + `ExcelReportListener`.
   - **TypeScript / JS (nếu dự án dùng Node/React/Next):** Giữ nguyên kiến trúc 2 tầng + POM + Data isolation + CI Headless, ánh xạ sang `Vitest/Jest` + `Playwright Test POM`.
2. Đọc `docs/SPECIFICATIONS.md` và `docs/TEST_CASES.md` để lọc danh sách ca tầng `Unit`, `Integ`, `API`, `UI` theo thứ tự ưu tiên `P1 (smoke)` → `P2 (regression)`.

### Bước 2: Recon — Điều tra mã nguồn & DOM thật (KHÔNG đoán mò)
1. Trích xuất danh sách Endpoint/Route thật từ Controller/Servlet/Router.
2. Inspect HTML/JSP/JSX hoặc DOM thực tế trên trình duyệt (headed viewport `1920x1080` / `1440x900`) để thu thập và xác minh locator theo `.agent/rules/locator_strategy.md`.
3. Ghi nhận mọi điểm lệch giữa đặc tả và mã nguồn thật vào rủi ro `R-xx` trước khi viết test.

### Bước 3: Thiết kế & Dựng khung POM + Listeners + Profiles
1. Dựng bộ khung nền: `BasePage`, `DriverManager` (`ThreadLocal<WebDriver>`), `BaseUiTest` (`@BeforeSuite/@AfterSuite`, cô lập mock data sang `target/test-mock-data/`, `FluentWait` kiểm tra server sẵn sàng), `DataGenerator`.
2. Dựng bộ Listeners:
   - `ScreenshotListener` (`ITestListener`): chụp `screenshots/FAILED_<ClassName>_<methodName>_<yyyyMMdd_HHmmss>.png` khi Fail.
   - `ExcelReportListener` (`ISuiteListener` + `ITestListener`): xuất `reports/TestNG_Results.xlsx` 2 sheet (`Summary` & `TestNG Results`).
3. Cấu hình `testng.xml` (`groups`: `smoke`, `regression`), tách profile build (`unit-junit5` mặc định vs `e2e-testng`) và tạo pipeline CI `.github/workflows/test.yml` (2 job: `unit-test` → `ui-test` Chrome Headless + upload artifacts).

### Bước 4: Chuẩn bị chiến lược Test Data
- Áp dụng skill `test-data-generator`: tách tài khoản Rate Limit, sinh dữ liệu động traceable (`auto_<test>_<ts>`), và đảm bảo mọi test chạy độc lập.

### Bước 5: Sinh Script Unit Test & UI/API Automation
- Chuyển đổi các ca `P1` trước (`@DisplayName("TC_MODULE_XX: ...")` hoặc `description = "TC_MODULE_XX: ..."`), giữ nguyên chuẩn 1-1 với `docs/TEST_CASES.md`.
- Tuyệt đối không `Thread.sleep()`, không đặt assertion trong Page Object, mỗi test có assertion kèm message rõ ràng.

### Bước 6: Thực thi, Self-Fix (tối đa 3 vòng) & Bàn giao
1. Biên dịch (`mvn test-compile`) → chạy Unit Test (`mvn -B test`) → chạy UI Test Headed để debug → chạy Headless (`mvn -B test -Pe2e-testng -Dheadless=true`).
2. Nếu FAIL: kích hoạt skill `flaky-and-locator-healer` để phân tích log + `screenshots/FAILED_*.png`. Giới hạn tối đa **3 vòng tự sửa**; nếu là lỗi thật của ứng dụng → giữ nguyên Fail và dùng `/log-bug`.
3. Xác nhận PASS ổn định 2 lần liên tiếp, dọn file debug tạm và cập nhật cột `Trạng thái` trong `docs/TEST_CASES.md`.
