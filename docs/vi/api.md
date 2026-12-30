# API

Đường dẫn gốc `/api/v1`. Dữ liệu vào ra dạng JSON. Tài liệu đầy đủ, luôn cập nhật nằm ở Swagger UI `/api/docs` (OpenAPI tại `/api/openapi`).

## Xác thực
Gửi `Authorization: Bearer <accessToken>` (hiệu lực 15 phút). Refresh token (30 ngày) chỉ **dùng một lần**: mỗi lần làm mới trả về token mới.
- Trình duyệt gửi `X-Client: web` và nhận refresh token qua cookie HttpOnly, SameSite=Strict.
- Ứng dụng di động nhận trong body và gửi `{"refreshToken": "..."}`.

## Endpoint
| Phương thức và đường dẫn | Mục đích |
|---|---|
| `POST /auth/register`, `/auth/login`, `/auth/google` | Mở phiên |
| `POST /auth/refresh`, `/auth/logout` | Gia hạn hoặc kết thúc |
| `POST /auth/password/forgot` → `/verify` → `/reset` | Đặt lại mật khẩu |
| `GET, PATCH, DELETE /me`, `PUT /me/password` | Tài khoản |
| `GET, POST /projects`, `PUT, DELETE /projects/{id}` | Dự án |
| `GET /tasks?archived=false`, `POST /tasks` | Liệt kê và tạo |
| `GET, PUT, DELETE /tasks/{id}` | Một công việc. `PUT` thay toàn bộ trường sửa được |
| `POST /tasks/{id}/complete\|reopen\|archive\|unarchive\|duplicate` | Thao tác |
| `GET, POST /tasks/{id}/comments`, `DELETE .../{commentId}` | Bình luận |
| `GET /focus-sessions?from=yyyy-mm-dd`, `POST /focus-sessions` | Số phút tập trung theo ngày; ghi một phiên |

## Nội dung công việc
```json
{ "title": "Họp đầu ngày", "description": null, "projectId": null, "priority": 2,
  "dueDate": "2027-01-04", "dueTime": "09:00", "durationMinutes": 15,
  "repeatRule": "WEEKDAYS", "reminderMinutes": 10 }
```
`repeatRule`: `NONE DAILY WEEKDAYS WEEKLY MONTHLY YEARLY`. Không có ngày thì giờ, lặp lại và nhắc nhở bị xóa.

## Lỗi
Định dạng problem details (RFC 9457) kèm `code` ổn định:
```json
{ "status": 401, "detail": "Invalid email or password", "code": "BAD_CREDENTIALS" }
```
Mã lỗi: `VALIDATION_FAILED` (kèm `errors`), `BAD_CREDENTIALS`, `SESSION_EXPIRED`, `EMAIL_TAKEN`, `CODE_INVALID`, `RESET_TOKEN_INVALID`, `WRONG_PASSWORD`, `PROJECT_NOT_FOUND`, `NOT_FOUND`, `CONFLICT`, `RATE_LIMITED`, `GOOGLE_DISABLED`, `GOOGLE_TOKEN_INVALID`.
