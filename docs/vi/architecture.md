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
  users ||--o{ focus_sessions : records
  tasks |o--o{ focus_sessions : times
  tasks ||--o{ comments : has
```

## Tổ chức mã nguồn
- **Backend** chia theo tính năng: `auth`, `user`, `project`, `task`, `focus`, cùng `security` và `common`. Flyway quản lý lược đồ; Hibernate chỉ kiểm tra.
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

## Hệ thống thiết kế: Liquid Glass

- Kính dùng cho lớp chức năng (sidebar, thanh tab, hộp thoại, nút). Dòng công việc dùng chất liệu đục hơn để chữ dễ đọc.
- **Web**: biến thiết kế ở `web/src/styles.css`. Khúc xạ viền (SVG displacement, `web/src/lib/glass.ts`) chỉ chạy trên Chromium; Safari và Firefox hiển thị lớp mờ.
- **iOS**: dùng `glassEffect` của hệ thống trên iOS 26, iOS 18 dùng material thay thế (`App/Glass.swift`).
- **Android**: thư viện Backdrop (`ui/Glass.kt`). Làm mờ cần Android 12, khúc xạ cần Android 13; bản cũ hơn dùng tấm gần như đục.
- **Trợ năng**: web tuân theo giảm trong suốt, tăng tương phản, giảm chuyển động và forced colors; iOS tuân theo Reduce Transparency.
- **Ngôn ngữ**: mọi client tự theo ngôn ngữ của trình duyệt hoặc thiết bị (Anh, Việt, Trung giản thể, Hàn, Nhật), không có thì dùng tiếng Anh; web cho phép chọn tay. Email đặt lại mật khẩu theo `Accept-Language`.
- **Control** (web): dropdown, ô ngày và giờ, bảng màu, hộp thoại, tooltip và ô tìm kiếm dựng trên React Aria Components với giao diện kính; lỗi biểu mẫu hiện ngay dưới ô bằng ngôn ngữ của ứng dụng. Thanh cuộn dùng `scrollbar-color`. Hãy dùng `components/ui` thay cho `<select>`, ô ngày mặc định hay `window.confirm`.
- **Control** (di động): dropdown, lịch, bánh xe chọn giờ và hộp thoại do ứng dụng tự vẽ (`ui/Controls.kt`, `App/Controls.swift`) thay cho thành phần của hệ điều hành; iOS có thêm kiểu công tắc riêng. Ô tìm kiếm, thao tác vuốt và sheet vẫn là của hệ thống.
