# Bộ Slide Mẫu Tạo Bằng Skill `lam-slide-thuyet-trinh`

- **Môn học áp dụng**: Mạng máy tính (Computer Networks)
- **Đề tài**: So sánh Giao thức TCP và UDP ở Tầng Giao vận (Transport Layer)
- **Thời lượng**: 10 phút (9 Slides)
- **Đối tượng nghe**: Giảng viên & sinh viên lớp học phần Mạng máy tính

---

## Dàn Ý Tổng Thể & Phân Bổ Thời Lượng (Bước 2 của Skill)

| Slide | Tiêu đề Slide | Thời lượng | Mục tiêu truyền tải |
| :---: | :--- | :---: | :--- |
| 1 | Trang bìa: TCP vs UDP — Chọn Đúng Hay Chọn Nhanh? | 0.5 phút | Giới thiệu đề tài & thành viên nhóm |
| 2 | Đặt vấn đề: Vì sao xem livestream khác tải tệp ZIP? | 1.0 phút | Gợi mở trực quan bằng 2 tình huống thực tế |
| 3 | Vai trò của Tầng Giao vận (Transport Layer) | 1.0 phút | Định vị TCP & UDP trong mô hình OSI / TCP-IP |
| 4 | TCP: Giao thức hướng kết nối & Đáng tin cậy | 1.5 phút | Cơ chế bắt tay 3 bước (3-Way Handshake) & kiểm soát lỗi |
| 5 | UDP: Giao thức phi kết nối & Tốc độ tối đa | 1.5 phút | Cấu trúc gói tin siêu nhẹ 8 bytes, truyền tức thì |
| 6 | Bảng đối chiếu trực diện: TCP vs UDP | 1.5 phút | So sánh 5 tiêu chí cốt lõi trên bảng 2 cột |
| 7 | Khi nào dùng TCP? Khi nào dùng UDP? | 1.5 phút | Ứng dụng thực tế (Web/Email/Bank vs Game/VoIP/DNS) |
| 8 | Xu hướng mới: HTTP/3 & QUIC trên nền UDP | 0.5 phút | Mở rộng kiến thức thực tiễn hiện đại |
| 9 | Tổng kết 3 từ khóa & Hỏi đáp (Q&A) | 1.0 phút | Chốt thông điệp cốt lõi & mời câu hỏi từ lớp |

---

## Nội Dung Chi Tiết Từng Slide (Bước 3 của Skill)

### Slide 1: TCP vs UDP — Chọn Tin Cậy Hay Chọn Tốc Độ?
- **Nội dung trên Slide**:
  - Học phần: Mạng máy tính
  - Chủ đề: Giao thức Tầng Giao vận (Transport Layer)
  - Thực hiện: Nhóm Sinh viên UTH
- **Gợi ý Visual**: Biểu tượng 2 làn đường đối lập — một bên là xe bọc thép kiểm tra biên nhận (TCP), một bên là tàu cao tốc chạy thẳng không trạm dừng (UDP).
- **Speaker Notes (0.5 phút)**: *"Chào thầy và các bạn. Mỗi ngày chúng ta vừa chuyển khoản ngân hàng không được phép sai 1 đồng, vừa chơi game hay gọi video cần độ trễ tính bằng mili-giây. Đằng sau hai nhu cầu trái ngược đó chính là hai giao thức trụ cột của Tầng Giao vận: TCP và UDP."*

### Slide 2: Vì Sao Tải File ZIP Khác Xem Livestream?
- **Nội dung trên Slide**:
  - **Tải file `.zip` / Chuyển khoản**: Sai 1 bit → Hỏng toàn bộ file
  - **Gọi Video / Game Online**: Trễ 2 giây → Trải nghiệm đứt quãng
  - Không có một giao thức duy nhất tối ưu cho cả hai!
- **Gợi ý Visual**: Chia đôi màn hình: Trái là icon File ZIP bị lỗi Corrupted; Phải là khung gọi Video Call bị xoay vòng Loading.
- **Speaker Notes (1.0 phút)**: *"Nếu tải một file nén bài tập mà thiếu chỉ vài byte, bạn sẽ không giải nén được. Nhưng khi đang gọi video, nếu rớt 1 khung hình cách đây 2 giây thì việc dừng hình chờ gửi lại là vô nghĩa — người dùng cần khung hình mới nhất ngay lập tức."*

### Slide 3: Vị Trí Của TCP & UDP Trong Mô Hình TCP/IP
- **Nội dung trên Slide**:
  - Nằm tại **Tầng 4 — Transport Layer**
  - Giao tiếp đầu-cuối giữa tiến trình với tiến trình (*Port-to-Port*)
  - Phân tách dữ liệu từ tầng Application thành các `Segment` / `Datagram`
- **Gợi ý Visual**: Sơ đồ chồng 4 tầng `Application → Transport (TCP / UDP) → Internet (IP) → Network Access`, tô sáng tầng Transport.
- **Speaker Notes (1.0 phút)**: *"Trong khi tầng IP chỉ lo tìm đường đưa gói tin từ máy A tới máy B, thì tầng Giao vận dùng số hiệu cổng (Port) để giao đúng dữ liệu cho trình duyệt web hay ứng dụng chat đang mở trên máy đó."*

### Slide 4: TCP — Đảm Bảo Đủ, Đúng Thứ Tự, Không Lỗi
- **Nội dung trên Slide**:
  - **Hướng kết nối**: Bắt tay 3 bước (`SYN` → `SYN-ACK` → `ACK`)
  - **Độ tin cậy cao**: Có xác nhận `ACK` và tự động truyền lại khi mất gói
  - **Kiểm soát luồng & tắc nghẽn**: Tránh làm tràn bộ đệm bên nhận
  - **Đánh đổi**: Header lớn (`20–60 bytes`), độ trễ cao hơn
- **Gợi ý Visual**: Sơ đồ mũi tên chéo 3 bước bắt tay giữa `Client` và `Server`.
- **Speaker Notes (1.5 phút)**: *"TCP giống như gọi điện thoại: phải nhấc máy 'Alô, nghe rõ không?' rồi mới nói chuyện. Mỗi gói gửi đi đều đánh số thứ tự và chờ bên nhận xác nhận ACK; nếu thất lạc, TCP tự gửi lại."*

### Slide 5: UDP — Gửi Ngay Lập Tức, Tối Thiểu Chi Phí
- **Nội dung trên Slide**:
  - **Phi kết nối (Connectionless)**: Không cần bắt tay thiết lập phiên
  - **Header siêu gọn**: Cố định chỉ **8 bytes** (Source/Dest Port, Length, Checksum)
  - **Không truyền lại gói rớt**: Không gây nghẽn hàng đợi (*No Head-of-Line Blocking*)
  - **Hỗ trợ tốt**: Broadcast & Multicast một-nhiều
- **Gợi ý Visual**: Sơ đồ khối Header UDP vỏn vẹn 4 ô so với khối Header TCP nhiều trường phức tạp.
- **Speaker Notes (1.5 phút)**: *"Ngược lại, UDP giống như gửi bưu thiếp: ghi địa chỉ xong là bỏ thẳng vào thùng thư, không cần chờ xác nhận. Nhờ header chỉ 8 bytes và không dừng lại chờ gói rớt, UDP đạt tốc độ phản hồi cực nhanh. Sau đây bạn [Tên thành viên 2] sẽ đối chiếu trực tiếp hai giao thức này."*

### Slide 6: Bảng Đối Chiếu Trực Diện TCP vs UDP
- **Nội dung trên Slide**:
  | Tiêu chí | TCP | UDP |
  | :--- | :--- | :--- |
  | Kết nối | Hướng kết nối (3-way) | Phi kết nối |
  | Độ tin cậy | Đảm bảo 100%, truyền lại | Không đảm bảo (Best-effort) |
  | Thứ tự gói | Giữ đúng thứ tự | Có thể đến xáo trộn |
  | Kích thước Header | `20 – 60 bytes` | `8 bytes` cố định |
  | Tốc độ & Độ trễ | Chậm hơn | Rất nhanh, độ trễ thấp |
- **Gợi ý Visual**: Bảng 2 cột màu Xanh dương (TCP) và Cam (UDP) làm nổi bật dòng Độ tin cậy và Kích thước Header.
- **Speaker Notes (1.5 phút)**: *"Nhìn vào bảng đối chiếu, có thể thấy sự đánh đổi kinh điển trong kỹ thuật mạng: TCP đổi tốc độ và tài nguyên để lấy sự toàn vẹn tuyệt đối; còn UDP bỏ qua thủ tục kiểm soát để đổi lấy tốc độ thời gian thực."*

### Slide 7: Ứng Dụng Thực Tế — Chọn Đúng Công Cụ
- **Nội dung trên Slide**:
  - **Dùng TCP khi cần chính xác tuyệt đối**:
    - Web (`HTTP/1.1`, `HTTPS`), Email (`SMTP`, `IMAP`), Truyền file (`FTP`, `SSH`)
  - **Dùng UDP khi cần thời gian thực**:
    - Truy vấn tên miền (`DNS`), Họp trực tuyến (`WebRTC`, `VoIP`), Game Online, IoT
- **Gợi ý Visual**: Lưới icon ứng dụng quen thuộc chia làm 2 nhóm rõ rệt (Gmail, Chrome, GitHub vs Zoom, Valorant, DNS).
- **Speaker Notes (1.5 phút)**: *"Ví dụ điển hình nhất của UDP chính là DNS: khi bạn gõ google.com, chỉ mất đúng 1 gói hỏi và 1 gói đáp qua UDP mà không tốn thêm 3 bước bắt tay TCP."*

### Slide 8: Bước Tiến Hiện Đại — Giao Thức QUIC (HTTP/3)
- **Nội dung trên Slide**:
  - **Bài toán mới**: Web hiện đại vừa cần tin cậy như TCP, vừa cần nhanh như UDP
  - **Giải pháp `QUIC` (`HTTP/3`)**: Chạy trên nền **UDP** ở tầng Transport
  - Tích hợp sẵn mã hóa `TLS 1.3`, rút ngắn bắt tay còn `0-RTT / 1-RTT`
- **Gợi ý Visual**: Sơ đồ ngăn xếp `HTTP/2 (trên TCP)` đặt cạnh `HTTP/3 (trên QUIC + UDP)`.
- **Speaker Notes (0.5 phút)**: *"Thú vị là ngày nay Google, YouTube và Facebook đã dùng giao thức QUIC của HTTP/3: chạy trên nền UDP để loại bỏ độ trễ bắt tay, nhưng tự cài đặt cơ chế kiểm soát lỗi thông minh ở tầng trên."*

### Slide 9: Tổng Kết & Phiên Hỏi Đáp (Q&A)
- **Nội dung trên Slide**:
  - **TCP** = Toàn vẹn dữ liệu, đúng thứ tự, có xác nhận
  - **UDP** = Tốc độ cao, header 8 bytes, thời gian thực
  - **Nguyên tắc thiết kế**: Chọn giao thức theo đặc thù nghiệp vụ của ứng dụng
  - *Cảm ơn Thầy/Cô và các bạn đã lắng nghe! Mời các câu hỏi từ lớp.*
- **Gợi ý Visual**: 3 thẻ thông điệp ngắn gọn kèm mã QR dẫn tới tài liệu tham khảo (RFC 793 & RFC 768).
- **Speaker Notes (1.0 phút)**: *"Tóm lại, không có giao thức nào tốt hơn tuyệt đối — chỉ có giao thức phù hợp nhất với bài toán của bạn. Nhóm em xin cảm ơn thầy và các bạn đã lắng nghe, rất mong nhận được câu hỏi trao đổi ạ!"*
