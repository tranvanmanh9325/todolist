# Ứng dụng di động

Cả hai ứng dụng gọi cùng một API qua cổng web.

## Android (`mobile/android`)
Kotlin, Jetpack Compose, tối thiểu Android 8.0 (API 26), target API 37.

Build và test trong Docker (đặt `ACCEPT_ANDROID_SDK_LICENSES=yes` trong `.env` sau khi đọc [giấy phép](https://developer.android.com/studio/terms)):
```bash
docker compose --profile android run --rm --build android-build
```
APK: `mobile/android/app/build/outputs/apk/debug/`. Máy ảo mặc định truy cập stack qua `http://10.0.2.2:5173`. Máy chủ khác: thêm `-PapiUrl=https://may-chu-cua-ban/` (bắt buộc có dấu `/` cuối). Bản release yêu cầu HTTPS và khóa ký của bạn.

## iOS (`mobile/ios`)
Swift 6, SwiftUI, iOS 18 trở lên.

Test package lõi trong Docker:
```bash
docker compose --profile ios run --rm ios-test
```
Apple không cho build ứng dụng ngoài macOS. Trên Mac (hoặc trong CI): `brew install xcodegen && xcodegen generate`, mở `TodoList.xcodeproj`. Simulator truy cập `http://localhost:5173`; máy thật cần đặt `API_URL`.

## Nhắc nhở
Thông báo cục bộ lên lịch từ danh sách tải gần nhất. Giờ trên Android là xấp xỉ (WorkManager); iOS giữ 64 nhắc nhở gần nhất.

## Chưa có trên di động
Đăng nhập Google, bình luận, lưu trữ, nhân bản, tổng quan, sửa hồ sơ, xóa dự án, chế độ ngoại tuyến.

## Đồng hồ tập trung
Bắt đầu từ một công việc (dùng thời lượng của nó, mặc định 25 phút) hoặc từ màn hình Hôm nay (web: Tổng quan); sau đó là 5 phút nghỉ. Âm thanh nền (mưa, tiếng ồn nâu hoặc trắng) được tạo ngay trên thiết bị. Đồng hồ đang chạy lưu trên thiết bị; phiên đã xong lưu trên máy chủ. Android hiện thông báo đếm ngược và có thể báo "đã xong" trễ khi máy ngủ sâu; trên web cần giữ tab mở để nhận thông báo. Âm thanh phát khi ứng dụng đang mở.
