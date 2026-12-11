# NHẬT KÝ BÁO CÁO LỖI (`BUG_REPORTS.md`)

> **Dự án:** Mini Shop (Servlet – JSP) — Môn **SOF309 (Kiểm thử nâng cao cùng AI — Java)**  
> **Nguyên tắc ghi nhận:** Không chỉnh sửa mã nguồn DEV trong `src/main/` theo quy định đề bài; toàn bộ 3 lỗi dưới đây đã được tái hiện bằng bộ test tự động (JUnit 5, TestNG, Selenium 4) và đối chiếu trực tiếp với `BUSINESS_RULES.md`.

---

### BUG_DISC_01: [Discount] Áp mã giảm giá `SALE10` / `VIP50K` xét sai ngưỡng trên `subtotal` thay vì `afterBulk`

| Thuộc tính | Giá trị |
| :--- | :--- |
| **ID Lỗi** | `BUG_DISC_01` |
| **Severity** | `High` (Sai lệch tiền thanh toán trực tiếp) |
| **Priority** | `P1` |
| **Trạng thái** | `Open` |
| **Truy vết** | `TC_JU_29 🔶`, `TC_JU_30 🔶` (`TC_DISC_11`, `TC_DISC_12`) · `BR-DISC-03` · `R-01` |
| **Môi trường** | Windows 11 · JDK 21 / Maven · JUnit 5 (`mvn test -Pjunit`) |

- **Điều kiện tiên quyết:** Gọi trực tiếp `DiscountService.calculateFinalPrice(unitPrice, quantity, couponCode)`.
- **Các bước tái hiện:**
  1. Gọi `calculateFinalPrice(100_000, 5, "SALE10")` (`subtotal = 500.000`, giảm 5% số lượng còn `afterBulk = 475.000`).
  2. Gọi `calculateFinalPrice(55_000, 10, "VIP50K")` (`subtotal = 550.000`, giảm 10% số lượng còn `afterBulk = 495.000`).
- **Dữ liệu kiểm thử:** `(100000, 5, "SALE10")` và `(55000, 10, "VIP50K")`.
- **Kết quả thực tế:** Hệ thống vẫn áp dụng mã giảm giá dù `afterBulk < 500.000`, trả về **`427.500`** (với `SALE10`) và **`445.000`** (với `VIP50K`).
- **Kết quả mong đợi:** Theo `BR-DISC-03`, điều kiện `>= 500.000` phải xét trên số tiền **sau khi đã giảm theo số lượng (`afterBulk`)**. Do `475.000 < 500.000` và `495.000 < 500.000`, không được giảm thêm — phải trả về **`475.000`** và **`495.000`**.
- **Bằng chứng:** Báo cáo Maven Surefire `target/surefire-reports/com.demo.junit.DiscountServiceTest.txt` (2 Failures).
- **Ghi chú kỹ thuật:** Tại `src/main/java/com/demo/service/DiscountService.java` **dòng 36 và dòng 40**, điều kiện đang viết `if (subtotal >= MIN_ORDER_FOR_COUPON)` thay vì `if (afterBulk >= MIN_ORDER_FOR_COUPON)`.

---

### BUG_PROD_01: [Product / Security] `POST /products` không kiểm tra phiên đăng nhập, cho phép thêm/sửa sản phẩm trái phép

| Thuộc tính | Giá trị |
| :--- | :--- |
| **ID Lỗi** | `BUG_PROD_01` |
| **Severity** | `Critical` (Lỗ hổng bảo mật phân quyền RBAC) |
| **Priority** | `P1` |
| **Trạng thái** | `Open` |
| **Truy vết** | `TC_TN_11 🔶` (`TC_PROD_03`) · `BR-PROD-01` · `R-02` |
| **Môi trường** | Windows 11 · JDK 21 / Maven · TestNG + Mockito (`mvn test -Ptestng`) |

- **Điều kiện tiên quyết:** Người dùng chưa đăng nhập (`request.getSession(false) == null`).
- **Các bước tái hiện:**
  1. Tạo request `POST /products` không có session (`session == null`).
  2. Truyền bộ tham số tạo sản phẩm hợp lệ (`code="SP999"`, `name="Trai phep"`, `price="100000"`, `quantity="5"`, `category="Phu kien"`).
  3. Gọi `ProductServlet.doPost(req, resp)`.
- **Dữ liệu kiểm thử:** `session = null`, `code="SP999"`, `name="Trai phep"`, `price="100000"`, `quantity="5"`, `category="Phu kien"`.
- **Kết quả thực tế:** `doPost()` không gọi `resp.sendRedirect("/login")`, thực thi thẳng `productService.create(...)` và tạo thành công sản phẩm `SP999` vào `DataStore`.
- **Kết quả mong đợi:** Theo `BR-PROD-01`, mọi thao tác trên `/products` (`GET`, `POST`) bắt buộc đã đăng nhập; nếu chưa đăng nhập phải chuyển hướng về `/login` và không cho thay đổi dữ liệu.
- **Bằng chứng:** `reports/extent-testng-report.html`, `reports/TestNG_Results.xlsx`, `target/surefire-reports/com.demo.testng.ProductServletTestNG.txt`.
- **Ghi chú kỹ thuật:** `ProductServlet.doGet()` (dòng 29) có gọi `if (!isAuthenticated(req))`, nhưng `ProductServlet.doPost()` (`src/main/java/com/demo/servlet/ProductServlet.java` **dòng 49–50**) thiếu hoàn toàn đoạn kiểm tra xác thực này.

---

### BUG_PROD_02: [Product / UI] Cập nhật sản phẩm trên giao diện (giữ nguyên mã) báo lỗi trùng mã do lệch tên tham số `productId` vs `id`

| Thuộc tính | Giá trị |
| :--- | :--- |
| **ID Lỗi** | `BUG_PROD_02` |
| **Severity** | `High` (Chức năng Sửa sản phẩm trên UI bị hỏng hoàn toàn) |
| **Priority** | `P1` |
| **Trạng thái** | `Open` |
| **Truy vết** | `TC_SE_13 🔶` (`TC_PROD_15`) · `BR-PROD-02` · `R-03` |
| **Môi trường** | Windows 11 · Embedded Tomcat 10.1 (`localhost:8080`) · Microsoft Edge 158 · Selenium 4 (`mvn test -Pselenium`) |

- **Điều kiện tiên quyết:** Đã đăng nhập bằng `admin` / `Admin@123`, đang ở trang `/products` và có sản phẩm `EDT...`.
- **Các bước tái hiện:**
  1. Bấm nút **Sua** (`a.btn-edit`) trên dòng sản phẩm vừa tạo (`EDT...`) để nạp dữ liệu vào form "Cap nhat san pham".
  2. Giữ nguyên mã sản phẩm `EDT...`, đổi tên thành `"SP Da Sua"`, đổi giá thành `"250000"`.
  3. Bấm nút **Luu san pham** (`#btn-save`).
- **Dữ liệu kiểm thử:** Mã giữ nguyên `EDT<timestamp>`, tên `"SP Da Sua"`, giá `250000`, số lượng `10`, danh mục `"Phu kien"`.
- **Kết quả thực tế:** Trang tải lại và hiển thị thông báo lỗi đỏ `#error-msg`: **`"Ma san pham da ton tai: EDT..."`**, không cập nhật được sản phẩm.
- **Kết quả mong đợi:** Theo `BR-PROD-02`, khi cập nhật sản phẩm phải cho phép giữ nguyên mã của chính mình và hiển thị `#success-msg` = **`"Cap nhat san pham thanh cong!"`**.
- **Bằng chứng:**
  - Ảnh chụp màn hình lỗi: `screenshots/FAILED_ProductSeleniumTest_testUpdateProductKeepOwnCodeOnUi_20261211_200255.png`
  - Báo cáo HTML & Excel: `reports/extent-selenium-report.html`, `reports/Selenium_Results.xlsx`
- **Ghi chú kỹ thuật:** Lệch tên input giữa View và Servlet:
  - `src/main/webapp/WEB-INF/views/products.jsp` **dòng 40**: `<input type="hidden" id="product-id" name="productId" value="${editingProduct.id}">`
  - `src/main/java/com/demo/servlet/ProductServlet.java` **dòng 51**: `String idParam = req.getParameter("id");`
  - Do `idParam` luôn `null`, `doPost()` luôn rơi vào nhánh `productService.create(...)` thay vì `productService.update(...)`.
