---
name: lam-slide-thuyet-trinh
description: >-
  Use this skill when the user wants to plan, outline, structure, or write slide deck content
  for an academic or professional presentation (làm slide thuyết trình, soạn bài báo cáo nhóm,
  chuẩn bị deck PowerPoint/Canva/Google Slides cho môn học, đồ án, seminar). Trigger on requests
  like "làm slide thuyết trình môn...", "soạn bộ slide 10 phút về...", "chuẩn bị bài trình bày
  nhóm". Do NOT use for UI carousel/slider code components (CSS/Compose Slider), study summary
  notes for personal exam cramming without presentation slides, or writing long-form Word essays.
---

# Skill Làm Slide Thuyết Trình Đa Môn Học (`lam-slide-thuyet-trinh`)

Quy trình thiết kế bộ slide thuyết trình rõ ràng, cô đọng, phân bổ thời lượng hợp lý và dùng được cho mọi môn học đại học (Kỹ thuật, CNTT, Kinh tế, Ngoại ngữ, Kỹ năng mềm...).

## Quy trình bắt buộc 3 bước

### Bước 1: Thu thập ngữ cảnh (Hỏi đề tài & thời lượng)
Nếu người dùng chưa nêu rõ, hãy hỏi ngắn gọn tối đa 3 câu trước khi viết chi tiết:
1. **Đề tài & Môn học** là gì? (VD: *Giao thức TCP/UDP — môn Mạng máy tính*, hoặc *Chiến lược Marketing — môn Quản trị học*).
2. **Thời lượng trình bày** bao nhiêu phút (hoặc số slide mong muốn)?
3. **Đối tượng nghe & hình thức** (thuyết trình nhóm trên lớp, bảo vệ đồ án cuối kỳ, hay seminar)?

*(Trường hợp người dùng đã cho đủ đề tài + thời lượng hoặc yêu cầu xuất trọn bộ ngay, chuyển thẳng sang Bước 2 và Bước 3).*

### Bước 2: Lập dàn ý tổng thể (Outline & Phân bổ thời gian)
Tham khảo khung cấu trúc tại [dan-y-mau.md](./references/dan-y-mau.md) để lập bảng dàn ý:
- Quy đổi thời lượng chuẩn: trung bình **1 – 1.5 phút / slide nội dung** (ví dụ bài 10 phút → khoảng **8 – 10 slides** tính cả trang bìa và Q&A).
- Chia thành 4 phần mạch lạc: **Mở đầu (Hook & Mục tiêu)** → **Cơ sở / Vấn đề cốt lõi** → **Phân tích / Giải pháp / Demo thực tế** → **Tổng kết & Q&A**.
- Nếu đang tương tác nhiều lượt, trình bày dàn ý trước để người dùng duyệt hoặc điều chỉnh trọng tâm trước khi bung chi tiết từng slide.

### Bước 3: Viết chi tiết từng Slide theo quy tắc trình bày
Đọc và tuân thủ nghiêm ngặt quy tắc tại [quy-tac-trinh-bay.md](./references/quy-tac-trinh-bay.md). Với **mỗi slide**, luôn trình bày đủ 4 mục:
1. **Tiêu đề Slide** (ngắn gọn, mang thông điệp chính của slide đó).
2. **Nội dung hiển thị trên Slide** (tối đa **4–5 gạch đầu dòng**, mỗi dòng **không quá 10–12 từ** — tuyệt đối không chép nguyên đoạn văn dài lên slide).
3. **Gợi ý Visual / Bố cục** (sơ đồ khối, bảng so sánh 2 cột, biểu đồ, ảnh chụp demo hoặc code snippet ngắn <= 8 dòng).
4. **Lời dẫn thuyết trình (Speaker Notes)** kèm thời lượng ước tính (những gì người thuyết trình nói miệng để giải thích sâu cho các ý ngắn trên slide).
