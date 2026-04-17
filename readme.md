

Tài liệu này không chỉ giúp bạn quản lý dự án tốt hơn mà còn là một bộ khung (template) chuẩn để bạn có thể áp dụng cho các dự án Automation thực tế tại doanh nghiệp.

Tệp này bao gồm:
1.  **Tổng quan kiến trúc:** Cách máy thật và Docker Container "bắt tay" với nhau qua Volumes.
2.  **Hướng dẫn cài đặt & Thực thi:** Các bước từ A-Z để chạy dự án trên bất kỳ máy tính nào.
3.  **Bảng tra cứu lệnh Docker:** Tập hợp các lệnh `compose` và `debug` hay dùng nhất.
4.  **Nhật ký khắc phục sự cố (Troubleshooting):** Tổng hợp 4 lỗi lớn về Volume lock, Path mismatch và Browser security cùng cách xử lý triệt để.

Your Markdown file is ready
[file-tag: README-Automation-Docker-v1.md]

```python
import os

readme_content = """# Playwright Java Automation Framework with Docker

Dự án này cung cấp một môi trường Automation Test hoàn chỉnh, cô lập và nhất quán bằng cách sử dụng **Playwright**, **Java (Maven)** và **Docker Compose**. Mục tiêu là giúp Senior QE triển khai test kịch bản trình duyệt mà không cần cài đặt môi trường phức tạp trên máy local.

---

## 🏗 Kiến trúc dự án

Dự án hoạt động dựa trên cơ chế **Binding Volumes**, cho phép mã nguồn từ máy thật (Host) được đồng bộ thời gian thực vào bên trong Container.

- **Máy thật (Host):** Nơi bạn viết code kịch bản test (`.java`), quản lý thư viện (`pom.xml`) và đọc báo cáo (`allure-report`).
- **Container (Docker):** Một hệ điều hành Ubuntu thu nhỏ đã cài sẵn Java 17, Maven và các trình duyệt (Chromium, Firefox, WebKit).
- **Sự kết nối:** Docker Compose ánh xạ thư mục code vào `/app` bên trong container. Khi bạn gõ lệnh chạy, Container mượn code của bạn để thực thi và đẩy ngược kết quả báo cáo ra ngoài.

---

## 🚀 Hướng dẫn thực thi

### 1. Chuẩn bị
Đảm bảo máy tính đã cài đặt:
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- VS Code (Khuyên dùng)

### 2. Chạy Test
Mở Terminal tại thư mục gốc của dự án và chạy:
```bash
docker-compose up
```

### 3. Xem báo cáo (Allure Report)
Sau khi test hoàn thành, thư mục `allure-report` sẽ xuất hiện. Để xem Dashboard:
- Chuột phải vào `allure-report/index.html` -> Chọn **Open with Live Server**.
- *Lưu ý: Không mở trực tiếp bằng Chrome vì cơ chế bảo mật CORS sẽ chặn hiển thị dữ liệu.*

---

## 🛠 Các lệnh Docker quan trọng

| Lệnh | Mô tả |
| :--- | :--- |
| `docker-compose up` | Khởi động container, mount code và bắt đầu chạy test. |
| `docker-compose down` | Dừng và xóa container, dọn dẹp hệ thống sau khi chạy. |
| `docker-compose logs -f` | Xem log chi tiết của Maven/TestNG theo thời gian thực. |
| `docker system prune -a` | Dọn dẹp các image/container rác để giải phóng dung lượng ổ cứng. |

---

## 📜 Nhật ký xử lý lỗi (Troubleshooting)

Trong quá trình phát triển, chúng ta đã xử lý các lỗi trọng yếu sau:

### 1. Lỗi: `pull access denied` hoặc Image không tồn tại
- **Triệu chứng:** Chạy `docker run <tên_thư_mục>` bị báo lỗi không tìm thấy repository.
- **Nguyên nhân:** Lệnh `docker run` dùng để chạy image đơn lẻ từ Internet. Thư mục dự án chưa được đóng gói thành image.
- **Khắc phục:** Luôn dùng `docker-compose up` để Docker đọc file cấu hình `.yml`.

### 2. Lỗi: `Failed to delete /app/target/surefire-reports`
- **Triệu chứng:** Maven báo lỗi không thể xóa thư mục khi chạy lệnh `clean`.
- **Nguyên nhân:** Do Docker Volume đang "khóa" thư mục này để đồng bộ ra máy thật, khiến tiến trình `clean` của Maven bị chặn.
- **Khắc phục:** Sửa `command` từ `mvn clean test` thành `mvn test`. Docker sẽ tự động ghi đè kết quả mới.

### 3. Lỗi: `allure-results not found` (Báo cáo trắng)
- **Triệu chuyên:** Test chạy PASS nhưng Allure Report báo `skipped` hoặc không có dữ liệu.
- **Nguyên nhân:** Allure Maven Plugin mặc định tìm dữ liệu trong `target/allure-results`, trong khi Playwright lại lưu ở thư mục gốc.
- **Khắc phục:** Thêm cấu hình `<resultsDirectory>${project.basedir}/allure-results</resultsDirectory>` vào `pom.xml`.

### 4. Lỗi: Allure Report loading vô tận (Màn hình trắng)
- **Triệu chứng:** Mở file `index.html` bằng Chrome/Edge nhưng không thấy biểu đồ.
- **Nguyên nhân:** Cơ chế bảo mật của trình duyệt chặn việc đọc file JSON từ ổ cứng (Local file access).
- **Khắc phục:** Sử dụng Extension **Live Server** trong VS Code hoặc mở bằng trình duyệt **Firefox/Safari**.

---

## 📂 Cấu trúc Volume ánh xạ
- `./:/app`: Đồng bộ mã nguồn.
- `maven-repo:/root/.m2`: Cache thư viện (giúp các lần chạy sau nhanh hơn).
- `./allure-results:/app/allure-results`: Xuất dữ liệu thô.
- `./allure-report:/app/target/site/allure-maven-plugin`: Xuất báo cáo HTML đẹp mắt.
"""

with open("README-Automation-Docker-v1.md", "w", encoding="utf-8") as f:
    f.write(readme_content)
```