# NHẬT KÝ ỨNG DỤNG AI TRONG KIỂM THỬ (`AI_LOGS.md` — Minh chứng Y6)

> **Dự án:** Mini Shop (Servlet – JSP) — Môn **SOF309 (Kiểm thử nâng cao cùng AI — Java)**  
> **Công cụ AI:** Google Antigravity IDE cấu hình bằng bộ `.agent/` (Rules, Skills, Workflows theo chuẩn Anh Tester Testing Kit & SOF309).

---

## 1. Giai đoạn 1 — Thiết lập môi trường AI (`.agent/`) & Phân tích đặc tả (Y1–Y2)
- **Cách thực hiện:**
  - Khởi tạo bộ quy chuẩn `.agent/` (`rules/`, `skills/`, `workflows/`) và `GEMINI.md` quy định bắt buộc: giao tiếp Tiếng Việt, nguyên tắc *Zero Hallucination* (không tự bịa nghiệp vụ), chuẩn ID `TC_<MODULE>_<XX>`, gắn `🔶` cho giả thuyết lỗi, chuẩn POM & cấm `Thread.sleep()`.
  - Chạy slash command `/analyze-docs` nạp `BUSINESS_RULES.md`, `README.md`, `Assignment.pdf` để sinh `docs/SPECIFICATIONS.md`, sau đó chạy `/create-test-plan` sinh `docs/TEST_PLAN.md` và `/generate-test-cases` sinh `docs/TEST_CASES.md` + đồng bộ `testcase.md`.
- **Điểm sinh viên kiểm tra & điều chỉnh từ output AI:**
  - Rà soát ngược toàn bộ mã nguồn `src/main/` (tuyệt đối không sửa code DEV) để đối chiếu với `BUSINESS_RULES.md`, phát hiện sớm 3 rủi ro/lỗi thật (`R-01` ở `DiscountService`, `R-02` ở `ProductServlet.doPost`, `R-03` lệch `name="productId"` vs `getParameter("id")` ở `products.jsp`) và bổ sung các ca `🔶` chuyên biệt (`TC_JU_29 🔶`, `TC_JU_30 🔶`, `TC_TN_11 🔶`, `TC_SE_13 🔶`).
  - Bảo đảm số lượng thực thi vượt yêu cầu đề bài: **54 TC** (JUnit 30 TC / 53 lượt chạy, TestNG 11 TC gồm 5 `smoke`, Selenium 13 TC).

---

## 2. Giai đoạn 2 — Sinh Unit Test JUnit 5 & Servlet Test TestNG (Y3–Y4)
- **Cách thực hiện:**
  - Sử dụng workflow `/bootstrap-automation` để sinh bộ test cho `AuthServiceTest`, `ProductServiceTest`, `DiscountServiceTest` (JUnit 5 + `@ParameterizedTest` + `@CsvSource` + `assertThrows`) và `LoginServletTestNG`, `RegisterServletTestNG`, `ProductServletTestNG` (TestNG + Mockito + `groups = {"smoke", "regression"}`).
  - Bổ sung `TestNGReportListener` và `SimpleExcelReportWriter` xuất đồng thời Extent Report HTML (`reports/extent-testng-report.html`) và Excel (`reports/TestNG_Results.xlsx`).
- **Điểm kiểm tra & điều chỉnh:**
  - Đảm bảo `@BeforeEach` / `@BeforeMethod` luôn gọi `DataStore.getInstance().reset()` để các test case độc lập 100%, không bị bẩn trạng thái CSV/in-memory giữa các ca.
  - Xác nhận giữ nguyên 2 ca Fail (`R-01`) ở JUnit và 1 ca Fail (`R-02`) ở TestNG, không sửa assertion để ép Pass.

---

## 3. Giai đoạn 3 — Selenium 4 POM, Debug môi trường & CI/CD (Y4–Y5)
- **Cách thực hiện:**
  - Dựng mô hình Page Object Model (`BasePage`, `LoginPage`, `RegisterPage`, `ProductsPage`, `BaseUiTest`, `DriverManager`, `DataGenerator`, `EmbeddedServerHelper`, `SeleniumReportExtension`).
  - Đọc trực tiếp DOM trong `login.jsp`, `register.jsp`, `products.jsp` để lấy locator thật (`By.id(...)` cho phần tử tĩnh; `By.cssSelector("tr[data-product-code='...'] a.btn-edit")` cho dòng sản phẩm động).
  - Loại bỏ hoàn toàn `Thread.sleep()`, dùng `WebDriverWait` + `clickAndWaitForReload()` với `window.__navMarker`.
- **Sự cố thực tế đã debug & xử lý:**
  1. **Lỗi HTTP 404 (Tomcat 11.0.27):** Phát hiện IntelliJ đang chạy Tomcat 11 ngoài chiếm cổng `8080`; tắt Tomcat ngoài và chạy đúng Embedded Tomcat 10.1 (`AppServer` / `EmbeddedServerHelper`).
  2. **Lỗi `CreateProcess error=4551` khi chạy Selenium trên Windows 11:** Windows Smart App Control chặn `chromedriver.exe` chưa ký số (`NotSigned`); chuyển sang `-Dbrowser=edge` dùng `msedgedriver.exe` bản `158.0.4370.61` có chữ ký số hợp lệ của Microsoft tải từ `msedgedriver.microsoft.com` (do Selenium `4.27.0` còn gọi domain cũ `msedgedriver.azureedge.net`).
  3. **Tối ưu CI/CD (`.github/workflows/ci-tests.yml`):** Tách 3 job (Smoke Gate bắt buộc Pass → Full JUnit & TestNG Regression → Selenium Chrome Headless), tách thư mục `target/ci-reports/junit/` và `target/ci-reports/testng/` để báo cáo Surefire không bị ghi đè nhau trước khi upload Artifacts.

---

## 4. Tổng kết kết quả xác minh cuối cùng
- `mvn -B test -Pjunit`: **51/53 Pass, 2 Fail** (`R-01` — `BUG_DISC_01`)
- `mvn -B test -Ptestng -Dgroups=smoke`: **5/5 Pass** (`BUILD SUCCESS`)
- `mvn -B test -Ptestng`: **10/11 Pass, 1 Fail** (`R-02` — `BUG_PROD_01`)
- `mvn -B test -Pselenium -Dbrowser=edge -Dheadless=true`: **12/13 Pass, 1 Fail** (`R-03` — `BUG_PROD_02`)
