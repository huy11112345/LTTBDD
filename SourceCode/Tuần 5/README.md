# Tuần 5 — Thực Hành Firebase (Android Kotlin + Jetpack Compose)

## Danh sách bài tập
1. **Bài 1 (`UTH Auth` — Firebase Authentication)**
   - Hỗ trợ đăng nhập đa phương thức: **Google**, **Facebook**, **Email & Mật khẩu**, **Số điện thoại (OTP)**, và **Khách (Anonymous)**.
   - Xử lý đầy đủ 3 luồng yêu cầu:
     - Nhấn đăng nhập lỗi → Hiển thị banner thông báo mã lỗi chi tiết.
     - Nhấn đăng nhập thành công → Hiển thị thông báo thành công và chuyển vào **Trang chủ UTH Todo**.
     - Nhấn vào avatar / mục **Cài đặt** trên Trang chủ → Mở màn hình **Hồ sơ cá nhân** (xem thông tin liên kết, biểu đồ tuần & nút **Đăng xuất**).

2. **Bài 2 (`UTH Firebase Suite` — Tích hợp toàn bộ dịch vụ Firebase)**
   - Đã khai báo và tích hợp đầy đủ bộ thư viện `firebase-bom`:
     - **Authentication** (`firebase-auth`)
     - **Realtime Database** (`firebase-database`) — đồng bộ công việc tức thì
     - **Cloud Firestore** (`firebase-firestore`) — lưu trữ hồ sơ người dùng
     - **Cloud Storage** (`firebase-storage`) — tải lên tệp đính kèm
     - **Cloud Messaging / FCM** (`firebase-messaging` + `UthFirebaseMessagingService`) — nhận token, đăng ký topic và bắn thông báo hệ thống
     - **Google Analytics** (`firebase-analytics`) — luồng ghi nhật ký sự kiện trực tiếp
     - **Remote Config** (`firebase-config`) — cập nhật động nội dung banner & cấu hình quảng cáo
     - **Crashlytics** (`firebase-crashlytics`) — ghi nhận báo cáo lỗi non-fatal
     - **Grow & Earn**: Chia sẻ Dynamic Invite Link & hiển thị Smart Banner AdMob.

## Hướng dẫn chạy thử & kết nối Firebase Console thật
- **Chạy ngay không cần cấu hình thêm**: Mở trực tiếp `Bài 1` hoặc `Bài 2` trong Android Studio và nhấn **Run** — ứng dụng đã có sẵn cấu hình mẫu trong `app/src/main/res/values/strings.xml` và `app/google-services.json`.
- **Khi muốn nối với project Firebase thật trên Console**:
  1. Tạo project tại `https://console.firebase.google.com` với package `com.example.myapplication`.
  2. Tải file `google-services.json` thật đè vào `app/google-services.json` và cập nhật các khóa tương ứng trong `app/src/main/res/values/strings.xml` (`google_api_key`, `google_app_id`, `project_id`...). Ứng dụng sẽ tự động chuyển sang gọi trực tiếp lên Cloud project của bạn.
