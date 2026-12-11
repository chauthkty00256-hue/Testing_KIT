# ĐẶC TẢ YÊU CẦU KIỂM THỬ — MINI SHOP (SERVLET - JSP)

> **Dự án:** Mini Shop — Ứng dụng Web Quản lý Sản phẩm (Servlet – JSP) — Môn **SOF309 (Kiểm thử nâng cao cùng AI — Java)**  
> **Vai trò tài liệu:** Nguồn sự thật chuẩn hóa (Source of Truth) phục vụ lập `docs/TEST_PLAN.md`, thiết kế `docs/TEST_CASES.md` / `testcase.md` và triển khai Automation Testing (JUnit 5, TestNG, Selenium WebDriver POM, GitHub Actions CI/CD).  
> **Ngày chuẩn hóa:** 11/12/2026  
> **Nguyên tắc bắt buộc từ đề bài:** Chỉ phát triển phần **Tài liệu & Code Kiểm thử**; **TUYỆT ĐỐI KHÔNG chỉnh sửa mã nguồn DEV trong `src/main/`**. Mọi hành vi kỳ vọng (Expected Result) phải bám sát `docs/requirements/BUSINESS_RULES.md` và ghi nhận trung thực kết quả chạy thực tế.

---

## 1. Kiểm Kê Tài Liệu Đầu Vào & Tổng Quan Hệ Thống

### 1.1. Danh sách tài liệu đã kiểm kê & đối chiếu

| STT | Tệp tin | Định dạng | Phạm vi & Vai trò | Trạng thái đọc |
| :---: | :--- | :---: | :--- | :---: |
| 1 | `docs/requirements/BUSINESS_RULES.md` | Markdown | **Nguồn chuẩn nghiệp vụ chính**: quy tắc Đăng nhập, Đăng ký, Quản lý sản phẩm, Tính tiền & Giảm giá | Đã đọc đầy đủ (58 dòng) |
| 2 | `docs/requirements/README.md` | Markdown | **Đề bài thực hành SOF309**: yêu cầu số lượng TC (≥ 28), 3 công cụ (JUnit/TestNG/Selenium), Test Report, bảng bảo vệ, dữ liệu mẫu & lệnh chạy | Đã đọc đầy đủ (84 dòng) |
| 3 | `docs/requirements/Assignment.pdf` | PDF (4 trang) | **Đề Assignment tổng quát FPT Polytechnic**: yêu cầu Y1–Y6, minh chứng sử dụng AI (Y6), tiêu chí đóng gói & thang điểm A/B/C/D | Đã đọc đầy đủ (4/4 trang) |
| 4 | `testcase.md` (thư mục gốc) | Markdown | Khung biểu mẫu nộp Test Case chia 3 phần (JUnit 5, TestNG, Selenium) kèm 3 dòng ví dụ mẫu | Đã đọc đầy đủ (33 dòng) |
| 5 | `pom.xml` & `testng.xml` | XML | Cấu hình thư viện & 3 Maven Profiles (`junit`, `testng`, `selenium`) | Đã đối chiếu |
| 6 | `src/main/` *(chỉ đọc — không sửa)* | Java / JSP / CSV | Mã nguồn thật của hệ thống (`AppServer`, `DataStore`, 2 Models, 3 Services, 4 Servlets, 4 JSPs, 2 file CSV) dùng để xác minh endpoint, locator, thông báo lỗi thực tế và phát hiện rủi ro lệch đặc tả (`R-xx`) | Đã đối chiếu đầy đủ (17 tệp) |

> **Lưu ý:** Không có tệp hình ảnh Wireframe/Mockup trong `docs/requirements/`; giao diện thực tế được xác minh trực tiếp qua 4 tệp JSP (`index.jsp`, `login.jsp`, `register.jsp`, `products.jsp`).

### 1.2. Tổng quan dự án & Kiến trúc kỹ thuật
- **Tên hệ thống:** Mini Shop (`com.demo:mini-shop-servlet:1.0-SNAPSHOT`).
- **Mục tiêu ứng dụng:** Hỗ trợ đăng ký tài khoản, đăng nhập/đăng xuất, quản lý danh mục sản phẩm (xem, tìm kiếm, thêm, sửa, xóa) và xử lý nghiệp vụ tính tiền kèm giảm giá theo số lượng / mã giảm giá.
- **Công nghệ & Nền tảng:**
  - Java 17, Maven (đóng gói `war`), **Embedded Tomcat 10.1.34** chạy tại `http://localhost:8080` (`com.demo.AppServer`).
  - Jakarta Servlet & JSP + JSTL 3.0 (`jakarta.tags.core`, `jakarta.tags.fmt`), giao diện sử dụng Bootstrap 5.3.3 qua CDN (`cdn.jsdelivr.net`).
  - Lưu trữ dữ liệu: **In-memory Singleton `DataStore`** nạp từ 2 tệp CSV trong classpath (`/data/users.csv`, `/data/products.csv`), hỗ trợ `DataStore.getInstance().reset()` để khôi phục dữ liệu mẫu khi chạy kiểm thử (không dùng CSDL ngoài, không ghi ngược thay đổi xuống file CSV).
- **Công cụ kiểm thử được cấu hình sẵn trong `pom.xml`:**
  - **JUnit 5** (`5.11.4`) + **Mockito** (`5.14.2`) — profile `junit` *(mặc định)*: `**/junit/*Test.java`.
  - **TestNG** (`7.10.2`) + **Mockito** (`5.14.2`) — profile `testng`: chạy qua `testng.xml` (`com.demo.testng.*`), hỗ trợ `-Dgroups=smoke`.
  - **Selenium WebDriver** (`4.27.0`) — profile `selenium`: `**/selenium/**/*Test.java`.
  - **ExtentReports** (`5.1.2`) + Maven Surefire Plugin (`3.5.2`).
- **Phạm vi yêu cầu học thuật (từ `Assignment.pdf` & `README.md`):**
  - **Y1:** Build và chạy ứng dụng hoàn chỉnh (`mvn compile exec:java` → `http://localhost:8080`).
  - **Y2:** Thiết kế Test Plan & tối thiểu **28 Test Cases** (JUnit ≥ 12, TestNG ≥ 8 với ≥ 3 `smoke`, Selenium ≥ 8: Register ≥ 2, Login ≥ 2, CRUD + Tìm kiếm ≥ 4).
  - **Y3:** Cài đặt & chạy Unit Test JUnit 5 (`AuthService`, `ProductService`, `DiscountService`) và Servlet Test TestNG (`LoginServlet`, `RegisterServlet`, `ProductServlet`).
  - **Y4:** Viết Selenium E2E UI Test theo mô hình **Page Object Model (POM)** cho 3 luồng (`/register`, `/login`, `/products`).
  - **Y5:** GitHub Actions CI/CD chạy tự động khi `push`/`pull_request`, hỗ trợ chạy group `smoke` và upload Test Report + Screenshot lên Artifacts.
  - **Y6:** Lưu đầy đủ minh chứng sử dụng AI ở 5 giai đoạn (Thiết kế Test Plan/TC, Viết POM/Script, Debug stack trace, Viết GitHub Actions YAML, Review & tối ưu code).

---

## 2. Ma Trận Vai Trò & Phân Quyền (Roles / RBAC)

| Vai trò | `role` trong CSV | `active` | Tài khoản mẫu | Trang chủ sau đăng nhập | Phạm vi quyền theo Đặc tả (`BUSINESS_RULES.md`) | Quan sát thực tế từ mã nguồn (`src/main/`) |
| :--- | :---: | :---: | :--- | :---: | :--- | :--- |
| **Khách (Chưa đăng nhập)** | *(không có session)* | N/A | — | `/login` | Được truy cập `/login`, `/register`. **Bị chặn** mọi thao tác `GET` và `POST` trên `/products` (chuyển hướng về `/login`) (`BR-PROD-01`). | `GET /products` chuyển hướng về `/login`, nhưng **`POST /products` KHÔNG kiểm tra session** *(xem `R-02`)*. |
| **Người dùng thường (Active)** | `USER` | `true` | `sinhvien` *(và mọi user mới đăng ký)* | `/products` | Đăng nhập được (`BR-AUTH-01`); sau khi đăng nhập được thao tác trên `/products` (`BR-PROD-01`). Không có quy định tách quyền với `ADMIN` *(xem `AMB-01`)*. | Toàn quyền xem, tìm kiếm, thêm, sửa, xóa trên `/products` và đăng xuất `/logout`. |
| **Người dùng bị khóa** | `USER` | `false` | `lockeduser` | *(bị từ chối)* | **Không được đăng nhập** (`BR-AUTH-01`). | Ném `IllegalStateException("Tai khoan da bi khoa")` trước cả bước đối chiếu mật khẩu. |
| **Quản trị viên (Active)** | `ADMIN` | `true` | `admin` | `/products` | Đăng nhập được (`BR-AUTH-01`); thao tác trên `/products` (`BR-PROD-01`). Không có tính năng riêng cho `ADMIN` trong đặc tả *(xem `AMB-01`)*. | Quyền trên ứng dụng giống hệt `USER` (active). |

> **Cô lập dữ liệu theo tenant/chi nhánh:** Không áp dụng (ứng dụng dùng chung 1 danh sách sản phẩm toàn hệ thống trong `DataStore`).

---

## 3. Phân Rã Phân Hệ (Modules) & Quan Hệ Phụ Thuộc

| Mã Module | Tên Phân hệ | Mã BR liên quan | Thành phần mã nguồn (`src/main/`) | Tầng kiểm thử mục tiêu | Quan hệ phụ thuộc (Dependencies) |
| :---: | :--- | :---: | :--- | :---: | :--- |
| **`AUTH`** | Xác thực & Phiên làm việc (Đăng nhập, Đăng xuất) | `BR-AUTH-01` | `AuthService.login`, `LoginServlet`, `LogoutServlet`, `index.jsp`, `login.jsp`, `DataStore` | JUnit 5, TestNG (`smoke`), Selenium | Phụ thuộc `DataStore` (`users.csv`) và `REG` (tài khoản mới đăng ký). Cung cấp `session.currentUser` cho `PROD`. |
| **`REG`** | Đăng ký Tài khoản | `BR-AUTH-02` | `AuthService.register`, `AuthService.isValidPassword`, `RegisterServlet`, `register.jsp`, `DataStore` | JUnit 5, TestNG (`smoke`), Selenium | Phụ thuộc `DataStore` (`users.csv`). Sau khi đăng ký thành công chuyển hướng sang `AUTH` (`/login?registered=true`). |
| **`PROD`** | Quản lý Sản phẩm (Phân quyền, Xem, Tìm kiếm, Thêm, Sửa, Xóa) | `BR-PROD-01`, `BR-PROD-02`, `BR-PROD-03` | `ProductService`, `ProductServlet`, `products.jsp`, `DataStore` | JUnit 5, TestNG (`smoke`), Selenium | Phụ thuộc bắt buộc vào `AUTH` (`HttpSession.getAttribute("currentUser") != null`) và `DataStore` (`products.csv`). |
| **`DISC`** | Tính tiền & Giảm giá (Bulk Discount & Coupon) | `BR-DISC-01`, `BR-DISC-02`, `BR-DISC-03` | `DiscountService.calculateFinalPrice` | JUnit 5 *(không có Servlet/JSP)* | Độc lập hoàn toàn (pure business logic, không phụ thuộc `DataStore` hay `HttpSession`). |

---

## 4. Đặc Tả Chi Tiết Quy Tắc Nghiệp Vụ (`BR`) & Trường Dữ Liệu

> **Quy ước ghi nhận:** Phần **Thông báo lỗi** tách rõ `(Đặc tả)` (trích đúng `BUSINESS_RULES.md`) và `(Mã nguồn)` (trích nguyên văn từ `src/main/` để làm căn cứ kiểm thử tự động, không tự bịa).

---

### 4.1. Phân hệ `AUTH` — Xác thực & Phiên làm việc

#### Quy tắc nghiệp vụ
- **`BR-AUTH-01` — Đăng nhập (`AuthService.login` / `LoginServlet`):**
  1. `username` và `password` không được rỗng hoặc `null`.
  2. Tài khoản phải tồn tại trong danh sách người dùng (`users.csv` / `DataStore`).
  3. Tài khoản phải ở trạng thái hoạt động (`active == true`). Tài khoản bị khóa (`lockeduser`) không được đăng nhập.
  4. Mật khẩu phải khớp chính xác (phân biệt hoa/thường).
  5. Đăng nhập thành công: lưu đối tượng `User` vào `HttpSession` với tên thuộc tính `"currentUser"` và chuyển hướng (`sendRedirect`) sang `/products`.
- **Hành vi bổ sung quan sát từ mã nguồn (`LogoutServlet`, `index.jsp`, `LoginServlet.doGet`):**
  - `GET /` (`index.jsp`): chuyển hướng sang `/login`.
  - `GET /login?registered=true`: gắn thông báo thành công `"Dang ky thanh cong! Vui long dang nhap."` (`#success-msg`) rồi forward tới `login.jsp`.
  - `GET /logout` (`LogoutServlet`): nếu có session hiện hành thì gọi `session.invalidate()`, sau đó chuyển hướng sang `/login` *(chưa được mô tả trong `BUSINESS_RULES.md` — xem `AMB-06`)*.

#### Bảng đặc tả trường dữ liệu & Validation (`AUTH`)

| Trường (Label / Field) | Loại UI / Kiểu | Bắt buộc | Ràng buộc dữ liệu (Min/Max/Regex/Trùng lặp/Mặc định) | Thông báo lỗi (Đặc tả vs Mã nguồn thực tế) |
| :--- | :---: | :---: | :--- | :--- |
| Tên đăng nhập (`username`, `#username`) | `<input type="text">` / `String` | Có | Không `null`, không rỗng/toàn khoảng trắng (`isBlank`). Phải tồn tại trong `DataStore`. *(Mã nguồn: so khớp `equalsIgnoreCase(username.trim())` — xem `AMB-04`)* | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** Rỗng → `"Ten dang nhap va mat khau khong duoc de trong"` (`IllegalArgumentException`); Không tồn tại → `"Tai khoan khong ton tai"` (`IllegalArgumentException`); Bị khóa → `"Tai khoan da bi khoa"` (`IllegalStateException`) |
| Mật khẩu (`password`, `#password`) | `<input type="password">` / `String` | Có | Không `null`, không rỗng/toàn khoảng trắng (`isBlank`). Khớp chính xác chuỗi mật khẩu đã lưu (phân biệt hoa/thường, không trim). | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** Rỗng → `"Ten dang nhap va mat khau khong duoc de trong"` (`IllegalArgumentException`); Sai MK → `"Mat khau khong chinh xac"` (`IllegalArgumentException`) |

#### Thứ tự kiểm tra & Luồng xử lý (`AUTH`)
1. **Thứ tự ưu tiên validation trong `AuthService.login`:** `isBlank(username/password)` → `Tài khoản tồn tại` → `user.isActive()` → `password.equals()`.
2. **Happy Path:** `POST /login` với tài khoản tồn tại, `active = true`, đúng mật khẩu → tạo/lấy `HttpSession`, đặt `currentUser`, `sendRedirect("/products")`.
3. **Exception Paths:** Ném `IllegalArgumentException` hoặc `IllegalStateException` → `LoginServlet` bắt lỗi, đặt attribute `error = e.getMessage()` và giữ lại `username`, forward về `/WEB-INF/views/login.jsp` (hiển thị `#error-msg`).

---

### 4.2. Phân hệ `REG` — Đăng ký Tài khoản

#### Quy tắc nghiệp vụ
- **`BR-AUTH-02` — Đăng ký (`AuthService.register` / `RegisterServlet`):**
  1. `username`: độ dài từ **4 đến 20 ký tự**, chỉ gồm chữ cái (`a-z`, `A-Z`), chữ số (`0-9`) và dấu gạch dưới (`_`). Không được trùng với tài khoản đã có (**không phân biệt hoa/thường**).
  2. `email`: đúng định dạng email hợp lệ và không được trùng với email đã đăng ký *(mã nguồn so trùng không phân biệt hoa/thường)*.
  3. `password`: độ dài từ **6 đến 20 ký tự**, bắt buộc chứa **ít nhất 1 chữ hoa** và **ít nhất 1 chữ số**.
  4. `confirmPassword`: phải khớp chính xác với `password`.
  5. Đăng ký thành công: tạo user mới với `role = "USER"`, `active = true` (ID tự tăng trong `DataStore`), và chuyển hướng sang `/login?registered=true`.

#### Bảng đặc tả trường dữ liệu & Validation (`REG`)

| Trường (Label / Field) | Loại UI / Kiểu | Bắt buộc | Ràng buộc dữ liệu (Min/Max/Regex/Trùng lặp/Mặc định) | Thông báo lỗi (Đặc tả vs Mã nguồn thực tế) |
| :--- | :---: | :---: | :--- | :--- |
| Username (`username`, `#username`) | `<input type="text">` / `String` | Có | Không rỗng; sau `trim()` khớp `^[a-zA-Z0-9_]{4,20}$` (Min: 4, Max: 20). Không trùng username đã tồn tại (không phân biệt hoa/thường). | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** Sai định dạng/rỗng → `"Username phai tu 4-20 ky tu (chi gom chu, so, dau _)"`; Trùng → `"Username da ton tai"` |
| Email (`email`, `#email`) | `<input type="text">` / `String` | Có | Không rỗng; sau `trim()` khớp `^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`. Không trùng email đã tồn tại (không phân biệt hoa/thường). | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** Sai định dạng/rỗng → `"Email khong dung dinh dang"`; Trùng → `"Email da duoc su dung"` |
| Mật khẩu (`password`, `#password`) | `<input type="password">` / `String` | Có | Không `null`; độ dài `6..20` ký tự; có ≥ 1 ký tự `isUpperCase` và ≥ 1 ký tự `isDigit` (`AuthService.isValidPassword`). Không trim. | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** `"Mat khau phai tu 6-20 ky tu, chua it nhat 1 chu hoa va 1 chu so"` |
| Xác nhận mật khẩu (`confirmPassword`, `#confirmPassword`) | `<input type="password">` / `String` | Có | `password.equals(confirmPassword)` (khớp chính xác, phân biệt hoa/thường). | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** `"Xac nhan mat khau khong khop"` |

#### Thứ tự kiểm tra & Luồng xử lý (`REG`)
1. **Thứ tự ưu tiên validation trong `AuthService.register`:** `username` (format/rỗng) → `email` (format/rỗng) → `password` (policy) → `confirmPassword` (khớp) → `username` (trùng) → `email` (trùng).
2. **Happy Path:** `POST /register` hợp lệ → lưu `User(id_auto, username.trim(), password, email.trim(), "USER", true)` vào `DataStore` → `sendRedirect("/login?registered=true")`.
3. **Exception Paths:** Ném `IllegalArgumentException` → `RegisterServlet` đặt `error = e.getMessage()`, giữ lại `username` và `email`, forward về `/WEB-INF/views/register.jsp` (`#error-msg`).

---

### 4.3. Phân hệ `PROD` — Quản lý Sản phẩm

#### Quy tắc nghiệp vụ
- **`BR-PROD-01` — Phân quyền truy cập:**
  - Mọi thao tác trên `/products` (cả **`GET`** và **`POST`**) đều yêu cầu người dùng đã đăng nhập (`session != null && session.getAttribute("currentUser") != null`).
  - Nếu chưa đăng nhập, hệ thống phải chuyển hướng (`sendRedirect`) về `/login`.
  - ⚠️ **Phát hiện mâu thuẫn mã nguồn (`R-02`):** `ProductServlet.doPost()` **không kiểm tra `isAuthenticated(req)`**, chỉ `doGet()` có kiểm tra.
- **`BR-PROD-02` — Ràng buộc dữ liệu Sản phẩm (Thêm mới & Cập nhật):**
  - `code` (Mã sản phẩm): không được rỗng; không được trùng với sản phẩm khác (không phân biệt hoa/thường); **khi cập nhật cho phép giữ nguyên mã của chính mình**; hệ thống tự chuẩn hóa viết hoa (`toUpperCase()`).
  - `name` (Tên sản phẩm): độ dài từ **3 đến 100 ký tự** (tính sau `trim()`).
  - `price` (Đơn giá): phải **> 0** và **≤ 1.000.000.000** (1 tỷ).
  - `quantity` (Số lượng tồn): từ **0 đến 10.000**.
  - `category` (Danh mục): không được rỗng.
  - ⚠️ **Phát hiện mâu thuẫn mã nguồn (`R-03`):** Trên `products.jsp` (dòng 40), thẻ hidden ID có thuộc tính `name="productId"`, trong khi `ProductServlet.doPost()` (dòng 51) đọc `req.getParameter("id")` → mọi thao tác Cập nhật qua UI đều nhận `idParam == null` và bị xử lý nhầm thành Thêm mới!
- **`BR-PROD-03` — Tìm kiếm & Xóa:**
  - **Tìm kiếm (`ProductService.search(keyword)`):** tìm chứa chuỗi con (`contains`) theo `code`, `name`, hoặc `category` (không phân biệt hoa/thường). Nếu `keyword` là `null` hoặc rỗng/toàn khoảng trắng thì trả về toàn bộ danh sách sản phẩm (`findAll()`).
  - **Xóa (`ProductService.delete(id)`):** trả về `true` nếu tìm thấy và xóa thành công; trả về `false` nếu `id` không tồn tại.

#### Bảng đặc tả trường dữ liệu & Validation (`PROD`)

| Trường (Label / Field) | Loại UI / Kiểu | Bắt buộc | Ràng buộc dữ liệu (Min/Max/Regex/Trùng lặp/Mặc định) | Thông báo lỗi (Đặc tả vs Mã nguồn thực tế) |
| :--- | :---: | :---: | :--- | :--- |
| ID sản phẩm (`#product-id`, JSP `name="productId"` ⚠️ vs Servlet đọc `id`) | `<input type="hidden">` / `int` | Khi cập nhật / xóa | Rỗng → Thêm mới; có số nguyên dương → Cập nhật bản ghi tương ứng. Khi cập nhật/xóa, ID phải tồn tại trong `DataStore`. | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** Update ID không tồn tại → `"Khong tim thay san pham co ID: <id>"`; Delete không thấy → `"Khong tim thay san pham de xoa"`; ID không phải số → `"ID san pham khong hop le"` |
| Mã sản phẩm (`code`, `#product-code`) | `<input type="text">` / `String` | Có | Không `null`/rỗng. Không trùng sản phẩm khác (case-insensitive; cho phép giữ nguyên mã khi sửa chính mình). Tự chuẩn hóa `trim().toUpperCase()`. *(Không quy định max length — xem `AMB-05`)* | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** Rỗng → `"Ma san pham khong duoc de trong"`; Trùng → `"Ma san pham da ton tai: <code.trim()>"` |
| Tên sản phẩm (`name`, `#product-name`) | `<input type="text">` / `String` | Có | Không `null`; sau `trim()` có độ dài **3 đến 100 ký tự** (Min: 3, Max: 100). | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** `"Ten san pham phai tu 3-100 ky tu"` |
| Giá (VND) (`price`, `#product-price`) | `<input type="number" step="1000">` ⚠️ / `double` | Có | `> 0` và `<= 1.000.000.000`. *(Trên UI có `step="1000"` gây xung đột với đặc tả — xem `R-04`, `AMB-05`)* | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** Sai kiểu số → `"Gia hoac so luong phai la so hop le"`; Ngoài miền → `"Gia san pham phai lon hon 0 va <= 1 ty"` |
| Số lượng (`quantity`, `#product-quantity`) | `<input type="number">` / `int` | Có | `>= 0` và `<= 10.000` (Min: 0, Max: 10.000). | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** Sai kiểu số → `"Gia hoac so luong phai la so hop le"`; Ngoài miền → `"So luong phai tu 0 den 10000"` |
| Danh mục (`category`, `#product-category`) | `<input type="text">` / `String` | Có | Không `null`/rỗng. *(Không quy định max length / danh sách cố định — xem `AMB-05`)* | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** `"Danh muc khong duoc de trong"` |
| Từ khóa tìm kiếm (`keyword`, `#search-input`) | `<input type="text">` / `String` | Không | Rỗng/null → trả về tất cả. Có giá trị → lọc `trim().toLowerCase()` chứa trong `code`, `name`, hoặc `category`. | Không có thông báo lỗi; không khớp trả về danh sách rỗng (bảng không có dòng `<tr>`). |

#### Thứ tự kiểm tra & Luồng xử lý (`PROD`)
1. **Thứ tự ưu tiên validation trong `ProductService.validateProductInput`:** `code` (rỗng) → `name` (3..100) → `price` (`> 0` & `<= 1e9`) → `quantity` (`0..10000`) → `category` (rỗng) → *(tiếp theo trong `create`/`update`)* tìm ID tồn tại (chỉ `update`) → kiểm tra trùng `code`.
2. **Thông báo thành công (từ `ProductServlet`):**
   - Thêm mới: `"Them san pham thanh cong!"` (`#success-msg`)
   - Cập nhật: `"Cap nhat san pham thanh cong!"` (`#success-msg`)
   - Xóa: `"Xoa san pham thanh cong!"` (`#success-msg`)
3. **Routes & Thao tác trên `/products`:**
   - `GET /products` → Hiển thị toàn bộ danh sách.
   - `GET /products?keyword=<kw>` → Tìm kiếm theo từ khóa.
   - `GET /products?action=edit&id=<id>` → Nạp thông tin sản phẩm vào `editingProduct` để hiển thị lên form sửa.
   - `GET /products?action=delete&id=<id>` → Xóa sản phẩm theo `id`, hiển thị lại danh sách kèm thông báo.
   - `POST /products` → Nếu `id` rỗng thì thêm mới, có `id` thì cập nhật, sau đó forward lại `products.jsp`.

---

### 4.4. Phân hệ `DISC` — Tính tiền & Giảm giá

#### Quy tắc nghiệp vụ (`DiscountService.calculateFinalPrice(double unitPrice, int quantity, String couponCode)`)
- **`BR-DISC-01` — Ràng buộc đầu vào:**
  - `unitPrice` phải **`> 0`**.
  - `quantity` phải **`> 0`**.
- **`BR-DISC-02` — Giảm giá theo số lượng (Bulk Discount):**
  - Tính tổng tiền ban đầu: `subtotal = unitPrice * quantity`.
  - Mức giảm theo số lượng:
    - `quantity` từ **1 đến 4**: `0%` (`bulkRate = 0.0`).
    - `quantity` từ **5 đến 9**: giảm **5%** trên `subtotal` (`bulkRate = 0.05`).
    - `quantity` từ **10 trở lên**: giảm **10%** trên `subtotal` (`bulkRate = 0.10`).
  - Tiền sau giảm theo số lượng: `afterBulk = subtotal * (1.0 - bulkRate)`.
- **`BR-DISC-03` — Áp mã giảm giá (Coupon) — tính trên `afterBulk`:**
  - Không nhập mã (`null` hoặc rỗng/toàn khoảng trắng): không giảm thêm (`couponDiscount = 0`).
  - Mã **`SALE10`**:
    - Nếu **`afterBulk >= 500.000`**: giảm thêm **10%** trên `afterBulk`, nhưng **tối đa 100.000đ** (`min(afterBulk * 0.10, 100.000)`).
    - Nếu **`afterBulk < 500.000`**: không được giảm thêm (`couponDiscount = 0`).
  - Mã **`VIP50K`**:
    - Nếu **`afterBulk >= 500.000`**: giảm thẳng **50.000đ**.
    - Nếu **`afterBulk < 500.000`**: không được giảm thêm (`couponDiscount = 0`).
  - Mã khác bất kỳ: ném **`IllegalArgumentException("Ma giam gia khong hop le: ...")`**.
  - Giá cuối cùng: `max(0, afterBulk - couponDiscount)`.
  - ⚠️ **Phát hiện mâu thuẫn mã nguồn (`R-01`):** `DiscountService.java` (dòng 36 và 40) kiểm tra `if (subtotal >= MIN_ORDER_FOR_COUPON)` thay vì `if (afterBulk >= MIN_ORDER_FOR_COUPON)`.

#### Bảng đặc tả tham số & Validation (`DISC`)

| Tham số | Kiểu | Bắt buộc | Ràng buộc dữ liệu (Min/Max/Giá trị hợp lệ) | Thông báo lỗi (Đặc tả vs Mã nguồn thực tế) |
| :--- | :---: | :---: | :--- | :--- |
| `unitPrice` | `double` | Có | `> 0` *(không quy định giới hạn trên hay số lẻ thập phân — xem `AMB-07`)* | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** `"Don gia phai lon hon 0"` (`IllegalArgumentException`) |
| `quantity` | `int` | Có | `>= 1` (`> 0`). Phân vùng biên: `[1..4]` (0%), `[5..9]` (5%), `[10..∞)` (10%). | • **Đặc tả:** `[CẦN LÀM RÕ nguyên văn]` (`AMB-03`)<br>• **Mã nguồn:** `"So luong mua phai lon hon 0"` (`IllegalArgumentException`) |
| `couponCode` | `String` | Không | `null` / rỗng / toàn khoảng trắng (không áp mã); `"SALE10"`; `"VIP50K"`. *(Mã nguồn tự `trim().toUpperCase()` — xem `AMB-04`)* | • **Đặc tả & Mã nguồn:** Mã khác → `IllegalArgumentException("Ma giam gia khong hop le: " + couponCode)` |

---

### 4.5. Bản đồ Endpoints & Element IDs thực tế (xác minh từ mã nguồn JSP/Servlet)

| Màn hình / Route | HTTP Method | Servlet | Các Element ID / Selector thực tế trong JSP |
| :--- | :---: | :---: | :--- |
| `/` | `GET` | `index.jsp` | Redirect → `/login` |
| `/login` | `GET`, `POST` | `LoginServlet` | `#login-form`, `#username`, `#password`, `#btn-login`, `#link-register`, `#error-msg`, `#success-msg` |
| `/register` | `GET`, `POST` | `RegisterServlet` | `#register-form`, `#username`, `#email`, `#password`, `#confirmPassword`, `#btn-register`, `#link-login`, `#error-msg` |
| `/logout` | `GET` | `LogoutServlet` | Kích hoạt từ `#btn-logout` trên `/products` → Redirect `/login` |
| `/products` | `GET`, `POST` | `ProductServlet` | `#welcome-user`, `#btn-logout`, `#error-msg`, `#success-msg`, `#product-form`, `#product-id` *(name=`productId` ⚠️)*, `#product-code`, `#product-name`, `#product-price`, `#product-quantity`, `#product-category`, `#btn-save`, `#btn-reset`, `#search-form`, `#search-input`, `#btn-search`, `#product-table`, `tr[data-product-code="..."]`, `#btn-edit-<id>`, `#btn-delete-<id>` |

---

## 5. Ma Trận Chuyển Trạng Thái (State Transitions)

### 5.1. Vòng đời Phiên làm việc (User Session)

| Trạng thái hiện tại | Sự kiện / Hành động | Điều kiện | Trạng thái đích | Hợp lệ / Bị cấm |
| :--- | :--- | :--- | :--- | :---: |
| `Anonymous` (Chưa đăng nhập) | `POST /login` | Đúng tài khoản `active=true` & đúng mật khẩu | `Authenticated` (có `currentUser`, redirect `/products`) | Hợp lệ |
| `Anonymous` | `POST /login` | Sai thông tin hoặc `active=false` | `Anonymous` (ở lại `/login`, hiện `#error-msg`) | Hợp lệ (Từ chối) |
| `Anonymous` | `GET /products` | Chưa có session | `Anonymous` (redirect `/login`) | Hợp lệ (Chặn) |
| `Anonymous` | `POST /products` | Chưa có session | **Theo `BR-PROD-01`: phải redirect `/login`** | **Bị cấm** *(hiện bị lọt trong code — `R-02`)* |
| `Authenticated` | `GET /logout` | Đã có session | `Invalidated` → `Anonymous` (redirect `/login`) | Hợp lệ |
| `Invalidated` | `GET /products` (hoặc Back browser + F5) | Session đã hủy | `Anonymous` (redirect `/login`) | Hợp lệ (Chặn) |

### 5.2. Vòng đời Tài khoản Người dùng (`User`)

| Trạng thái hiện tại | Sự kiện / Hành động | Trạng thái đích | Ghi chú |
| :--- | :--- | :--- | :--- |
| `Chưa tồn tại` | `AuthService.register(...)` hợp lệ | `Active (role=USER, active=true)` | ID tự tăng từ 4 trở đi (`DataStore`). Có thể đăng nhập ngay. |
| `Active (active=true)` | Đăng nhập thành công | `Active` (tạo phiên đăng nhập) | Không có chức năng khóa/xóa tài khoản trong phạm vi ứng dụng. |
| `Locked (active=false)` | Đăng nhập (`lockeduser`) | `Locked` (từ chối đăng nhập) | Không có chức năng mở khóa trong phạm vi ứng dụng. |

### 5.3. Vòng đời Sản phẩm (`Product`)

| Trạng thái hiện tại | Sự kiện / Hành động | Trạng thái đích | Hợp lệ / Bị cấm |
| :--- | :--- | :--- | :---: |
| `Chưa tồn tại` | `create(...)` hợp lệ & không trùng `code` | `Active (In DataStore)` (ID tự tăng từ 5+) | Hợp lệ |
| `Active` | `GET /products?action=edit&id=<id>` | `Editing` (nạp dữ liệu lên form) | Hợp lệ |
| `Editing` | `POST /products` với `id` tồn tại & dữ liệu hợp lệ | `Updated` (cập nhật bản ghi cũ, cho phép giữ `code`) | Hợp lệ *(nhưng trên UI hiện hỏng do `R-03`)* |
| `Active` | `delete(id)` với `id` tồn tại | `Deleted` (trả về `true`, xóa khỏi `DataStore`) | Hợp lệ |
| `Deleted` / `Chưa tồn tại` | `update(id, ...)` | Ném `IllegalArgumentException` | Bị cấm |
| `Deleted` / `Chưa tồn tại` | `delete(id)` | Trả về `false` (UI báo không tìm thấy) | Bị cấm (Idempotent false) |

---

## 6. Yêu Cầu Phi Chức Năng (`NFR`)

| Mã NFR | Nhóm | Mô tả yêu cầu | Nguồn căn cứ |
| :---: | :--- | :--- | :--- |
| **`NFR-01`** | Bảo mật phiên | Mọi yêu cầu `GET` và `POST` tới `/products` phải kiểm tra phiên `currentUser` hợp lệ; người chưa đăng nhập phải bị chuyển hướng về `/login`. | `BUSINESS_RULES.md` (`BR-PROD-01`) |
| **`NFR-02`** | Cô lập dữ liệu kiểm thử | `DataStore` hỗ trợ `reset()` để khôi phục dữ liệu mẫu trước mỗi test Unit/Servlet (`@BeforeEach` / `@BeforeMethod`), đảm bảo các test không phụ thuộc thứ tự chạy. | `README.md`, `DataStore.java` |
| **`NFR-03`** | Mã hóa & Tương thích | Ứng dụng chạy trên Java 17 + Embedded Tomcat 10.1 (cổng `8080`), hỗ trợ bảng mã `UTF-8` cho mã nguồn, CSV và HTTP request/JSP. | `pom.xml`, `AppServer.java`, `ProductServlet.java` |
| **`NFR-04`** | Tách biệt thực thi & Grouping | Hỗ trợ chạy tách biệt 3 bộ test bằng Maven Profiles (`-Pjunit`, `-Ptestng`, `-Pselenium`) và lọc chạy riêng nhóm `smoke` (`mvn test -Ptestng -Dgroups=smoke`, tối thiểu 3 TC). | `README.md`, `pom.xml`, `testng.xml` |
| **`NFR-05`** | Báo cáo & CI/CD | Xuất đầy đủ Surefire Report (JUnit), TestNG HTML Report / Extent Report (TestNG & Selenium) kèm ảnh chụp màn hình (Screenshot); cấu hình GitHub Actions tự chạy khi `push`/`PR`, hỗ trợ `smoke` và upload Artifacts. | `README.md` (Yêu cầu 3), `Assignment.pdf` (Y5) |
| **`NFR-06`** | An toàn ứng dụng (Ghi nhận rủi ro) | Đặc tả chưa đặt yêu cầu băm mật khẩu, chống XSS, CSRF, Rate Limit hay chống User Enumeration; thực tế mã nguồn lưu mật khẩu plaintext, xuất EL chưa escape HTML, xóa bằng `GET` và phân biệt lỗi không tồn tại tài khoản vs sai mật khẩu *(theo dõi tại `R-06`)*. | Đối chiếu `src/main/` |
| **`NFR-07`** | Nguyên tắc học thuật & Minh chứng AI | Không sửa đổi mã nguồn trong `src/main/`; ghi nhận đầy đủ minh chứng sử dụng AI cho 5 giai đoạn theo yêu cầu Y6 (Prompt, bản AI sinh, bản chỉnh sửa/quyết định). | `README.md`, `Assignment.pdf` (Y6) |

---

## 7. Dữ Liệu Nền Mẫu (Baseline Test Data)

Trích xuất chính xác từ `src/main/resources/data/users.csv` và `src/main/resources/data/products.csv` *(dữ liệu mẫu học thuật được công bố công khai trong `README.md` & `AppServer.java`)*.

### 7.1. Tài khoản mẫu (`users.csv`)

| ID | `username` | `password` | `email` | `role` | `active` | Mục đích kiểm thử |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- |
| `1` | `admin` | `Admin@123` | `admin@minishop.vn` | `ADMIN` | `true` | Đăng nhập hợp lệ (vai trò quản trị), thực thi CRUD sản phẩm |
| `2` | `sinhvien` | `Sv@12345` | `sv01@fpt.edu.vn` | `USER` | `true` | Đăng nhập hợp lệ (vai trò người dùng thường), kiểm tra trùng username/email khi đăng ký |
| `3` | `lockeduser` | `Lock@123` | `locked@fpt.edu.vn` | `USER` | `false` | Kiểm thử từ chối đăng nhập tài khoản bị khóa (`BR-AUTH-01`) |

### 7.2. Sản phẩm mẫu (`products.csv`)

| ID | `code` | `name` | `price` (VND) | `quantity` | `category` | Đặc điểm kiểm thử đáng chú ý |
| :---: | :---: | :--- | :---: | :---: | :--- | :--- |
| `1` | `SP001` | `Ban phim co Keychron K2` | `1850000` | `15` | `Phu kien` | Trùng danh mục `Phu kien` với `SP002` (phù hợp test tìm kiếm nhiều kết quả) |
| `2` | `SP002` | `Chuot Logitech MX Master 3S` | `2350000` | `8` | `Phu kien` | Phù hợp test tìm kiếm / cập nhật / trùng mã |
| `3` | `SP003` | `Man hinh Dell UltraSharp 24` | `5200000` | `5` | `Man hinh` | Phù hợp test tìm kiếm duy nhất theo `category` hoặc `name` |
| `4` | `SP004` | `Tai nghe Sony WH-1000XM5` | `6900000` | `0` | `Am thanh` | Có sẵn giá trị biên `quantity = 0` (`BR-PROD-02`) |

---

## 8. Bảng Điểm Mơ Hồ Cần Làm Rõ (`AMB-XX`)

| Mã | Chủ đề / Vị trí | Câu hỏi cần làm rõ với BA/PO/Dev | Tác động nếu chưa chốt | Mức độ |
| :---: | :--- | :--- | :--- | :---: |
| **`AMB-01`** | Phân quyền `ADMIN` vs `USER` (`BR-PROD-01`, `users.csv`) | Tài khoản có 2 vai trò `ADMIN` và `USER`, nhưng `BR-PROD-01` chỉ nêu yêu cầu "đã đăng nhập" để thao tác `/products`. Vai trò `USER` có được phép Thêm/Sửa/Xóa sản phẩm hay chỉ `ADMIN` mới được phép? | Khó xác định việc `USER` sửa/xóa được sản phẩm là đúng đặc tả hay là thiếu kiểm soát RBAC. | 🔴 High |
| **`AMB-02`** | Xử lý các ca **FAIL do lỗi thật trong `src/main/`** trên CI/CD (`README.md`, `Assignment.pdf` Y5) | Đề bài cấm sửa `src/main/`, đồng thời mã nguồn đang có 3 lỗi lệch `BUSINESS_RULES.md` (`R-01`, `R-02`, `R-03`). Khi chạy CI/CD GitHub Actions, các test bám chuẩn `BUSINESS_RULES.md` này sẽ `FAIL` (đúng bản chất phát hiện lỗi). Có giữ nguyên kết quả `FAIL` + log `BUG_*` (kèm `continue-on-error` để vẫn upload Artifact Report) hay tách thành nhóm defect riêng? | Ảnh hưởng trạng thái đỏ/xanh của workflow GitHub Actions và cách trình bày khi bảo vệ. | 🔴 High |
| **`AMB-03`** | Nguyên văn thông báo lỗi (`BUSINESS_RULES.md` mục 1–3) | Ngoài `BR-DISC-03` (`"Ma giam gia khong hop le: ..."`), đặc tả không quy định nguyên văn thông báo lỗi cho các ca validation đăng nhập, đăng ký, sản phẩm và đầu vào giảm giá. Có dùng thông báo hiện có trong mã nguồn (`src/main/`) làm chuẩn kiểm tra chuỗi lỗi hay chỉ kiểm tra loại Exception / có hiển thị `#error-msg`? | Assertion kiểm tra nguyên văn chuỗi lỗi có thể bị xem là phụ thuộc implementation thay vì đặc tả. | 🟡 Medium |
| **`AMB-04`** | Xử lý hoa/thường & khoảng trắng cho `username`, `password`, `couponCode` (`BR-AUTH-01`, `BR-AUTH-02`, `BR-DISC-03`) | (1) Đăng nhập với `username` khác hoa/thường (VD: `ADMIN`) hoặc có khoảng trắng đầu/cuối có được chấp nhận không? (2) `password` khi đăng ký có được chứa khoảng trắng không (VD: `"Ab1   "`)? (3) `couponCode` có không phân biệt hoa/thường (`sale10`) và tự `trim()` không? | Ảnh hưởng trực tiếp đến kết quả mong đợi của các ca biên & negative tương ứng. | 🟡 Medium |
| **`AMB-05`** | Biên trên của `code`, `category` và kiểu giá `price` (`BR-PROD-02`, `products.jsp`) | (1) `code` và `category` có giới hạn độ dài tối đa hoặc tập ký tự cho phép không? (2) `price` có chấp nhận số thực/số lẻ dưới 1.000đ (VD: `0.5`, `1`, `500`) không, hay phải là bội số của `1000` như `step="1000"` trên `products.jsp`? | Xác định rõ giới hạn BVA cho `code`, `category` và xác nhận `step="1000"` có phải lỗi UI hay yêu cầu ngầm. | 🟡 Medium |
| **`AMB-06`** | Luồng `Logout`, truy cập `/login` khi đã đăng nhập & giữ dữ liệu form (`AUTH`, `PROD`) | (1) `BUSINESS_RULES.md` không mô tả chức năng Đăng xuất (`/logout`) dù ứng dụng có `LogoutServlet` và `#btn-logout` — có đưa vào phạm vi kiểm thử chính thức không? (2) Khi người dùng đã đăng nhập mà mở `/login` hoặc `/` thì có cần redirect về `/products` không? (3) Khi submit form sản phẩm bị lỗi validation, dữ liệu đã nhập có cần giữ lại không? | Phạm vi kiểm thử phiên làm việc và hành vi UI khi lỗi form chưa thống nhất. | 🟡 Medium |
| **`AMB-07`** | Độ chính xác số học & biên trên của `DiscountService` (`BR-DISC-01..03`) | Khi `unitPrice` là số thập phân dẫn đến `afterBulk` hoặc `finalPrice` có phần thập phân (VD: `333333.33`), có làm tròn (rounding) không? Có giới hạn trên cho `unitPrice` hay `quantity` để tránh tràn số `double`/`int` không? | Cần xác định sai số cho phép (`delta`) trong assertion JUnit 5 và giới hạn BVA trên. | 🟡 Medium |
| **`AMB-08`** | Đồng bộ định dạng bảng Test Case (`testcase.md` vs `docs/TEST_CASES.md`) | Đề bài cung cấp sẵn khung `testcase.md` (6–7 cột, chia 3 phần JUnit/TestNG/Selenium) trong khi chuẩn nội bộ dự án là `docs/TEST_CASES.md` (10 cột SOF309). Có duy trì cả hai (chuẩn 10 cột trong `docs/TEST_CASES.md` và đồng bộ đầy đủ sang `testcase.md` để nộp bài) không? | Tránh thiếu định dạng yêu cầu của giảng viên khi chấm bài nộp. | 🟢 Low |
| **`AMB-09`** | Phạm vi kiểm thử `DiscountService` (`README.md`) | `DiscountService` hiện không được gọi từ bất kỳ Servlet hay trang JSP nào. Xác nhận `DiscountService` chỉ kiểm thử ở tầng Unit Test (JUnit 5), không có trong TestNG Servlet và Selenium UI? | Tránh lãng phí thời gian tìm màn hình tính giá không tồn tại. | 🟢 Low |

---

## 9. Bảng Rủi Ro Sơ Bộ (`R-xx`)

> Các rủi ro đánh dấu **`[ĐÃ PHÁT HIỆN LỆCH MÃ NGUỒN]`** là những sai lệch thực tế phát hiện qua đối chiếu tĩnh giữa `docs/requirements/BUSINESS_RULES.md` và `src/main/`. Khi thiết kế Test Case ở bước sau, cần gắn ký hiệu **`🔶`** kèm mã `R-xx` tương ứng để kiểm chứng và ghi nhận vào `docs/BUG_REPORTS.md`.

| Mã rủi ro | Mô tả rủi ro | Mức độ | Hướng kiểm thử / Biện pháp giảm thiểu |
| :---: | :--- | :---: | :--- |
| **`R-01`** | **`[ĐÃ PHÁT HIỆN LỆCH MÃ NGUỒN]`** **Sai điều kiện áp mã giảm giá trong `DiscountService.java` (dòng 36, 40):** Mã nguồn kiểm tra `subtotal >= 500_000` (trước giảm số lượng) thay vì `afterBulk >= 500_000` (sau giảm số lượng) như `BR-DISC-03`. Với đơn có `subtotal >= 500.000` nhưng `afterBulk < 500.000` (VD: `unitPrice = 100.000, qty = 5` → `subtotal = 500.000`, `afterBulk = 475.000`), hệ thống vẫn giảm thêm `SALE10`/`VIP50K` sai nghiệp vụ. | **Cao** | Thiết kế ca kiểm thử biên (`BVA`) tại vùng giao `subtotal >= 500.000` & `afterBulk < 500.000` cho cả `SALE10` và `VIP50K` trong JUnit 5 (`🔶 R-01`); xác nhận FAIL và lập Bug Report. |
| **`R-02`** | **`[ĐÃ PHÁT HIỆN LỆCH MÃ NGUỒN]`** **Lỗ hổng bỏ sót xác thực tại `ProductServlet.doPost()` (dòng 49–78):** `doGet()` kiểm tra `isAuthenticated(req)`, nhưng `doPost()` không hề kiểm tra session, vi phạm trực tiếp `BR-PROD-01` (*"Mọi thao tác trên `/products` (`GET`, `POST`) yêu cầu người dùng đã đăng nhập"*). Người chưa đăng nhập có thể gửi `POST /products` để thêm/sửa dữ liệu. | **Cao** | Viết test TestNG `ProductServlet.doPost()` với `session == null` và `session` không có `currentUser`, khẳng định phải gọi `sendRedirect("/login")` và không gọi `productService.create/update` (`🔶 R-02`); xác nhận FAIL và lập Bug Report bảo mật. |
| **`R-03`** | **`[ĐÃ PHÁT HIỆN LỆCH MÃ NGUỒN]`** **Lỗi lệch tên tham số `productId` vs `id` làm hỏng chức năng Cập nhật sản phẩm trên UI:** `products.jsp` (dòng 40) gửi `<input type="hidden" name="productId">`, trong khi `ProductServlet.doPost()` (dòng 51) đọc `req.getParameter("id")`. Khi người dùng bấm Sửa và Lưu trên giao diện, `idParam` luôn là `null` → bị chạy vào `create()` → báo `"Ma san pham da ton tai"` (nếu giữ nguyên mã, vi phạm `BR-PROD-02`) hoặc tạo thêm bản ghi trùng (nếu đổi mã). | **Cao** | Viết Selenium E2E Test cho luồng Sửa sản phẩm (giữ nguyên mã & đổi tên/giá) (`🔶 R-03`) và TestNG cho `ProductServlet.doPost` với tham số `id` vs `productId`; ghi nhận kết quả thực tế kèm screenshot lỗi và lập Bug Report. |
| **`R-04`** | **Xung đột ràng buộc HTML5 `step="1000"` trên `products.jsp` (dòng 54) với `BR-PROD-02`:** Ô nhập giá có `step="1000"` khiến trình duyệt chặn submit các giá trị hợp lệ theo đặc tả (`price > 0`, VD: `1`, `500`, `1500`). | **Trung bình** | Bổ sung ca kiểm thử biên giá (`1`, `500`, `1000`, `1000000000`) ở cả JUnit (Service) và Selenium (UI) để phân tách rõ hành vi tầng Service vs HTML5 validation. |
| **`R-05`** | **Thiếu xử lý `NullPointerException` và giá trị đặc biệt `NaN`/`Infinity`:** `ProductServlet.doPost()` gọi `Double.parseDouble(priceParam)` sẽ ném `NullPointerException` (không bị catch bởi `NumberFormatException`) nếu request thiếu tham số `price`; đồng thời `Double.NaN` lọt qua phép so sánh `<= 0` và `> 1_000_000_000` ở `ProductService` và `DiscountService`. | **Trung bình** | Thiết kế ca Negative/Edge trong TestNG (`priceParam == null`) và JUnit (`Double.NaN`, `Double.POSITIVE_INFINITY`) để đánh giá độ bền vững của hệ thống. |
| **`R-06`** | **Rủi ro bảo mật ứng dụng (XSS, CSRF, xóa qua `GET`, Plaintext Password, User Enumeration):** JSP xuất dữ liệu trực tiếp qua `${...}` không dùng `<c:out>`, nút Xóa dùng `GET /products?action=delete&id=...` không xác nhận, không có CSRF token, mật khẩu lưu dạng văn bản thuần, thông báo lỗi đăng nhập tiết lộ tài khoản có tồn tại hay không. | **Trung bình** | Bổ sung ca kiểm thử bảo mật cơ bản (`SEC`) kiểm tra đầu vào chứa thẻ HTML/script trên `name`/`keyword`, kiểm tra trạng thái session sau `logout`, ghi nhận rủi ro vào báo cáo đánh giá chất lượng. |
| **`R-07`** | **Rủi ro ô nhiễm dữ liệu (Data Pollution) giữa các ca Selenium E2E:** `AppServer` giữ `DataStore` trong RAM (Singleton); Selenium chạy từ tiến trình JVM khác nên không gọi trực tiếp `DataStore.getInstance().reset()` được. Dữ liệu đăng ký/tạo sản phẩm từ ca trước tồn tại xuyên suốt phiên chạy server. | **Trung bình** | Sử dụng dữ liệu động duy nhất có tiền tố/timestamp (`auto_<case>_<ts>`) cho mọi ca Đăng ký và Thêm sản phẩm trên Selenium; thực hiện xóa dữ liệu tạm (cleanup) qua UI sau khi test xong hoặc tách biệt mã sản phẩm không đụng `SP001`–`SP004`. |
| **`R-08`** | **Rủi ro Flaky Test trên Selenium & GitHub Actions CI/CD:** `AppServer` cần thời gian khởi động cổng `8080` trước khi chạy `mvn test -Pselenium`; giao diện tải Bootstrap từ CDN ngoài; chạy Chrome trên Linux runner cần chế độ `--headless=new` và Explicit Wait (`WebDriverWait`). | **Thấp** | Cấu hình healthcheck chờ `http://localhost:8080/login` phản hồi HTTP 200 trong workflow CI; dùng Chrome headless + viewport cố định (`1920x1080`) + Explicit Wait (cấm `Thread.sleep`). |

---

## 10. Checklist Tự Kiểm Tra Đặc Tả (Requirement Analysis Gate)

- [x] Mọi con số, giới hạn biên, tên vai trò, quy tắc nghiệp vụ đều có căn cứ trực tiếp từ `docs/requirements/` (Zero Hallucination).
- [x] Phân tách minh bạch giữa **quy định trong đặc tả (`BUSINESS_RULES.md`)** và **quan sát thực tế từ mã nguồn (`src/main/`)**.
- [x] Mọi điểm thiếu/chưa rõ trong tài liệu đều được mã hóa thành **`AMB-01`..`AMB-09`** kèm mức độ `🔴/🟡/🟢`.
- [x] Đủ mã truy vết **`BR-AUTH-01..02`**, **`BR-PROD-01..03`**, **`BR-DISC-01..03`**, **`NFR-01..07`**, **`R-01..08`** để `/create-test-plan` và `/generate-test-cases` liên kết trực tiếp.
- [x] Không sinh Test Cases trong bước phân tích đặc tả này và không chỉnh sửa bất kỳ tệp nào trong `src/main/`.
