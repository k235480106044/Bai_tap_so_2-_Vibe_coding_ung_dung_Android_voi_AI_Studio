# Nhắc Hạn

Ứng dụng Android native (Kotlin, Jetpack Compose, Material 3) giúp sinh viên quản lý và theo dõi hạn nộp bài tập một cách gọn gàng, trực quan và hoàn toàn offline.

## Ý tưởng

Sinh viên thường có nhiều bài tập, báo cáo và đồ án cùng hạn nộp trong tuần từ nhiều môn học khác nhau. **Nhắc Hạn** tập trung vào trải nghiệm đơn giản, mở lên thấy ngay những việc cần ưu tiên trước: bài nào sắp hết hạn hoặc đã quá hạn sẽ được đẩy lên đầu và cảnh báo bằng màu sắc rõ ràng.

Ứng dụng hoạt động hoàn toàn offline trên thiết bị, không yêu cầu đăng nhập và không cần API key hay kết nối Internet.

## Chức năng chính

- **Thêm, sửa, xóa bài tập** gồm đầy đủ thông tin:
  - Tên bài tập
  - Môn học (kèm gợi ý nhanh từ các môn đã nhập trước đó)
  - Hạn nộp (chọn ngày bằng Material 3 `DatePicker`, chọn giờ 24h bằng `TimePicker` và các nút chọn nhanh *Hôm nay*, *Ngày mai*, *+3 ngày*, *+7 ngày*)
  - Ghi chú (không bắt buộc)
- **Tự động sắp xếp theo hạn gần nhất** và hiển thị thời gian còn lại theo tiếng Việt:
  - **Đỏ**: bài tập đã quá hạn hoặc còn dưới 1 ngày (`< 24 giờ`).
  - **Vàng**: bài tập còn dưới 3 ngày (`1–2 ngày`).
  - **Xanh ngọc**: bài tập còn từ 3 ngày trở lên.
  - **Xanh lá**: bài tập đã hoàn thành.
- **Đánh dấu đã hoàn thành / hoàn tác** trực tiếp ngay trên thẻ bài tập.
- **Lọc & tìm kiếm nhanh**:
  - Bộ lọc **Tất cả / Chưa xong / Đã xong** kèm số lượng.
  - Thống kê nhanh theo mức độ gấp (*Gấp / Quá hạn*, *Dưới 3 ngày*, *Đã xong*).
  - Tìm kiếm tức thì theo tên bài tập, môn học hoặc ghi chú.
- **Xác nhận xóa & Hoàn tác (Undo)** qua Snackbar sau khi xóa hoặc đổi trạng thái.
- **Lưu trữ dữ liệu offline bằng Room Database**, đóng/mở lại ứng dụng không mất dữ liệu.
- **Giao diện tiếng Việt, Material 3, hỗ trợ chế độ tối** (Theo hệ thống / Giao diện sáng / Giao diện tối, ghi nhớ lựa chọn trên máy).

## Công nghệ sử dụng

- **Ngôn ngữ**: Kotlin
- **Giao diện**: Jetpack Compose, Material Design 3, phông chữ **Be Vietnam Pro**
- **Kiến trúc**: MVVM (`ViewModel` + `StateFlow` + `Repository`)
- **Lưu trữ offline**: Room Database (với KSP) + `SharedPreferences` (lưu chế độ sáng/tối)
- **Bất đồng bộ**: Kotlin Coroutines & Flow
- **Hiển thị hình ảnh**: Coil

## Hướng dẫn mở và build bằng Android Studio

1. Mở **Android Studio** (khuyến nghị bản mới nhất hỗ trợ AGP 9.x).
2. Chọn **Open** và trỏ tới thư mục gốc của dự án `NhacHan`.
3. Chờ Android Studio đồng bộ Gradle (*Gradle Sync*).
4. Chọn thiết bị thật hoặc máy ảo Android (Android 7.0 / API 24 trở lên) và nhấn **Run** (`Shift + F10`) để build và chạy ứng dụng.

> Dự án không cần `google-services.json`, không cần cấu hình tài khoản hay API key để build và sử dụng.

## Tác giả

- **Họ và tên**: Bùi Hoàng Long
- **MSSV**: K235480106044
- **Lớp**: K59KTP.K01
