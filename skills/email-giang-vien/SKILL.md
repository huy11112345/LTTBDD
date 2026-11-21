---
name: email-giang-vien
description: >-
  Use this skill whenever a student wants to contact, message, write to, ask, explain to,
  or send a request to a university lecturer, professor, or teaching assistant (thầy, cô,
  giảng viên, cố vấn học tập) — EVEN IF the user never mentions the word "email". Trigger on
  phrases like "nhắn thầy xin nghỉ buổi mai", "xin cô gia hạn deadline nộp bài", "hỏi thầy
  chỗ bài tập chương 3 chưa hiểu", "nhờ cô xem lại điểm", "báo giảng viên em nộp muộn",
  or "gửi thư cho thầy hướng dẫn đồ án". Do NOT use for formal paper absence forms with
  national motto headers (use don-xin-nghi-hoc) or messages to classmates/friends.
---

# Skill Viết Email Gửi Giảng Viên (`email-giang-vien`)

Soạn thảo nội dung liên hệ giảng viên ngắn gọn, lịch sự, đúng chuẩn môi trường đại học cho 3 nhóm tình huống phổ biến nhất: **xin phép nghỉ học**, **xin gia hạn nộp bài**, và **hỏi bài / trao đổi học thuật**.

## 1. Thông tin bắt buộc phải có
Trước khi viết (hoặc đặt biến giữ chỗ `[...]` nổi bật nếu người dùng chưa cung cấp), luôn đảm bảo đủ **5 thông tin định danh**:
1. **Họ và tên sinh viên**
2. **Mã số sinh viên (MSSV)**
3. **Lớp / Nhóm học phần** (ví dụ: `LTTBDD - Nhóm 02`)
4. **Tên môn học & buổi học** liên quan
5. **Lý do chính đáng / Câu hỏi cụ thể** (kèm hướng đã tự tìm hiểu nếu là hỏi bài, hoặc thời hạn đề xuất nếu xin gia hạn)

## 2. Quy tắc chuẩn hóa Tiêu đề (Subject Line)
Luôn tạo dòng `Subject:` rõ ràng để giảng viên lọc hộp thư ngay trong 3 giây:
`[Tên môn học - Mã lớp] Họ và tên - MSSV - Tóm tắt vấn đề`
- Ví dụ xin nghỉ: `[Lập trình TBDD - N02] Nguyễn Văn An - 077206010374 - Xin phép vắng buổi học sáng 05/12`
- Ví dụ xin gia hạn: `[Cấu trúc dữ liệu - N01] Nguyễn Văn An - 077206010374 - Xin phép gia hạn nộp Bài tập Tuần 6`
- Ví dụ hỏi bài: `[Mạng máy tính - N03] Nguyễn Văn An - 077206010374 - Câu hỏi về cơ chế bắt tay 3 bước TCP`

## 3. Khung mẫu theo từng tình huống

### Tình huống A: Xin phép nghỉ học qua Email
```text
Subject: [Tên môn học - Mã lớp] [Họ và tên] - [MSSV] - Xin phép vắng buổi học ngày [dd/mm]

Kính gửi [Thầy/Cô + Tên giảng viên],

Em là [Họ và tên], MSSV [MSSV], sinh viên lớp học phần [Tên môn học - Mã lớp] (ca học [Thứ ..., tiết ...]).

Hôm nay em viết thư này kính xin phép [Thầy/Cô] cho em được vắng mặt buổi học ngày [dd/mm/yyyy] vì lý do [lý do ngắn gọn, trung thực; đính kèm minh chứng nếu có].

Em xin cam kết sẽ tự xem lại slide bài giảng, trao đổi với các bạn trong lớp để nắm bài và hoàn thành đầy đủ bài tập của tuần này đúng hạn.

Em kính chúc [Thầy/Cô] nhiều sức khỏe. Em xin chân thành cảm ơn [Thầy/Cô]!

Trân trọng,
[Họ và tên]
MSSV: [MSSV] | Lớp: [Lớp sinh hoạt] | SĐT: [Số điện thoại]
```

### Tình huống B: Xin gia hạn nộp bài (Deadline Extension)
```text
Subject: [Tên môn học - Mã lớp] [Họ và tên] - [MSSV] - Xin phép gia hạn nộp [Tên bài tập/đồ án]

Kính gửi [Thầy/Cô + Tên giảng viên],

Em là [Họ và tên], MSSV [MSSV], sinh viên lớp [Tên môn học - Mã lớp].

Hiện tại em đã hoàn thành được khoảng [X%] nội dung của [Tên bài tập], cụ thể là [nêu ngắn gọn phần đã làm được]. Tuy nhiên, do [lý do khách quan ngắn gọn, không đổ lỗi vòng vo], em chưa kịp hoàn thiện trọn vẹn trước hạn chót lúc [giờ/ngày deadline gốc].

Em kính mong [Thầy/Cô] xem xét tạo điều kiện cho phép em được nộp bổ sung bài hoàn chỉnh chậm nhất trước [giờ/ngày đề xuất cụ thể]. Em xin chấp nhận quy định trừ điểm nộp trễ (nếu có) của lớp học phần.

Em rất mong nhận được sự thông cảm của [Thầy/Cô]. Em xin chân thành cảm ơn!

Trân trọng,
[Họ và tên]
MSSV: [MSSV] | Lớp: [Lớp sinh hoạt]
```

### Tình huống C: Hỏi bài / Nhờ giải đáp thắc mắc học thuật
```text
Subject: [Tên môn học - Mã lớp] [Họ và tên] - [MSSV] - Thắc mắc về [Chủ đề ngắn gọn]

Kính gửi [Thầy/Cô + Tên giảng viên],

Em là [Họ và tên], MSSV [MSSV], sinh viên lớp [Tên môn học - Mã lớp].

Trong quá trình ôn tập và làm bài phần [Tên chương / Bài tập số ...], em có một thắc mắc nhỏ kính nhờ [Thầy/Cô] hướng dẫn thêm ạ:
- Vấn đề gặp phải: [Mô tả rõ câu hỏi hoặc lỗi cụ thể ở dòng/bước nào].
- Hướng em đã tự thử tìm hiểu: [Nêu 1-2 cách em đã đọc tài liệu hoặc chạy thử nhưng chưa ra kết quả].

Khi có thời gian thuận tiện, em rất mong nhận được gợi ý của [Thầy/Cô] để em hiểu đúng bản chất vấn đề hơn. Em xin chân thành cảm ơn [Thầy/Cô]!

Trân trọng,
[Họ và tên]
MSSV: [MSSV] | Lớp: [Lớp sinh hoạt]
```

## 4. Kiểm tra lần cuối trước khi phản hồi
- Không dùng ngôn ngữ chat viết tắt (*ko, đc, tks, ạk*).
- Độ dài vừa phải (120–200 chữ), đi thẳng vào trọng tâm ngay đoạn thứ 2.
- Luôn giữ khối chữ ký sinh viên đầy đủ ở cuối thư.
