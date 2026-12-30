# Nhật ký thực hiện: Nhắc Hạn

Bùi Hoàng Long - K235480106044 - K59KTP.K01

## 1. Ý tưởng và yêu cầu
Sinh viên có nhiều bài tập và dễ quên hạn. Em muốn làm app ghi lại bài tập, sắp xếp theo hạn, cảnh báo bằng màu và chạy offline.

## 2. Xây dựng prompt
Em dùng Claude để làm rõ ý tưởng và soạn prompt, sau đó dán vào mục "Build an Android app" của Google AI Studio.

Prompt cuối cùng:

```text
Tạo ứng dụng Android native (Kotlin, Jetpack Compose) tên "Nhắc Hạn", giúp sinh viên quản lý hạn nộp bài tập.
Chức năng:
- Thêm, sửa, xóa bài tập: tên, môn học, hạn nộp (chọn ngày giờ), ghi chú.
- Danh sách sắp theo hạn gần nhất, hiển thị số ngày còn lại; đỏ nếu quá hạn hoặc còn dưới 1 ngày, vàng nếu dưới 3 ngày.
- Đánh dấu đã hoàn thành; lọc: Tất cả / Chưa xong / Đã xong.
- Lưu dữ liệu offline trên máy, mở lại app không mất.
Giao diện: tiếng Việt, Material 3, hỗ trợ chế độ tối.
Yêu cầu: không cần đăng nhập, không cần API key, project mở và build được bằng Android Studio.
Kèm README.md: tên app, ý tưởng, chức năng, tác giả Bùi Hoàng Long, MSSV K235480106044, lớp K59KTP.K01.
```

<img src="images/01-y-tuong-prompt.png" width="600">

## 3. Sinh mã nguồn bằng Google AI Studio
AI Studio sinh ứng dụng Kotlin, Jetpack Compose cùng file README.md. Từ menu Export có thể đẩy mã lên GitHub.

<img src="images/02-aistudio-sinh-code.png" width="600">

## 4. Push lên GitHub
Mã nguồn được đẩy lên repo ở chế độ Public.

<img src="images/03-push-github.png" width="600">

## 5. Clone và build bằng Android Studio
Em clone repo về Android Studio, tạo file `debug.keystore` bằng lệnh `keytool` và build được file `app-debug.apk`.

<img src="images/04-android-studio-build.png" width="600">

## 6. Chạy ứng dụng
Ứng dụng chạy trên điện thoại Android thật, hiển thị màn hình chính ở giao diện tối.

<img src="images/05-app-chay-tren-dien-thoai.png" width="300">
