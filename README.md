# LTTBDD — Lập Trình Thiết Bị Di Động & Bộ Agent Skills Dành Cho Sinh Viên

Repository lưu trữ bài tập thực hành học phần **Lập trình Thiết bị Di động (UTH)** từ **Tuần 1 → Tuần 7** và bộ **3 Agent Skills công khai** hỗ trợ học tập đại học.

---

## Cài Đặt Nhanh Bộ 3 Agent Skills (Public Skills)

Các bạn sinh viên khác có thể cài đặt toàn cục (**Global Install**) 3 skills trong thư mục [`skills/`](./skills) để dùng ngay trên **Antigravity**, **Claude Code**, **Cursor** hoặc bất kỳ công cụ nào hỗ trợ chuẩn [agentskills.io](https://agentskills.io):

| Tên Skill | Công dụng chính |
| :--- | :--- |
| [`don-xin-nghi-hoc`](./skills/don-xin-nghi-hoc) | Soạn đơn xin phép nghỉ học chuẩn hành chính đại học (kèm mẫu đơn & quy định chuyên cần; tự tránh nhầm với đơn xin việc). |
| [`email-giang-vien`](./skills/email-giang-vien) | Soạn thư liên hệ thầy cô (xin nghỉ, xin gia hạn deadline, hỏi bài) đúng chuẩn `Subject` + `MSSV` ngay cả khi không gõ chữ `"email"`. |
| [`lam-slide-thuyet-trinh`](./skills/lam-slide-thuyet-trinh) | Lên dàn ý phân bổ thời gian & viết chi tiết nội dung + Speaker Notes từng slide thuyết trình cho mọi môn học. |

### Cách 1: Cài một dòng bằng `npx skills`
```bash
npx skills add https://github.com/huy11112345/LTTBDD --skill don-xin-nghi-hoc -g
npx skills add https://github.com/huy11112345/LTTBDD --skill email-giang-vien -g
npx skills add https://github.com/huy11112345/LTTBDD --skill lam-slide-thuyet-trinh -g
```

### Cách 2: Cài thủ công bằng Git (Windows PowerShell / macOS / Linux)
```powershell
git clone https://github.com/huy11112345/LTTBDD.git

# Cho Google Antigravity (Global):
New-Item -ItemType Directory -Force "$HOME\.gemini\config\skills" | Out-Null
Copy-Item -Recurse -Force .\LTTBDD\skills\* "$HOME\.gemini\config\skills\"

# Cho Claude Code (Global):
New-Item -ItemType Directory -Force "$HOME\.claude\skills" | Out-Null
Copy-Item -Recurse -Force .\LTTBDD\skills\* "$HOME\.claude\skills\"
```

---

## Danh Mục Bài Tập Trong [`SourceCode/`](./SourceCode)
- **Tuần 1**: Câu 1, Câu 2, Câu 3 (Student Profile), Câu 4 (UI Components cơ bản)
- **Tuần 2**: Thực hành 3 (Máy tính Compose), Bài 1 (`for` + `nullable`), Bài 2 (`if / else`), Bài 3 (Bảng điểm tổng hợp)
- **Tuần 3**: Bài 1 — Navigation & Toàn bộ 19 thành phần UI cơ bản + Tự tìm hiểu
- **Tuần 4**: Bài 1 (UTH Todo OOP + Navigation), Bài 2 (Quản lý Thư viện — 4 đặc trưng OOP), Bài 3 (SmartTasks Data Flow 4 màn hình)
- **Tuần 5**: Bài 1 (Firebase Authentication), Bài 2 (Tích hợp toàn bộ hệ sinh thái Firebase)
- **Tuần 6**: Bài 1 (UTH SmartTasks UI + REST API), Nâng cao 1 (Xử lý quyền Runtime), Nâng cao 2 (Crypto Market — Retrofit & Coroutines Concurrency)
- **Tuần 7**: Bài 1 (Thực hành MVVM Thông báo 10s EmptyView), Bài 2 (UTH SmartTasks Thêm việc mới MVVM + API + UI/UX), Bài 3 (Báo cáo Agent Skills & Slide mẫu)
