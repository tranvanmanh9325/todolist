# Kiến trúc

```mermaid
flowchart LR
  B[Trình duyệt] --> N[web: nginx + React]
  A[Android] --> N
  I[iOS] --> N
  N -- /api --> S[api: Spring Boot]
  S --> P[(PostgreSQL)]
  S --> M[SMTP / Mailpit]
  S -. khóa công khai .-> G[Google]
```

Chỉ nginx được mở ra ngoài. Trình duyệt dùng một origin duy nhất nên không cần cấu hình CORS. API và cơ sở dữ liệu chỉ truy cập được trong mạng Compose.

## Mô hình dữ liệu
```mermaid
erDiagram
  users ||--o{ projects : owns
  users ||--o{ tasks : owns
  users ||--o{ refresh_tokens : has
  users ||--o| password_resets : has
  projects |o--o{ tasks : groups
  tasks ||--o{ comments : has
```

## Tổ chức mã nguồn
- **Backend** chia theo tính năng: `auth`, `user`, `project`, `task`, cùng `security` và `common`. Flyway quản lý lược đồ; Hibernate chỉ kiểm tra.
- **Web**: `api` (HTTP client, query hooks), `auth`, `features`, `i18n`, `components`. Dữ liệu máy chủ do TanStack Query quản lý.
- **Android**: `data`, `domain`, `ui`, `reminders`; một activity, trạng thái một chiều trong view model.
- **iOS**: `TodoKit` (logic độc lập nền tảng, test trên Linux) và `App` (SwiftUI).

## Quyết định thiết kế
| Quyết định | Lý do | Đánh đổi |
|---|---|---|
| Java 25 LTS, không dùng 27 | Hỗ trợ dài hạn | Chưa có tính năng ngôn ngữ mới nhất |
| PostgreSQL 18, không dùng 19 | Bản mới nhất Flyway đã kiểm chứng | Nâng cấp sau |
| TypeScript 6.0 | typescript-eslint chưa hỗ trợ bản 7 | Kiểm tra kiểu chậm hơn |
| Ngày giờ hạn không kèm múi giờ | "9:00 thứ Sáu" là giờ địa phương ở mọi nơi | Không lên lịch xuyên múi giờ |
| Lọc danh sách ở phía client | Chuyển màn hình tức thì, API đơn giản | Tài khoản rất lớn cần phân trang |
| Công việc lặp tạo bản kế tiếp khi hoàn thành | Giữ lịch sử; không cần bộ lập lịch | Lặp hằng tháng từ ngày 31 sẽ trôi về ngày 28 |
