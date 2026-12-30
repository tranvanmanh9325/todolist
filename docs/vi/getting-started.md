# Bắt đầu

## Yêu cầu
Docker Engine với Docker Compose v2.30 trở lên. Không cần gì khác: Java, Node, Swift đều chạy trong container.

## Chạy
```bash
cp .env.example .env
docker compose up -d --build --wait
```
Mở http://localhost:5173 và đăng ký. Dừng bằng `docker compose down`; thêm `-v` sẽ **xóa toàn bộ dữ liệu**.

## Cấu hình (`.env`)
| Biến | Bắt buộc | Ý nghĩa |
|---|:-:|---|
| `DB_PASSWORD` | ✅ | Mật khẩu PostgreSQL. Đặt trước lần chạy đầu; đổi sau phải dùng `ALTER USER`. |
| `JWT_SECRET` | ✅ | Ít nhất 32 byte ngẫu nhiên. Đổi khóa làm access token cũ mất hiệu lực. |
| `WEB_PORT` | | Cổng web trên máy chủ, mặc định 5173 |
| `COOKIE_SECURE` | | `true` khi chạy sau HTTPS |
| `API_DOCS_ENABLED` | | Bật/tắt Swagger UI |
| `GOOGLE_CLIENT_ID` | | Bật đăng nhập Google |
| `MAIL_*` | | Máy chủ SMTP. Mặc định là Mailpit đi kèm. |
| `ACCEPT_ANDROID_SDK_LICENSES` | | `yes` để build Android trong Docker |

## Email đặt lại mật khẩu
Mặc định không email nào ra khỏi máy bạn: đọc mã tại http://localhost:8025. Muốn gửi thật, đặt các biến `MAIL_*` (Gmail cần mật khẩu ứng dụng).

## Đăng nhập Google
Bạn tự tạo các OAuth client trong [Google Cloud Console](https://console.cloud.google.com/auth/clients), cùng một project. Client ID không phải bí mật; không dùng client secret.

1. **Web** (cần cho web và Android): loại *Web application*, thêm `http://localhost:5173` vào *Authorized JavaScript origins*. Điền ID vào `GOOGLE_CLIENT_ID` rồi chạy `docker compose up -d`.
2. **Android**: tạo thêm client loại *Android* với package `io.github.tranvanmanh9325.todolist` và SHA-1 của khoá ký. Ứng dụng vẫn dùng ID của client Web. Với khoá debug tạo trong Docker:

```bash
docker compose --profile android run --rm android-build keytool -list -v -keystore /android-home/debug.keystore -storepass android
```

   Build ứng dụng khi đã đặt `GOOGLE_CLIENT_ID` (bản build Docker đọc từ `.env`).
3. **iOS**: tạo client loại *iOS* với bundle ID `io.github.tranvanmanh9325.todolist`. Điền ID vào `GOOGLE_IOS_CLIENT_ID` cho máy chủ và build bằng `xcodebuild ... GOOGLE_IOS_CLIENT_ID=<id>`. Trước khi đưa lên App Store, guideline 4.8 còn yêu cầu một cách đăng nhập tương đương bảo vệ quyền riêng tư, ví dụ Sign in with Apple.

## Nâng cấp từ phiên bản cũ
Lược đồ cơ sở dữ liệu đã được thiết kế lại và chạy trên volume mới (`todolist_pgdata`). Dữ liệu trong volume PostgreSQL 16 cũ **không** tự chuyển sang; volume cũ được giữ nguyên.

## Xử lý sự cố
| Hiện tượng | Cách sửa |
|---|---|
| Lỗi `set DB_PASSWORD` | Tạo `.env` từ `.env.example` |
| Cổng đã bị dùng | Đổi `WEB_PORT` hoặc `MAILPIT_PORT` |
| API không healthy | `docker compose logs api` |
| `password authentication failed` | Volume được tạo với mật khẩu khác |
