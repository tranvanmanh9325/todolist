# API

基础路径 `/api/v1`，请求与响应均为 JSON。完整的实时文档见 Swagger UI `/api/docs`（OpenAPI 在 `/api/openapi`）。

## 认证
请求头 `Authorization: Bearer <accessToken>`（有效期 15 分钟）。刷新令牌（30 天）**只能使用一次**，每次刷新都返回新的令牌。
- 浏览器发送 `X-Client: web`，刷新令牌以 HttpOnly、SameSite=Strict 的 Cookie 返回。
- 原生应用从响应体获取，并发送 `{"refreshToken": "..."}`。

## 接口
| 方法与路径 | 用途 |
|---|---|
| `POST /auth/register`、`/auth/login`、`/auth/google` | 建立会话 |
| `POST /auth/refresh`、`/auth/logout` | 续期或结束 |
| `POST /auth/password/forgot` → `/verify` → `/reset` | 重置密码 |
| `GET, PATCH, DELETE /me`、`PUT /me/password` | 账户 |
| `GET, POST /projects`、`PUT, DELETE /projects/{id}` | 项目 |
| `GET /tasks?archived=false`、`POST /tasks` | 列表与创建 |
| `GET, PUT, DELETE /tasks/{id}` | 单个任务；`PUT` 替换全部可编辑字段 |
| `POST /tasks/{id}/complete\|reopen\|archive\|unarchive\|duplicate` | 操作 |
| `GET, POST /tasks/{id}/comments`、`DELETE .../{commentId}` | 评论 |
| `GET /focus-sessions?from=yyyy-mm-dd`、`POST /focus-sessions` | 按天统计专注分钟数；记录一个时段 |

## 任务请求体
```json
{ "title": "站会", "description": null, "projectId": null, "priority": 2,
  "dueDate": "2027-01-04", "dueTime": "09:00", "durationMinutes": 15,
  "repeatRule": "WEEKDAYS", "reminderMinutes": 10 }
```
`repeatRule`：`NONE DAILY WEEKDAYS WEEKLY MONTHLY YEARLY`。没有日期时，时间、重复和提醒会被清除。

## 错误
采用 RFC 9457 problem details，并带稳定的 `code`：
```json
{ "status": 401, "detail": "Invalid email or password", "code": "BAD_CREDENTIALS" }
```
错误码：`VALIDATION_FAILED`（附 `errors`）、`BAD_CREDENTIALS`、`SESSION_EXPIRED`、`EMAIL_TAKEN`、`CODE_INVALID`、`RESET_TOKEN_INVALID`、`WRONG_PASSWORD`、`PROJECT_NOT_FOUND`、`NOT_FOUND`、`CONFLICT`、`RATE_LIMITED`、`GOOGLE_DISABLED`、`GOOGLE_TOKEN_INVALID`。
