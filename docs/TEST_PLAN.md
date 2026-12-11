# KẾ HOẠCH KIỂM THỬ TỔNG THỂ (TEST PLAN) — MINI SHOP (SERVLET - JSP)

> **Dự án:** Mini Shop — Ứng dụng Web Quản lý Sản phẩm (Servlet – JSP) — Môn **SOF309 (Kiểm thử nâng cao cùng AI — Java)**  
> **Chuẩn tham chiếu:** IEEE 829 · SOF309 · `docs/SPECIFICATIONS.md` · `docs/requirements/BUSINESS_RULES.md` · `docs/requirements/README.md` · `docs/requirements/Assignment.pdf`  
> **Phiên bản:** 1.0  
> **Ngày lập:** 11/12/2026  
> **Nguyên tắc dự án:** Chỉ xây dựng tài liệu và mã nguồn kiểm thử; **tuyệt đối không chỉnh sửa mã nguồn ứng dụng (`src/main/`)**. Mọi kết quả mong đợi bám sát `BUSINESS_RULES.md`, ghi nhận trung thực các lỗi phát hiện được vào `docs/BUG_REPORTS.md`.

---

## 1. Mục Tiêu Kiểm Thử

1. **Xác minh đúng đắn nghiệp vụ cốt lõi (Functional Verification):** Đảm bảo 100% quy tắc nghiệp vụ (`BR-AUTH-01`, `BR-AUTH-02`, `BR-PROD-01`, `BR-PROD-02`, `BR-PROD-03`, `BR-DISC-01`, `BR-DISC-02`, `BR-DISC-03`) và yêu cầu phi chức năng (`NFR-01..NFR-07`) được kiểm chứng đầy đủ bằng các kỹ thuật thiết kế test case chuẩn (`EP`, `BVA`, `DT`, `ST`, `EG`, `SEC`).
2. **Kiểm thử đơn vị tầng Service (Unit Test — JUnit 5 + Mockito):** Bao phủ toàn bộ logic xử lý, giá trị biên và ngoại lệ của 3 lớp `AuthService`, `ProductService`, `DiscountService` (tối thiểu ≥ 12 TC).
3. **Kiểm thử tầng Servlet & Phân nhóm Smoke (TestNG + Mockito):** Xác minh điều hướng HTTP (`GET`/`POST`, `sendRedirect`, `forward`), quản lý phiên (`HttpSession`) và gắn thuộc tính request cho `LoginServlet`, `RegisterServlet`, `ProductServlet` (tối thiểu ≥ 8 TC, trong đó ≥ 3 TC thuộc group `smoke`).
4. **Kiểm thử giao diện đầu-cuối (UI Automation — Selenium WebDriver 4 + POM):** Xây dựng kiến trúc Page Object Model chuẩn (`pages/`, `tests/`, `utils/`, `listeners/`) kiểm thử tự động 3 luồng giao diện: Đăng ký (`/register` ≥ 2 TC), Đăng nhập (`/login` ≥ 2 TC), và Quản lý sản phẩm CRUD + Tìm kiếm (`/products` ≥ 4 TC), tổng tối thiểu ≥ 8 TC.
5. **Phát hiện & Ghi nhận trung thực khuyết tật ứng dụng:** Kiểm chứng và lập báo cáo lỗi chuẩn hóa (`BUG_<MODULE>_<XX>`) cho 3 sai lệch mã nguồn đã phát hiện sớm (`R-01`, `R-02`, `R-03`) mà không nới lỏng assertion để ép Pass.
6. **Tích hợp Báo cáo & CI/CD (GitHub Actions — Y5) + Minh chứng AI (Y6):** Tự động chạy kiểm thử trên GitHub Actions khi `push`/`pull_request`, hỗ trợ chạy nhanh group `smoke`, luôn xuất và tải lên đầy đủ Test Report (Surefire, TestNG HTML, Extent Report) cùng ảnh chụp màn hình (Screenshot) lên Artifacts; lưu đầy đủ minh chứng sử dụng AI ở 5 giai đoạn theo yêu cầu Y6.

---

## 2. Phạm Vi Kiểm Thử

### 2.1. Trong phạm vi (In-Scope)

| Mã Module | Phân hệ | Quy tắc liên kết | Mức độ rủi ro | Tầng kiểm thử | Số TC tối thiểu (Mục tiêu đề xuất) |
| :---: | :--- | :---: | :---: | :---: | :---: |
| **`AUTH`** | Đăng nhập (`/login`), Đăng xuất (`/logout`), Kiểm soát phiên (`HttpSession`) | `BR-AUTH-01`, `NFR-01` | 🟡 Medium | JUnit 5, TestNG (`smoke`), Selenium | ≥ 6 TC *(mục tiêu ~10–12 TC)* |
| **`REG`** | Đăng ký tài khoản (`/register`), kiểm tra mật khẩu & trùng lặp | `BR-AUTH-02` | 🟡 Medium | JUnit 5, TestNG (`smoke`), Selenium | ≥ 6 TC *(mục tiêu ~10–12 TC)* |
| **`PROD`** | Phân quyền `/products` (`GET`/`POST`), Danh sách, Thêm mới, Cập nhật, Tìm kiếm, Xóa | `BR-PROD-01`, `BR-PROD-02`, `BR-PROD-03`, `NFR-01` | 🔴 High | JUnit 5, TestNG (`smoke`), Selenium | ≥ 10 TC *(mục tiêu ~16–20 TC)* |
| **`DISC`** | Tính tổng tiền, giảm giá theo số lượng (`0%`/`5%`/`10%`) & mã giảm giá (`SALE10`, `VIP50K`) | `BR-DISC-01`, `BR-DISC-02`, `BR-DISC-03` | 🔴 High | JUnit 5 *(Unit Test)* | ≥ 6 TC *(mục tiêu ~10–12 TC)* |
| **Tổng cộng** | **4 Phân hệ chính** | **8 BR · 7 NFR · 8 R-xx** | — | **JUnit · TestNG · Selenium** | **≥ 28 TC *(mục tiêu ~46–56 TC)*** |

**Quyết định phạm vi đã chốt theo `AMB-01` và `AMB-02`:**
- **`AMB-01` (Phân quyền `ADMIN` vs `USER`):** Bám sát `BR-PROD-01` — chỉ kiểm thử điều kiện **đã đăng nhập** (`session.getAttribute("currentUser") != null`) cho cả vai trò `ADMIN` và `USER`; ghi nhận việc chưa tách quyền CRUD giữa `ADMIN` và `USER` vào mục rủi ro / đề xuất cải tiến, không đánh lỗi lệch đặc tả.
- **`AMB-02` (Chiến lược cho 3 lỗi thật `R-01`, `R-02`, `R-03`):**
  1. Thiết kế và thực thi các Test Case bám sát 100% `BUSINESS_RULES.md` (gắn nhãn `🔶`), **giữ kết quả `FAIL` trung thực** và lập báo cáo lỗi chi tiết trong `docs/BUG_REPORTS.md`.
  2. Giữ bộ **`smoke`** (`-Dgroups=smoke`) **PASS 100%** (chỉ gắn `smoke` cho các kịch bản luồng cửa ngõ cốt lõi đang hoạt động ổn định, đưa các ca phơi bày lỗi thật `R-01..R-03` vào bộ `regression` / full run).
  3. Cấu hình GitHub Actions sử dụng `if: always()` ở bước upload Artifacts (và chiến lược xử lý exit code phù hợp giữa job `smoke` và job `full`) để **luôn xuất và lưu trữ đầy đủ Test Report + Screenshot** ngay cả khi bộ full ghi nhận lỗi thật từ `src/main/`.

### 2.2. Ngoài phạm vi (Out-of-Scope)
- **Chỉnh sửa mã nguồn sản phẩm (`src/main/`):** Bị cấm tuyệt đối theo nguyên tắc đề bài SOF309.
- **Kiểm thử hiệu năng / chịu tải quy mô lớn:** Không thực hiện Load Test / Stress Test (JMeter, k6) cho Embedded Tomcat.
- **Kiểm thử đa trình duyệt & thiết bị di động:** Không kiểm thử Firefox, Safari, Mobile App; chỉ kiểm thử trên **Google Chrome** desktop viewport chuẩn (`1440x900` / `1920x1080`).
- **Kiểm thử CSDL quan hệ bên ngoài & API REST:** Hệ thống dùng in-memory `DataStore` (CSV) và kiến trúc Servlet–JSP thuần, không có Database SQL hay REST JSON API.
- **Kiểm thử luồng không có trong ứng dụng:** Quên mật khẩu, đổi mật khẩu, khóa/mở khóa tài khoản, giao diện tính giá cho `DiscountService` (`AMB-09`).

---

## 3. Chiến Lược Kiểm Thử

### 3.1. Ma trận Loại kiểm thử — Kỹ thuật — Công cụ

| Loại kiểm thử | Mục tiêu & Phạm vi áp dụng | Kỹ thuật thiết kế Test | Công cụ / Tầng thực thi | Lệnh chạy Maven |
| :--- | :--- | :---: | :--- | :--- |
| **Unit Testing (Tầng Service)** | Kiểm thử toàn bộ hàm nghiệp vụ của `AuthService`, `ProductService`, `DiscountService` độc lập khỏi HTTP/UI; cô lập dữ liệu qua `DataStore.getInstance().reset()` trong `@BeforeEach`. | `EP`, `BVA`, `DT`, `EG` | **JUnit 5** (`5.11.4`), `@ParameterizedTest` + `@CsvSource`, `assertThrows`, **Mockito** (`5.14.2`) | `mvn test -Pjunit` |
| **Servlet / Integration Testing (Tầng Controller)** | Kiểm thử `doGet`, `doPost` của `LoginServlet`, `RegisterServlet`, `ProductServlet` (điều hướng, session, request attributes, xử lý ngoại lệ) bằng cách mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`. | `EP`, `ST`, `DT`, `SEC` | **TestNG** (`7.10.2`), **Mockito** (`5.14.2`), `testng.xml`, `groups = {"smoke", "regression"}` | `mvn test -Ptestng`<br>`mvn test -Ptestng -Dgroups=smoke` |
| **UI End-to-End Automation (Tầng JSP)** | Kiểm thử luồng người dùng thật trên trình duyệt Chrome qua Embedded Tomcat: Đăng ký (`/register`), Đăng nhập & Đăng xuất (`/login`, `/logout`), Quản lý sản phẩm CRUD + Tìm kiếm (`/products`). | `EP`, `BVA`, `ST`, `EG` | **Selenium WebDriver** (`4.27.0`), kiến trúc **POM** (`BasePage`, `LoginPage`, `RegisterPage`, `ProductsPage`), `WebDriverWait`, **ExtentReports** (`5.1.2`), `ScreenshotListener` | `mvn test -Pselenium` *(cần chạy `AppServer` trước)* |
| **Smoke Testing** | Xác minh nhanh các luồng sinh tử trước khi chạy hồi quy đầy đủ (Login thành công, Register thành công, `GET /products` đã/chưa đăng nhập, Thêm/Tìm sản phẩm cơ bản). | Happy Path + Auth Guard | **TestNG** (`groups = {"smoke"}`, ≥ 3 TC — mục tiêu 4–5 TC) | `mvn test -Ptestng -Dgroups=smoke` |
| **Security & Negative Testing** | Kiểm thử truy cập trái phép `GET`/`POST /products` khi chưa đăng nhập (`R-02`), tài khoản bị khóa (`lockeduser`), nhập liệu sai kiểu/null/NaN (`R-05`), kiểm tra dấu hiệu XSS cơ bản (`R-06`). | `SEC`, `EG`, `BVA` | JUnit 5, TestNG, Selenium | Tích hợp trong 3 profile trên |
| **Static Cross-Check & Review** | Đối chiếu đặc tả `BUSINESS_RULES.md` với mã nguồn `src/main/` để phát hiện lỗi tiềm ẩn, xác minh locator thực tế trên JSP (không đoán locator). | Static Analysis | Đọc mã nguồn JSP/Servlet/Service | Thực hiện trước thiết kế TC & POM |

### 3.2. Quy chuẩn kỹ thuật tự động hóa bắt buộc
- **Kiến trúc POM chuẩn (`src/test/java/com/demo/selenium/`):**
  - `pages/`: `BasePage.java`, `LoginPage.java`, `RegisterPage.java`, `ProductsPage.java` — ưu tiên locator `#id` đã xác minh trong JSP, **không đặt assertion nghiệp vụ trong Page class**.
  - `tests/`: `BaseUiTest.java`, `RegisterSeleniumTest.java`, `LoginSeleniumTest.java`, `ProductSeleniumTest.java`.
  - `utils/`: `DriverManager.java` (`ThreadLocal<WebDriver>`, tắt Password Manager Chrome), `DataGenerator.java` (sinh dữ liệu động `auto_<case>_<timestamp>`).
  - `listeners/`: chụp ảnh màn hình tự động vào `screenshots/FAILED_<Class>_<method>_<yyyyMMdd_HHmmss>.png` (và chụp bước quan trọng cho báo cáo Selenium) + xuất **Extent Report** (`reports/extent-report.html`).
- **Cơ chế Wait:** **Nghiêm cấm `Thread.sleep()`**; dùng hoàn toàn `WebDriverWait` + `ExpectedConditions` (timeout 10s) và `FluentWait` kiểm tra healthcheck `http://localhost:8080/login` khi khởi động server.
- **Kỷ luật Self-Fix:** Tối đa 3 vòng tự sửa cho lỗi script/locator/wait; **tuyệt đối không sửa/xóa assertion** để che giấu 3 lỗi thật `R-01`, `R-02`, `R-03`.

---

## 4. Tiêu Chí Vào / Ra / Tạm Dừng & Tiếp Tục

### 4.1. Tiêu chí Vào (Entry Criteria)
1. Tài liệu đặc tả chuẩn hóa `docs/SPECIFICATIONS.md` đã hoàn tất, đủ mã `BR`, `NFR`, `AMB`, `R-xx` và đã chốt 2 điểm `AMB-01`, `AMB-02`.
2. Dự án Maven biên dịch thành công (`mvn test-compile` thoát với mã `0`) trên JDK 17.
3. Ứng dụng `AppServer` khởi chạy ổn định tại `http://localhost:8080` và phản hồi `HTTP 200` tại `/login` trước khi chạy bộ Selenium.
4. Dữ liệu nền trong `src/main/resources/data/users.csv` (3 users) và `products.csv` (4 products) nguyên vẹn theo kho gốc.

### 4.2. Tiêu chí Ra (Exit Criteria)
1. **Độ phủ thiết kế:**
   - Tổng số Test Case thiết kế đạt **≥ 28 TC** (JUnit ≥ 12, TestNG ≥ 8 với ≥ 3 `smoke`, Selenium ≥ 8 gồm Register ≥ 2, Login ≥ 2, CRUD+Search ≥ 4).
   - **100%** quy tắc `BR-AUTH-01..02`, `BR-PROD-01..03`, `BR-DISC-01..03`, `NFR-01..07` và rủi ro `R-01..R-08` được truy vết tới Test Case.
   - Tài liệu Test Case vượt qua **Self-Quality Gate 5 tiêu chí** (cả `docs/TEST_CASES.md` chuẩn 10 cột và đồng bộ đầy đủ sang `testcase.md` nộp bài).
2. **Độ ổn định & Kết quả thực thi:**
   - Nhóm **`smoke`** (`mvn test -Ptestng -Dgroups=smoke`) đạt **100% PASS** ổn định **2 lần chạy liên tiếp**.
   - **100%** Test Case kiểm thử hành vi đúng của hệ thống (không thuộc 3 lỗi thật `R-01..R-03`) đạt **PASS ổn định 2 lần chạy liên tiếp** (không flaky).
   - **100%** ca kiểm thử phơi bày lỗi thật trong `src/main/` (`R-01`, `R-02`, `R-03`) được thực thi, giữ trạng thái **`FAIL` trung thực**, có bằng chứng log/screenshot và đã lập **Bug Report đầy đủ** trong `docs/BUG_REPORTS.md`.
3. **Báo cáo & CI/CD:**
   - Xuất đủ Surefire Report (`target/surefire-reports/`), TestNG HTML Report (`emailable-report.html` / `index.html`), Extent Report (`reports/`) và ảnh chụp màn hình (`screenshots/`).
   - Workflow GitHub Actions chạy thành công cơ chế kích hoạt (`push`/`pull_request`), chạy được riêng group `smoke` và tải lên đầy đủ Artifacts báo cáo.
   - Hoàn thiện tài liệu minh chứng sử dụng AI cho cả 5 giai đoạn theo yêu cầu Y6.

### 4.3. Tiêu chí Tạm dừng & Tiếp tục (Suspension / Resumption Criteria)
- **Tạm dừng (Suspension):**
  - `AppServer` không khởi động được hoặc cổng `8080` bị chiếm dụng khiến toàn bộ bộ Selenium không thể kết nối (`ConnectionRefused`).
  - Lỗi biên dịch Maven hoặc xung đột dependency khiến bộ JUnit/TestNG không thực thi được.
  - Quá trình tự sửa lỗi script Selenium vượt quá **3 vòng liên tiếp** mà chưa xác định rõ nguyên nhân gốc.
- **Tiếp tục (Resumption):**
  - Giải phóng cổng `8080` / sửa lỗi môi trường chạy `AppServer` và xác nhận healthcheck `/login` trả `HTTP 200`.
  - `mvn test-compile` biên dịch sạch và nguyên nhân gốc lỗi script đã được khắc phục.

---

## 5. Môi Trường & Dữ Liệu Kiểm Thử

### 5.1. So sánh Môi trường Thực thi (Local vs CI/CD)

| Thành phần | Môi trường Local (Phát triển & Debug) | Môi trường CI/CD (GitHub Actions) |
| :--- | :--- | :--- |
| **Hệ điều hành** | Windows (PowerShell 5.1) | `ubuntu-latest` (Linux) |
| **Java / Maven** | JDK 17 · Maven 3.9+ | `actions/setup-java@v4` (Temurin JDK 17) + Maven cache |
| **Web Server** | Embedded Tomcat 10.1.34 (`mvn compile exec:java`, cổng `8080`) | Khởi chạy `AppServer` nền trong job Selenium + healthcheck `curl -f http://localhost:8080/login` |
| **Trình duyệt (Selenium)** | Google Chrome — chế độ **Headed** (`-Dheadless=false`) khi debug, **Headless** khi chạy hồi quy | Google Chrome ổn định — bắt buộc **Headless** (`--headless=new --no-sandbox --disable-dev-shm-usage --disable-gpu`) |
| **Kích thước cửa sổ** | `1440x900` (hoặc `1920x1080`) | `1920x1080` (`--window-size=1920,1080`) |
| **Cô lập dữ liệu** | JUnit/TestNG: gọi `DataStore.getInstance().reset()` trước mỗi test.<br>Selenium: dữ liệu động `auto_<case>_<ts>` + dọn dẹp qua UI. | Tương tự Local; mỗi lần chạy CI khởi động `AppServer` mới tinh từ CSV gốc. |
| **Báo cáo đầu ra** | `target/surefire-reports/`, `reports/`, `screenshots/` | Upload toàn bộ `target/surefire-reports/`, `reports/`, `screenshots/` bằng `actions/upload-artifact@v4` với **`if: always()`** |

### 5.2. Dữ liệu kiểm thử nền (Baseline Test Data)

#### Tài khoản mẫu (`src/main/resources/data/users.csv`)
| ID | `username` | `password` | `email` | `role` | `active` | Sử dụng cho |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- |
| `1` | `admin` | `Admin@123` | `admin@minishop.vn` | `ADMIN` | `true` | Login hợp lệ (`smoke`), CRUD sản phẩm |
| `2` | `sinhvien` | `Sv@12345` | `sv01@fpt.edu.vn` | `USER` | `true` | Login hợp lệ (`USER`), test trùng username/email khi đăng ký |
| `3` | `lockeduser` | `Lock@123` | `locked@fpt.edu.vn` | `USER` | `false` | Negative test tài khoản bị khóa (`BR-AUTH-01`) |

#### Sản phẩm mẫu (`src/main/resources/data/products.csv`)
| ID | `code` | `name` | `price` (VND) | `quantity` | `category` | Sử dụng cho |
| :---: | :---: | :--- | :---: | :---: | :--- | :--- |
| `1` | `SP001` | `Ban phim co Keychron K2` | `1850000` | `15` | `Phu kien` | Tìm kiếm theo mã/danh mục, test trùng mã |
| `2` | `SP002` | `Chuot Logitech MX Master 3S` | `2350000` | `8` | `Phu kien` | Test cập nhật (Unit/Servlet/UI), tìm kiếm nhiều kết quả |
| `3` | `SP003` | `Man hinh Dell UltraSharp 24` | `5200000` | `5` | `Man hinh` | Tìm kiếm duy nhất theo `category` |
| `4` | `SP004` | `Tai nghe Sony WH-1000XM5` | `6900000` | `0` | `Am thanh` | Kiểm chứng dữ liệu biên tồn kho `0` |

#### Quy tắc dữ liệu động cho Automation (Selenium & Negative Tests)
- **Tài khoản đăng ký mới:** `auto_u_<HHmmss>` (đảm bảo 4–20 ký tự, chỉ chữ/số/`_`), email `auto_<HHmmss>@test.vn`, mật khẩu `Pass@1234`.
- **Sản phẩm tạo mới trên UI:** mã `AUT<HHmmss>` (tự chuẩn hóa in hoa), tên `San pham Auto <HHmmss>`, giá `150000` (bội số `1000` để không vướng `R-04` trên ca happy path), số lượng `10`, danh mục `Phu kien`.
- **Không xóa/sửa vĩnh viễn** `SP001`–`SP004` trong các ca Selenium độc lập (chỉ xóa sản phẩm do chính ca test vừa tạo ra, hoặc chỉ dùng bản ghi tạo mới cho ca Sửa/Xóa).

---

## 6. Quản Lý Rủi Ro & Biện Pháp Giảm Thiểu

| Mã rủi ro | Mô tả rủi ro | Mức độ | Biện pháp giảm thiểu & Hướng xử lý |
| :---: | :--- | :---: | :--- |
| **`R-01`** | **`[LỆCH MÃ NGUỒN]`** `DiscountService.java` (L36, L40) kiểm tra điều kiện áp mã `SALE10`/`VIP50K` dựa trên `subtotal >= 500_000` thay vì `afterBulk >= 500_000` (`BR-DISC-03`). | **Cao** | Thiết kế ca BVA tại vùng `subtotal >= 500.000` & `afterBulk < 500.000` trong JUnit 5 (`🔶 R-01`); giữ kết quả `FAIL` trung thực và lập `BUG_DISC_01` trong `docs/BUG_REPORTS.md`. |
| **`R-02`** | **`[LỆCH MÃ NGUỒN]`** `ProductServlet.doPost()` (L49–78) thiếu kiểm tra `isAuthenticated(req)`, vi phạm `BR-PROD-01` (cho phép POST ẩn danh thêm/sửa sản phẩm). | **Cao** | Viết TestNG Servlet test cho `doPost()` không có session (`🔶 R-02`), đưa vào nhóm `regression` (không đưa vào `smoke` để giữ `smoke` xanh); giữ `FAIL` trung thực và lập `BUG_PROD_01`. |
| **`R-03`** | **`[LỆCH MÃ NGUỒN]`** `products.jsp` (L40) gửi `name="productId"` trong khi `ProductServlet.doPost()` (L51) đọc `id`, làm hỏng luồng **Cập nhật sản phẩm trên UI** (`BR-PROD-02`). | **Cao** | Viết Selenium UI test cập nhật sản phẩm (`🔶 R-03`), giữ `FAIL` trung thực kèm ảnh `screenshots/FAILED_*.png` và lập `BUG_PROD_02`; tách riêng phần Unit Test `ProductService.update` và TestNG `doPost` (truyền `id`) để chứng minh tầng Service hoạt động đúng, lỗi nằm ở tích hợp JSP↔Servlet. |
| **`R-04`** | `<input type="number" step="1000">` trên `products.jsp` (L54) chặn trình duyệt gửi giá hợp lệ theo `BR-PROD-02` nhưng không chia hết cho 1.000đ (VD: `1`, `500`, `1500`). | **Trung bình** | Tách rõ ca BVA giá (`1`, `0.01`, `1000000000`) ở tầng Unit Test JUnit 5 và dùng bội số `1000` cho ca happy path trên Selenium UI; bổ sung ghi nhận rủi ro UI validation khi bảo vệ. |
| **`R-05`** | `ProductServlet.doPost()` gọi `Double.parseDouble(priceParam)` gây `NullPointerException` nếu thiếu tham số `price`; `Double.NaN` lọt qua kiểm tra miền giá ở `ProductService` và `DiscountService`. | **Trung bình** | Bổ sung ca kiểm thử Negative/Edge trong JUnit & TestNG để đánh giá độ bền vững và ghi nhận khuyến nghị cải tiến. |
| **`R-06`** | Rủi ro bảo mật ứng dụng: không escape HTML/XSS (`${p.name}`, `${keyword}`), xóa bằng `GET`, thiếu CSRF, mật khẩu plaintext, thông báo lỗi đăng nhập để lộ User Enumeration, chưa tách quyền `ADMIN` vs `USER` (`AMB-01`). | **Trung bình** | Kiểm thử bảo mật cơ bản (`SEC`) cho phiên làm việc & đầu vào đặc biệt; tổng hợp đầy đủ khuyến nghị bảo mật vào tài liệu Review (Y6) và phần bảo vệ. |
| **`R-07`** | Ô nhiễm dữ liệu (Data Pollution) giữa các ca Selenium E2E do `AppServer` giữ `DataStore` Singleton trên JVM riêng, không gọi trực tiếp `reset()` được từ test runner. | **Trung bình** | Dùng `DataGenerator` tạo mã/username duy nhất theo timestamp; ca Selenium tạo sản phẩm mới rồi thao tác/xóa chính sản phẩm đó để không làm hỏng dữ liệu mẫu `SP001`–`SP004`. |
| **`R-08`** | Flaky test trên Selenium & CI/CD do `AppServer` khởi động chậm, CDN Bootstrap tải chậm, hoặc popup trình quản lý mật khẩu Chrome chiếm focus. | **Thấp** | Dùng `FluentWait` healthcheck cổng `8080`, `WebDriverWait` cho mọi phần tử, tắt Password Manager trong `ChromeOptions`, chạy `--headless=new --window-size=1920,1080` trên CI và dùng `if: always()` để luôn upload Artifacts. |

---

## 7. Lịch Trình & Sản Phẩm Bàn Giao

### 7.1. Lộ trình thực hiện (7 Giai đoạn)

| Giai đoạn | Hạng mục công việc | Sản phẩm đầu ra (Deliverables) | Trạng thái |
| :---: | :--- | :--- | :---: |
| **GĐ 1** | Quét, phân tích đặc tả & đối chiếu mã nguồn (`src/main/`) | `docs/SPECIFICATIONS.md` (8 BR, 7 NFR, 9 AMB, 8 R-xx) | ✅ Hoàn tất |
| **GĐ 2** | Lập Kế hoạch kiểm thử tổng thể (7 mục chuẩn IEEE 829 / SOF309) | `docs/TEST_PLAN.md` | ✅ Hoàn tất |
| **GĐ 3** | Thiết kế bộ Test Case chi tiết (≥ 28 TC, phủ 6 kỹ thuật & Self-Quality Gate) | `docs/TEST_CASES.md` (chuẩn 10 cột) & đồng bộ `testcase.md` | ⏳ Kế tiếp |
| **GĐ 4** | Triển khai Unit Test JUnit 5 + Mockito (`AuthService`, `ProductService`, `DiscountService`) | `src/test/java/com/demo/junit/*ServiceTest.java` + Surefire Report | ⏳ Chờ triển khai |
| **GĐ 5** | Triển khai Servlet Test TestNG + Mockito & cấu hình nhóm `smoke` | `src/test/java/com/demo/testng/*ServletTestNG.java`, `testng.xml`, TestNG HTML / Extent Report | ⏳ Chờ triển khai |
| **GĐ 6** | Triển khai Selenium WebDriver 4 (POM) + Listeners + Báo cáo lỗi | `src/test/java/com/demo/selenium/{pages,tests,utils,listeners}/`, `reports/`, `screenshots/`, `docs/BUG_REPORTS.md` | ⏳ Chờ triển khai |
| **GĐ 7** | Thiết lập CI/CD GitHub Actions (Y5), tổng hợp minh chứng AI (Y6) & cập nhật kết quả thực thi | `.github/workflows/ci-tests.yml`, `docs/AI_EVIDENCE.md`, cập nhật Pass/Fail trên `testcase.md` & `docs/TEST_CASES.md` | ⏳ Chờ triển khai |

### 7.2. Ma trận sản phẩm bàn giao cho buổi bảo vệ SOF309

| Hạng mục trình bày | JUnit 5 (Service) | TestNG (Servlet + Smoke) | Selenium 4 (UI POM) |
| :--- | :--- | :--- | :--- |
| **Tài liệu Test Case** | Phần 1 trong `testcase.md` & `docs/TEST_CASES.md` (≥ 12 TC) | Phần 2 trong `testcase.md` & `docs/TEST_CASES.md` (≥ 8 TC, ≥ 3 `smoke`) | Phần 3 trong `testcase.md` & `docs/TEST_CASES.md` (≥ 8 TC: Register, Login, CRUD) |
| **Mã nguồn Automation** | `AuthServiceTest.java`, `ProductServiceTest.java`, `DiscountServiceTest.java` | `LoginServletTestNG.java`, `RegisterServletTestNG.java`, `ProductServletTestNG.java` + `testng.xml` | `pages/` (`BasePage`, `LoginPage`, `RegisterPage`, `ProductsPage`) + `tests/` + `utils/` + `listeners/` |
| **Lệnh chạy & Report** | `mvn test -Pjunit` → `target/surefire-reports/` | `mvn test -Ptestng` & `-Dgroups=smoke` → TestNG HTML / Extent Report | `mvn test -Pselenium` → Extent Report + `screenshots/` |
| **Lỗi thật & CI/CD** | `BUG_DISC_01` (`R-01`) · Chạy tự động trên GitHub Actions | `BUG_PROD_01` (`R-02`) · Job `smoke` xanh 100% trên CI | `BUG_PROD_02` (`R-03`) · Upload Report & Screenshot Artifacts (`if: always()`) |
