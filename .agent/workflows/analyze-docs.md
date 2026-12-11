---
description: Quét và phân tích toàn bộ tài liệu đặc tả (SRS/BRD/User Story/Jira/Mockup) trong workspace để xuất docs/SPECIFICATIONS.md kèm bảng điểm mơ hồ (AMB-XX) và rủi ro sơ bộ (R-xx) — KHÔNG sinh test cases.
skills:
  - requirement-analysis
---

> **BẮT BUỘC (MANDATORY SKILL):** Bạn PHẢI nạp và đọc kỹ `.agent/skills/requirement-analysis/SKILL.md` cùng `.agent/rules/qa_core_standards.md` trước khi thực hiện.

# Quy Trình Quét & Phân Tích Tài Liệu Đặc Tả (`/analyze-docs`)

## Nguyên tắc thực thi
- Toàn bộ kết quả viết bằng **Tiếng Việt**.
- **KHÔNG sinh Test Cases** ở bước này — tập trung 100% vào hiểu sâu yêu cầu, chuẩn hóa đặc tả và phát hiện điểm mơ hồ (`AMB-XX`) / rủi ro (`R-xx`).
- **Tuyệt đối không tự bịa nghiệp vụ** cho các chi tiết tài liệu chưa quy định.

## Các bước thực hiện

### Bước 1: Quét & Kiểm kê tài liệu đầu vào
- Quét toàn bộ file trong `docs/requirements/` (và thư mục gốc dự án, trừ `.agent/`, `.git/`, `GEMINI.md`, `README.md`, `TIPS_QUOTA.md`).
- Liệt kê rõ danh sách file, định dạng và hình ảnh mockup/wireframe (nếu có).
- Nếu chưa tìm thấy file tài liệu nào, dừng lại và hướng dẫn người dùng thả file đặc tả vào `docs/requirements/` rồi gọi lại `/analyze-docs`.

### Bước 2: Đọc hiểu & Trích xuất cấu trúc nghiệp vụ
- Trích xuất đầy đủ từ các tài liệu đã đọc:
  1. **Tổng quan dự án & Ma trận vai trò (Roles / RBAC)**
  2. **Danh sách Phân hệ / Module** kèm mã viết tắt `<MODULE>` (`AUTH`, `REG`, `ACC`, `BOOK`, `CRUD`...) và Dependencies
  3. **Quy tắc nghiệp vụ (`BR-x.y`)** kèm **Bảng đặc tả trường dữ liệu & Validation** (Kiểu UI, Bắt buộc, Biên min/max/regex, Thông báo lỗi đúng theo tài liệu)
  4. **Ma trận chuyển trạng thái (State Transitions)** của các thực thể chính
  5. **Yêu cầu phi chức năng (`NFR-xx`)** (bảo mật, rate limit, session, hiệu năng, tích hợp ngoài)
  6. **Dữ liệu nền mẫu** (nếu tài liệu có cung cấp)

### Bước 3: Phát hiện Điểm mơ hồ (`AMB-XX`) & Rủi ro sơ bộ (`R-xx`)
- Đối chiếu chéo giữa văn bản và mockup (nếu có), tìm từ khóa mơ hồ, thiếu biên, thiếu thông báo lỗi, thiếu quy tắc phân quyền.
- Lập **Bảng `AMB-XX`** (`Mã | Chủ đề | Câu hỏi làm rõ cho BA/PO/Dev | Tác động | Mức độ 🔴/🟡/🟢`).
- Lập **Bảng `R-xx`** (`Mã rủi ro | Mô tả rủi ro | Mức độ | Biện pháp giảm thiểu`).

### Bước 4: Xuất `docs/SPECIFICATIONS.md` & Báo cáo tóm tắt
- Ghi kết quả hoàn chỉnh vào `docs/SPECIFICATIONS.md`.
- Tóm tắt nhanh: số tài liệu đã đọc, danh sách Module & mã `<MODULE>`, số `BR/NFR`, số `AMB-XX` (ưu tiên `🔴 High`), số `R-xx`, và gợi ý bước kế tiếp (`/create-test-plan`, `/generate-test-cases <MODULE>` hoặc `/generate-test-cases-rbt`).
