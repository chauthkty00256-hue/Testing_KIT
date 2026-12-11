---
description: Khởi tạo nhanh khung Automation Testing (Unit Test JUnit 5, Selenium POM + TestNG hoặc Playwright, Screenshot & Excel Listeners, GitHub Actions CI/CD) và chuyển đổi Manual Test Cases khi dự án đã có source code.
skills:
  - automation-framework-blueprint
  - test-data-generator
  - flaky-and-locator-healer
---

> **BẮT BUỘC (MANDATORY SKILL):** Bạn PHẢI nạp và đọc kỹ `.agent/skills/automation-framework-blueprint/SKILL.md`, `.agent/skills/automation-framework-blueprint/references/sample-architecture.md`, `.agent/rules/automation_rules.md` và `.agent/rules/locator_strategy.md` trước khi thực hiện.

# Quy Trình Khởi Tạo Automation Testing Khi Có Source Code (`/bootstrap-automation`)

## Các bước thực hiện

### Bước 1: Kiểm tra Source Code & Recon thực tế (KHÔNG đoán mò)
- Kiểm tra sự hiện diện của mã nguồn ứng dụng (`src/`, `pom.xml`, `package.json`, ...). Nếu workspace chưa có source code → dừng lại thông báo rõ quy trình này dùng sau khi đã có mã nguồn.
- Khảo sát thực tế từ mã nguồn & DOM:
  - Stack công nghệ & build tool (mặc định đồng bộ Java 17 + Maven + JUnit 5 + Selenium 4 POM + TestNG nếu là dự án Java; ánh xạ tương đương nếu là Node/Python).
  - Danh sách Endpoint/Router thật và Locator thật (`id`, `data-testid`, `name`, CSS selector).
  - Cơ chế khởi chạy server local & dữ liệu seed/mock.
- Đối chiếu với `docs/SPECIFICATIONS.md` & `docs/TEST_CASES.md`, ghi nhận mọi điểm lệch thành `R-xx`.

### Bước 2: Trình bày kế hoạch dựng khung (`⏸️ CHECKPOINT`)
- Trình bày ngắn gọn cấu trúc sẽ tạo theo chuẩn mẫu `SOF309_SD21308_TY00256_THKChau`:
  1. Tầng Unit Test (`unit-junit5`: JUnit 5 + Mockito) cho các ca `Unit`/`Integ`.
  2. Tầng UI Automation POM (`e2e-testng`: `BasePage`, `<Feature>Page`, `DriverManager` ThreadLocal, `BaseUiTest` với `FluentWait`, `testng.xml` nhóm `smoke`/`regression`).
  3. Listeners tự động (`ScreenshotListener` → `screenshots/`, `ExcelReportListener` → `reports/TestNG_Results.xlsx`).
  4. CI/CD GitHub Actions (`.github/workflows/test.yml` 2 job `unit-test` → `ui-test` Chrome Headless + upload artifacts).
- Chờ người dùng xác nhận trước khi sinh file code hàng loạt.

### Bước 3: Dựng khung & Chuyển đổi bộ Smoke (`P1`)
- Tạo các lớp nền (`BasePage`, `DriverManager`, `BaseUiTest`, `DataGenerator`, `ScreenshotListener`, `ExcelReportListener`, `testng.xml`, `.github/workflows/test.yml`).
- Chuyển đổi các ca `P1` từ `docs/TEST_CASES.md` sang mã nguồn kiểm thử, gắn `@DisplayName` / `description` chứa đúng `TC_<MODULE>_<XX>`.

### Bước 4: Thực thi, Self-Fix (tối đa 3 vòng) & Bàn giao
- Biên dịch & chạy Unit Test (`mvn -B test`) + UI Test (headed debug rồi headless `mvn -B test -Pe2e-testng -Dheadless=true`).
- Nếu có test FAIL: dùng skill `flaky-and-locator-healer` đọc log + `screenshots/FAILED_*.png` để tự sửa lỗi script (tối đa 3 vòng); nếu là lỗi thật của ứng dụng → giữ nguyên Fail và dùng `/log-bug`.
- Xác nhận PASS ổn định 2 lần liên tiếp, dọn file debug tạm và cập nhật cột `Trạng thái` trong `docs/TEST_CASES.md`.
