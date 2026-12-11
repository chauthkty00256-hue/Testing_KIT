---
name: test-data-generator
description: >-
  Sinh dữ liệu kiểm thử có cấu trúc, cụ thể, unique và traceable (Positive, Negative, Boundary, Edge/Security)
  cho cả Manual Test Cases (bảng dữ liệu nền) lẫn Automation Data-Driven Testing (JSON mock-data, CSV,
  JUnit 5 @CsvSource, TestNG @DataProvider). Sử dụng khi cần tạo bộ dữ liệu test hoặc cô lập dữ liệu kiểm thử.
---

# Kỹ Năng Sinh Dữ Liệu Kiểm Thử (Test Data Generator)

## Mục tiêu
Tạo bộ dữ liệu kiểm thử **cụ thể, duy nhất (unique), dễ truy vết (traceable) và cô lập an toàn** — loại bỏ hoàn toàn các placeholder chung chung và tránh làm bẩn/khóa tài khoản mẫu khi chạy test song song hoặc CI/CD.

## Quy chuẩn định dạng dữ liệu động (Traceable Pattern)
```text
Format: <prefix>_<testName>_<yyyyMMddHHmmss>_<rand>
```
- **Email:** `auto_<testName>_<timestamp>@test.com` (VD: `auto_register_20261211183000@test.com`)
- **Username:** `user_<testName>_<timestamp>` (đảm bảo khớp regex độ dài trong `docs/SPECIFICATIONS.md`)
- **SĐT VN hợp lệ:** Đầu số `03/05/07/08/09` đủ 10 số + biến thể `+84...` / `84...` để kiểm tra chuẩn hóa
- **Mật khẩu mạnh mẫu:** `Test@1234` (đủ chữ hoa, chữ thường, số, ký tự đặc biệt, ≥ 8 ký tự)
- **Tài khoản Rate Limit tách riêng:** `ratelimit_<case>_<timestamp>@test.com` (tuyệt đối không dùng tài khoản mẫu chính `admin`, `khach1`...)

## 4 nhóm dữ liệu bắt buộc phủ
1. **Positive (Happy Path):** Hợp lệ theo từng vai trò (Admin, Manager, Staff, Customer...) và từng phương thức nhập.
2. **Negative:** Rỗng (`""`), `null`, chỉ khoảng trắng (`"   "`), sai định dạng email/SĐT/ngày, sai loại tệp MIME, trùng bản ghi đang tồn tại.
3. **Boundary (`BVA`):** Đúng cặp `min - 1`, `min`, `max`, `max + 1` dựa trên đúng số liệu trong `docs/SPECIFICATIONS.md`.
4. **Edge & Security:** Tiếng Việt có dấu, khoảng trắng đầu/cuối, XSS (`<script>alert(1)</script>`), SQLi (`' OR 1=1--`), Open Redirect (`//evil.com/phishing`), file giả magic bytes.

## Định dạng đầu ra linh hoạt
Tùy giai đoạn và yêu cầu người dùng, xuất đúng định dạng tương ứng:
- **Giai đoạn Manual / Đặc tả:** Bảng Markdown "Dữ liệu nền" (đặt ở đầu `docs/TEST_CASES.md`) + giá trị cụ thể trong từng dòng test case.
- **Giai đoạn Unit Test (JUnit 5):** Khối `@CsvSource({ ... })` hoặc `Stream<Arguments>`.
- **Giai đoạn UI / E2E (TestNG / Playwright):** Hàm `@DataProvider`, file JSON `mock-data/*.json` (kèm hướng dẫn cô lập sang `target/test-mock-data/` khi chạy test), hoặc `DataGenerator.java` / `dataGenerator.ts`.
