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
1. Trong Google Cloud Console, tạo OAuth client loại *Web application*.
2. Thêm `http://localhost:5173` vào *Authorized JavaScript origins*. Không cần redirect URI hay client secret.
3. Đặt client ID vào `GOOGLE_CLIENT_ID` rồi chạy `docker compose up -d`.

## Nâng cấp từ phiên bản cũ
Lược đồ cơ sở dữ liệu đã được thiết kế lại và chạy trên volume mới (`todolist_pgdata`). Dữ liệu trong volume PostgreSQL 16 cũ **không** tự chuyển sang; volume cũ được giữ nguyên.

## Xử lý sự cố
| Hiện tượng | Cách sửa |
|---|---|
| Lỗi `set DB_PASSWORD` | Tạo `.env` từ `.env.example` |
| Cổng đã bị dùng | Đổi `WEB_PORT` hoặc `MAILPIT_PORT` |
| API không healthy | `docker compose logs api` |
| `password authentication failed` | Volume được tạo với mật khẩu khác |
