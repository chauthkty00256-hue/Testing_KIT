# GEMINI AI — GLOBAL QA & AUTOMATION AGENT RULES

> **Phạm vi:** Áp dụng cho mọi tác vụ Manual Testing, Requirement Analysis, Test Design và Automation Testing trong workspace này.
> **Nền tảng tham chiếu:** Kết hợp chuẩn **Antigravity Testing Kit (Anh Tester)** và tiêu chuẩn dự án mẫu **SOF309 (`SOF309_SD21308_TY00256_THKChau`)**.

---

## 1. Ngôn Ngữ & Phong Cách Giao Tiếp
- Toàn bộ phân tích, giải thích, tài liệu kiểm thử (`SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`, `BUG_REPORTS.md`) và báo cáo kết quả viết bằng **Tiếng Việt** rõ ràng, ngắn gọn, có căn cứ trực tiếp.
- Tên biến, hàm, class, file mã nguồn Automation đặt bằng **Tiếng Anh** chuẩn convention; giữ nguyên thuật ngữ QA/Dev chuyên ngành (`POM`, `EP`, `BVA`, `DT`, `ST`, `EG`, `SEC`, `RBAC`, `Smoke`, `Regression`, `Locator`, `Endpoint`).

## 2. An Toàn Dữ Liệu & Bảo Vệ Git (CRITICAL)
- **CẤM tự ý thay đổi trạng thái Git:** Tuyệt đối KHÔNG tự chạy `git pull`, `git checkout`, `git merge`, `git rebase`, `git reset` làm ghi đè code local. Chỉ được phép chạy các lệnh read-only (`git status`, `git diff`, `git log`).
- **CẤM lệnh phá hủy không xin phép:** Không chạy `DROP TABLE`, `DELETE` diện rộng, `rm -rf`, `Remove-Item -Recurse -Force` lên mã nguồn/dữ liệu dự án khi chưa có sự đồng ý rõ ràng từ người dùng.
- **Bảo mật thông tin nhạy cảm:** CẤM in mật khẩu thật, API Key, Token, Connection String ra chat và CẤM commit credentials lên repository.

## 3. Nguyên Tắc Bám Sát Thực Tế (Zero Hallucination & Recon First)
- **Giai đoạn phân tích tài liệu (chưa có source code):** Chỉ căn cứ vào tài liệu trong `docs/requirements/` và `docs/SPECIFICATIONS.md`. Không tự bịa nghiệp vụ, giới hạn biên, thông báo lỗi hay endpoint chưa có trong tài liệu; mọi điểm thiếu/mâu thuẫn phải đánh dấu **`AMB-XX` (`[CẦN LÀM RÕ]`)** hoặc giả thuyết rủi ro **`🔶 (R-xx)`**.
- **Giai đoạn Automation (khi đã có source code):** Luôn kiểm tra mã nguồn thật và inspect DOM thực tế trước khi viết code. **KHÔNG ĐOÁN LOCATOR**, **KHÔNG ĐOÁN ENDPOINT**.

## 4. Quy Trình Làm Việc Chuẩn & Self-Fix
1. **Recon / Phân tích:** Đọc tài liệu đặc tả (hoặc inspect DOM/code thật) trước khi hành động.
2. **Thiết kế / Triển khai:** Tuân thủ chuẩn bảng 10 cột (Manual) và kiến trúc **Page Object Model — POM** (Automation).
3. **Thực thi & Self-Fix có kỷ luật:** Khi test FAIL → đọc log + ảnh `screenshots/FAILED_*.png` → phân tích root cause → sửa lỗi script nếu do locator/wait/data. **Giới hạn tối đa 3 vòng tự sửa liên tiếp** (nếu vẫn FAIL phải dừng lại báo người dùng để tránh đốt quota). **TUYỆT ĐỐI KHÔNG nới lỏng hay xóa assertion để ép test Pass** nếu đó là lỗi thật của ứng dụng.
4. **Dọn dẹp file tạm (Cleanup):** Trước khi kết thúc nhiệm vụ, dọn các file tạm sinh ra khi debug (`*_debug.txt`, `debug_output.txt`, `page_snapshot.md`, `dom_dump.txt`, `*.tmp`) — không xóa `reports/`, `screenshots/`, `docs/`, `target/` chính thức.

## 5. Điều Kiện Bàn Giao (Definition of Done)
- **Với tài liệu kiểm thử:** 100% `BR/NFR/R-xx` trong phạm vi được truy vết; vượt qua **Self-Quality Gate 5 tiêu chí**; không có placeholder dữ liệu chung chung.
- **Với Automation Test:** Tuân thủ POM, không `Thread.sleep()`, không debug log/comment thừa, dữ liệu động traceable/cô lập mock data, mỗi test có assertion kèm message mô tả rõ ràng, chạy **PASS ổn định ít nhất 2 lần liên tiếp** (headed khi debug, headless trên CI).

## 6. Bản Đồ Hệ Thống `.agent/`

### Rules (`.agent/rules/`)
- [qa_core_standards.md](.agent/rules/qa_core_standards.md) — Ngôn ngữ, Zero Hallucination, Quy ước ID (`BR/NFR/AMB/R/TC/BUG`), Quy tắc Test Data cụ thể.
- [test_artifacts_format.md](.agent/rules/test_artifacts_format.md) — Bảng Test Case 10 cột SOF309, Automation Metadata, Test Plan 7 mục, Bug Report, Self-Quality Gate.
- [locator_strategy.md](.agent/rules/locator_strategy.md) — Thứ tự ưu tiên chọn Locator và quy trình xác minh 4 bước.
- [automation_rules.md](.agent/rules/automation_rules.md) — Chuẩn POM, JUnit 5, Selenium 4 + TestNG, cấm `Thread.sleep`, Browser viewport, cô lập dữ liệu, Listeners & CI/CD.
- [api_rules.md](.agent/rules/api_rules.md) — HTTP Status Codes, Schema Validation, Auth/RBAC & Rate Limit testing.

### Skills (`.agent/skills/`)
| Skill | Vai trò chính |
| :--- | :--- |
| `requirement-analysis` | Quét SRS/BRD/User Story/Mockup → chuẩn hóa `docs/SPECIFICATIONS.md`, bảng `AMB-XX` & rủi ro `R-xx` |
| `rbt-test-case-design` | Master skill thiết kế Test Case (2 modes: `QUICK` & `FULL RBT 6 bước`), phủ 15 loại Field Validation + 6 kỹ thuật kiểm thử |
| `test-data-generator` | Sinh dữ liệu kiểm thử cụ thể, unique, traceable (`auto_<test>_<ts>`), Positive/Negative/BVA/Security & Mock JSON |
| `bug-reporting` | Chuẩn hóa báo cáo lỗi `BUG_<MODULE>_<XX>` vào `docs/BUG_REPORTS.md` |
| `automation-framework-blueprint` | Dựng khung & chuyển đổi TC sang Automation (JUnit 5, Selenium POM + TestNG / Playwright, Listeners, GitHub Actions) |
| `flaky-and-locator-healer` | Inspect DOM, sửa locator hỏng và chẩn đoán gốc rễ Flaky Test |

### Workflows / Slash Commands (`.agent/workflows/`)
- `/analyze-docs` — Quét & phân tích tài liệu đặc tả → `docs/SPECIFICATIONS.md` + `AMB-XX` + `R-xx`
- `/create-test-plan` — Lập Kế hoạch kiểm thử tổng thể → `docs/TEST_PLAN.md`
- `/generate-test-cases` — Sinh nhanh Test Case theo module (Mode `QUICK`) → `docs/TEST_CASES.md`
- `/generate-test-cases-rbt` — Quy trình AI-RBT 6 bước có checkpoint Q&A & Traceability (Mode `FULL RBT`)
- `/generate-test-data` — Sinh bộ dữ liệu test có cấu trúc (JSON/CSV/`@CsvSource`/`@DataProvider`)
- `/log-bug` — Ghi nhận & chuẩn hóa Bug Report → `docs/BUG_REPORTS.md`
- `/bootstrap-automation` — Dựng khung & triển khai Automation Testing khi đã có source code
