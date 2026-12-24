# BT11 — Chat tư vấn sản phẩm qua WebSocket

Ứng dụng Spring Boot cung cấp giao diện chat khách hàng và ShopBot tra cứu catalog sản phẩm mẫu. WebSocket thuần truyền tin nhắn realtime; không cần thư viện JavaScript từ CDN.

## Thông tin sinh viên
- Họ và tên: **[Điền họ và tên sinh viên]**
- MSSV: **[Điền mã số sinh viên]**
- Môn học: Lập trình Web
- Bài tập: 11 — WebSocket và Spring Boot

Hãy cập nhật họ tên và MSSV trong `src/main/resources/static/index.html` trước khi nộp.

## Yêu cầu
- JDK 17 trở lên
- Internet ở lần chạy đầu để Maven Wrapper tải Maven và các dependency

## Chạy trên Windows
Mở PowerShell/CMD tại thư mục project đã clone:

```powershell
.\mvnw.cmd spring-boot:run
```

Sau khi Maven tải dependency lần đầu và ứng dụng báo chạy tại cổng 8081, mở http://localhost:8081. macOS/Linux chạy `./mvnw spring-boot:run`.

Nếu cổng 8081 đang được chương trình khác sử dụng, dừng chương trình đó hoặc đổi `server.port` trong `src/main/resources/application.properties`.

## Cách thử
1. Mở trang và đợi trạng thái chuyển thành “Đang hoạt động”.
2. Hỏi “danh sách sản phẩm”, “giá laptop Asus” hoặc “thông tin iPhone 15”.
3. Mở thêm cửa sổ/trình duyệt để kiểm tra trao đổi realtime.

## Luồng WebSocket
Trình duyệt kết nối tới `/ws-chat`. Server nhận JSON, phát tin khách hàng tới các phiên đang kết nối và trả lời ShopBot cho phiên gửi. Bot tìm thông tin trong catalog mẫu lưu trong `ChatWebSocketHandler`; dữ liệu chat không lưu sau khi server dừng.

