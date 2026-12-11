---
description: Sinh bộ Manual Test Cases bài bản theo quy trình AI-RBT 6 bước có checkpoint Q&A và Traceability Matrix (Mode FULL RBT) dành cho dự án lớn hoặc yêu cầu phức tạp.
skills:
  - rbt-test-case-design
  - requirement-analysis
  - test-data-generator
---

> **BẮT BUỘC (MANDATORY SKILL):** Bạn PHẢI nạp và đọc kỹ `.agent/skills/rbt-test-case-design/SKILL.md` (chạy đúng **Mode FULL RBT — 6 bước**) và `.agent/skills/rbt-test-case-design/references/field-validation-checklist.md`.

# Quy Trình Sinh Test Case Theo AI-RBT 6 Bước (`/generate-test-cases-rbt`)

## Nguyên tắc thực thi
- **BẮT BUỘC đi tuần tự từng bước**, KHÔNG nhảy cóc hay gộp bước.
- **PHẢI dừng lại chờ người dùng phản hồi** tại **Bước 2 (Q&A làm rõ điểm mơ hồ)** và **Bước 4 (Duyệt Traceability & High-Level Scenarios)**.
- Toàn bộ kết quả bằng **Tiếng Việt**, định dạng bảng đầu ra đồng bộ chuẩn 10 cột SOF309.

## 6 bước thực hiện

### Bước 1: Khởi tạo ngữ cảnh (Context)
- Đọc `docs/SPECIFICATIONS.md` và/hoặc `docs/requirements/`.
- Tóm tắt lại: Tên dự án, vai trò hệ thống, phạm vi MVP, dữ liệu nền và xác nhận đã nắm đúng bối cảnh.

### Bước 2: Phân tích sâu & Q&A (`⏸️ DỪNG CHECKPOINT 1`)
- Liệt kê Happy Path, Alternate Paths, Exception Paths.
- Liệt kê toàn bộ điểm mơ hồ (`AMB-01..AMB-XX` kèm mức độ `🔴/🟡/🟢`), câu hỏi cụ thể và giả định đề xuất nếu chưa có câu trả lời.
- **DỪNG LẠI** chờ người dùng trả lời/xác nhận giả định trước khi sang Bước 3.

### Bước 3: Phân rã hệ thống (Decomposition)
- Chia hệ thống thành Modules / Sub-modules kèm mã `<MODULE>` chuẩn, mô tả trách nhiệm và quan hệ phụ thuộc (Dependencies).

### Bước 4: Ma trận truy vết & High-Level Scenarios (`⏸️ DỪNG CHECKPOINT 2`)
- Lập Ma trận truy vết `Module ↔ BR / NFR / R-xx`, chỉ rõ Gap (nếu có).
- Đánh giá Risk Level (`🔴 High` / `🟡 Medium` / `🟢 Low`) cho từng Module và liệt kê danh sách High-Level Test Scenarios.
- **DỪNG LẠI** để người dùng duyệt danh sách Scenarios và ưu tiên module trước khi sang Bước 5.

### Bước 5: Sinh Test Case chi tiết theo RBT
- Sinh chi tiết từ các module `🔴 High Risk` trước (nếu nhiều module → sinh từng module và hỏi người dùng để tiếp tục, tối ưu quota).
- Phủ đủ 6 kỹ thuật (`EP`, `BVA`, `DT`, `ST`, `EG`, `SEC`), 15 loại Field-Level Validation và Advanced Non-Functional Scenarios; dữ liệu kiểm thử phải cụ thể 100%.

### Bước 6: Chuẩn hóa `docs/TEST_CASES.md` & Self-Quality Gate
- Đóng gói vào `docs/TEST_CASES.md` đúng bảng 10 cột chuẩn SOF309 (kèm tùy chọn tóm tắt Automation Metadata `Automatable · Auto Type · Tags`).
- Chạy **Self-Quality Gate 5 tiêu chí** và báo cáo tổng kết độ phủ.
