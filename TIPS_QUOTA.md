# Cẩm Nang Tối Ưu Quota & Token Trên Google Antigravity

> Tham khảo từ **Anh Tester — Antigravity Testing Kit (`TIPS_QUOTA.md`)**, áp dụng chiến thuật **"Chia Để Trị"** theo từng giai đoạn kiểm thử.

## 1. Chọn đúng Mode & Độ sâu tác vụ
- **Planning / Deep Mode (tốn nhiều token — dùng cho việc nền tảng):**
  - Phân tích đặc tả tổng thể (`/analyze-docs`), lập Test Plan (`/create-test-plan`), chạy quy trình 6 bước `/generate-test-cases-rbt`, hoặc dựng khung Automation Framework mới (`/bootstrap-automation`).
- **Fast Mode (tiết kiệm — dùng cho việc lặp lại hàng ngày):**
  - Bổ sung Test Case theo 1 module nhỏ (`/generate-test-cases <MODULE>`), sinh test data, sửa locator bị đổi, ghi Bug Report (`/log-bug`), đọc log lỗi ngắn.

## 2. Nguyên tắc gửi ngữ cảnh gọn — đúng trọng tâm
1. **Chia nhỏ theo Module:** Không yêu cầu sinh 100+ Test Case trong 1 lượt chat duy nhất; hãy chạy từng module (`AUTH`, `REG`, `ACC`, `BOOK`, `CRUD`...).
2. **Dùng `@mention` đúng file:** Khi làm việc với 1 module hay sửa 1 test script, chỉ tag đúng file liên quan (`@docs/SPECIFICATIONS.md`, `@LoginPage.java`, `@LoginTest.java`) thay vì để AI quét toàn bộ dự án.
3. **Ưu tiên Text/Log/HTML cục bộ thay vì Screenshot lớn:** Khi debug UI, copy đúng khối HTML form/table hoặc stacktrace ngắn ở terminal để tiết kiệm token hơn việc dán ảnh lớn liên tục.
4. **Giới hạn vòng lặp Self-Fix tối đa 3 lần:** Nếu AI tự sửa và chạy lại 3 lần mà test vẫn FAIL, hãy dừng lại kiểm tra log thủ công rồi chỉ rõ nguyên nhân cho AI.
5. **Mở hội thoại mới cho từng tác vụ độc lập:** Tránh kéo dài 1 conversation qua nhiều module khác nhau vì lịch sử chat dài làm tăng token theo cấp số nhân.
6. **Ưu tiên gọi Slash Commands có sẵn:** Dùng `/analyze-docs`, `/generate-test-cases`, `/bootstrap-automation` thay vì gõ lại prompt dài dòng mỗi lần.
