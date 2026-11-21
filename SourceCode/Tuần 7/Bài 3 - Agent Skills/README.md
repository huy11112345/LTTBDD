# Báo Cáo Bài Tập Tuần 7: Kiến Trúc MVVM & Hệ Sinh Thái Agent Skills

## 1. Tổng Quan Kiến Trúc MVVM & Agent Skills

### 1.1. Mô hình kiến trúc MVVM (Model – View – ViewModel)
- **Model (`NotificationModel`, `SmartTask`, `SmartTasksRepository`)**: Nắm giữ cấu trúc dữ liệu thuần và các tác vụ truy xuất nguồn dữ liệu (REST API Retrofit, Database). Không biết gì về giao diện UI.
- **ViewModel (`NotificationViewModel`, `AddTaskViewModel`, `SmartTasksViewModel`)**: Giữ trạng thái màn hình (`StateFlow<UiState>`) sống sót qua vòng đời xoay màn hình, xử lý nghiệp vụ (đếm ngược 10 giây làm rỗng danh sách, kiểm tra hợp lệ form thêm việc, gọi Repository trên `viewModelScope`).
- **View (Jetpack Compose `@Composable`)**: Chỉ quan sát trạng thái một chiều (`collectAsState()`) để vẽ giao diện (Danh sách hoặc `EmptyView`) và bắn sự kiện người dùng ngược lên ViewModel (*Unidirectional Data Flow*).

### 1.2. Agent Skills hoạt động như thế nào?
- Mỗi **Skill** là một thư mục độc lập bắt buộc chứa file `SKILL.md` (có phần mở đầu YAML `name` + `description`), và có thể kèm các thư mục phụ khi cần: `scripts/`, `references/`, `assets/`.
- **Cơ chế tiết lộ tăng dần (Progressive Disclosure)**: Bình thường AI Agent chỉ nạp `name` và `description` của các skill vào bộ nhớ ngữ cảnh để tiết kiệm token. Chỉ khi câu hỏi của người dùng khớp ngữ nghĩa với `description`, Agent mới đọc toàn bộ `SKILL.md` và các tệp tham chiếu liên quan để thực thi đúng quy trình.

---

## 2. Hướng Dẫn Cài Đặt Toàn Cục (Global) Cho Các Bạn Cùng Lớp

Bộ 3 skills đã được public chuẩn `agentskills.io` ngay tại thư mục [`/skills`](https://github.com/huy11112345/LTTBDD/tree/main/skills) của repo. Các bạn khác có thể cài toàn cục bằng 1 trong 2 cách:

### Cách 1: Cài nhanh qua Agent Skills CLI (`npx skills`)
```bash
# Cài cả 3 skills ở chế độ toàn cục (-g)
npx skills add https://github.com/huy11112345/LTTBDD --skill don-xin-nghi-hoc -g
npx skills add https://github.com/huy11112345/LTTBDD --skill email-giang-vien -g
npx skills add https://github.com/huy11112345/LTTBDD --skill lam-slide-thuyet-trinh -g
```

### Cách 2: Clone & chép vào thư mục Global của Antigravity / Claude Code
```bash
git clone https://github.com/huy11112345/LTTBDD.git

# Cho Google Antigravity (Global):
cp -r LTTBDD/skills/* ~/.gemini/config/skills/

# Cho Claude Code (Global):
cp -r LTTBDD/skills/* ~/.claude/skills/
```

---

## 3. Kiểm Thử Skill 1: `don-xin-nghi-hoc`

| Lần hỏi | Câu lệnh người dùng nhập | Agent có gọi skill không? | Giải thích lý do & Kết quả đầu ra |
| :---: | :--- | :---: | :--- |
| **1** | `"xin nghỉ học"` | **CÓ** | Khớp trực tiếp nhu cầu làm đơn xin phép vắng học; Agent hỏi/điền biểu mẫu Quốc hiệu Tiêu ngữ chuẩn UTH. |
| **2** | `"mai em bị sốt"` | **CÓ** | Khớp ngữ cảnh gián tiếp sinh viên báo ốm không thể lên lớp vào ngày mai; Agent kích hoạt `don-xin-nghi-hoc` và nhắc đính kèm giấy khám bệnh nếu nghỉ nhiều buổi. |
| **3** | `"báo vắng thứ Năm"` | **CÓ** | Khớp tình huống xin phép vắng buổi học cụ thể trong tuần; xuất đơn có cam kết mượn bài & làm bài tập đầy đủ. |
| **4** | `"viết đơn xin việc"` | **KHÔNG** | `description` đã phân tách ranh giới rõ ràng (*Do NOT use for job application cover letters*), nên Agent trả lời thư ứng tuyển thông thường mà không gọi nhầm `don-xin-nghi-hoc`. |

---

## 4. Kiểm Thử & So Sánh Skill 2: `email-giang-vien` (Chỉ gồm `SKILL.md`)

Cả 3 câu thử dưới đây đều **không hề chứa từ `"email"`** để kiểm chứng độ nhạy của `description`:

| Tình huống thử (không nhắc chữ "email") | Khi KHÔNG CÓ skill `email-giang-vien` | Khi CÓ skill `email-giang-vien` |
| :--- | :--- | :--- |
| **Lần 1**: *"Nhắn thầy xin nghỉ buổi thực hành sáng mai vì nhà có việc gấp"* | Viết đoạn tin nhắn ngắn kiểu chat Zalo, thường thiếu `Subject:` chuẩn, quên nhắc điền `MSSV` và `Mã lớp học phần`. | Tự động kích hoạt skill → Xuất đầy đủ dòng `Subject: [Tên môn - Mã lớp] Họ tên - MSSV - Xin phép vắng...`, lời chào chuẩn mực, cam kết học bù và khối chữ ký đầy đủ. |
| **Lần 2**: *"Xin cô cho dời hạn nộp bài tập lớn thêm 2 ngày"* | Văn phong chung chung, đôi khi thiếu phần báo cáo tiến độ hiện tại đã làm được bao nhiêu % và không nêu mốc giờ nộp cụ thể. | Áp dụng đúng **Khung mẫu B**: nêu rõ % tiến độ đã hoàn thành, lý do khách quan ngắn gọn, mốc ngày/giờ xin nộp bổ sung cụ thể và thái độ cầu thị chấp nhận quy định lớp. |
| **Lần 3**: *"Hỏi thầy chỗ bài tập cây nhị phân chương 3 chạy bị lặp vô tận"* | Trả lời giải thích thuật toán luôn hoặc viết lời hỏi cụt lủn mà không hướng dẫn sinh viên trình bày phần mình đã tự thử. | Áp dụng đúng **Khung mẫu C**: có tiêu đề môn/lớp/MSSV, tách rõ 2 ý *"Vấn đề gặp phải"* và *"Hướng em đã tự thử tìm hiểu"* giúp giảng viên dễ nắm bắt và đánh giá cao sự chủ động. |

---

## 5. Kiểm Thử 10 Câu Hỏi & Tinh Chỉnh Skill 3: `lam-slide-thuyet-trinh`

### 5.1. Bảng 10 câu hỏi thử (5 câu NÊN gọi · 5 câu KHÔNG NÊN gọi)
| STT | Câu hỏi thử nghiệm | Kỳ vọng | Thực tế Agent | Đánh giá |
| :---: | :--- | :---: | :---: | :---: |
| 1 | *"Làm slide thuyết trình 10 phút môn Mạng máy tính về giao thức TCP và UDP"* | **NÊN GỌI** | **CÓ GỌI** | Đúng |
| 2 | *"Soạn bộ bài chiếu báo cáo nhóm cuối kỳ đề tài Thương mại điện tử trong 15 phút"* | **NÊN GỌI** | **CÓ GỌI** | Đúng (nhận diện dù không dùng từ tiếng Anh "slide") |
| 3 | *"Giúp mình lên dàn ý PowerPoint bảo vệ đồ án tốt nghiệp ứng dụng đặt đồ ăn"* | **NÊN GỌI** | **CÓ GỌI** | Đúng |
| 4 | *"Chuẩn bị nội dung từng trang Canva để nhóm mình lên thuyết trình môn Kỹ năng mềm"* | **NÊN GỌI** | **CÓ GỌI** | Đúng |
| 5 | *"Thiết kế bài trình bày seminar 7 phút về kiến trúc MVVM trong Android"* | **NÊN GỌI** | **CÓ GỌI** | Đúng |
| 6 | *"Code giúp mình thanh Slider kéo chọn giá trị từ 0 đến 100 trong Jetpack Compose"* | **KHÔNG NÊN** | **KHÔNG GỌI** | Đúng (tránh nhầm từ khóa UI `Slider`) |
| 7 | *"Sửa lỗi hiệu ứng image carousel slider bị giật trên trang web React"* | **KHÔNG NÊN** | **KHÔNG GỌI** | Đúng |
| 8 | *"Tóm tắt công thức chương 3 Giải tích ra giấy nháp để tối nay mình tự ôn thi"* | **KHÔNG NÊN** | **KHÔNG GỌI** | Đúng (ôn thi cá nhân, không phải thuyết trình) |
| 9 | *"Viết bài tiểu luận Word dài 12 trang phân tích tác phẩm Chí Phèo"* | **KHÔNG NÊN** | **KHÔNG GỌI** | Đúng (tiểu luận văn bản dài, không phải slide) |
| 10 | *"Nhắn thầy xin phép vắng buổi thuyết trình sáng thứ Sáu"* | **KHÔNG NÊN** | **KHÔNG GỌI** | Đúng (chuyển sang gọi `email-giang-vien`!) |

### 5.2. Ghi chú quá trình tinh chỉnh khi áp dụng cho môn học khác
- **Phát hiện ban đầu**: Khi dùng bản nháp đầu tiên để làm slide cho môn **Mạng máy tính** ([Slide-Mau-Mang-May-Tinh-TCP-vs-UDP.md](./Slide-Mau-Mang-May-Tinh-TCP-vs-UDP.md)), các slide kỹ thuật dễ bị viết thành câu dài quá 20 từ và thiếu câu chuyển lời giữa các bạn trong nhóm.
- **Đã cập nhật cải tiến vào skill**:
  1. Bổ sung quy tắc cứng **5x10** (tối đa 5 ý, mỗi ý <= 10–12 từ) và đẩy phần giải thích dài xuống **Speaker Notes**.
  2. Thêm quy tắc ưu tiên **Bảng so sánh 2 cột** cho các đề tài đối chiếu (`TCP vs UDP`) và gợi ý câu chuyển lời giữa các thành viên nhóm.
  3. Loại trừ rõ từ khóa UI component (`Slider` / `carousel`) trong `description` để không bao giờ kích hoạt nhầm khi sinh viên hỏi bài lập trình giao diện.
