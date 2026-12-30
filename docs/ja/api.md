# API

ベースパスは `/api/v1`、入出力は JSON です。最新の完全なリファレンスは Swagger UI `/api/docs`（OpenAPI は `/api/openapi`）にあります。

## 認証
`Authorization: Bearer <accessToken>` を送ります（有効期間 15 分）。リフレッシュトークン（30 日）は**一度だけ**使え、更新のたびに新しいものが返ります。
- ブラウザは `X-Client: web` を送り、リフレッシュトークンを HttpOnly・SameSite=Strict の Cookie で受け取ります。
- ネイティブアプリは本文で受け取り、`{"refreshToken": "..."}` を送ります。

## エンドポイント
| メソッドとパス | 用途 |
|---|---|
| `POST /auth/register`、`/auth/login`、`/auth/google` | セッション開始 |
| `POST /auth/refresh`、`/auth/logout` | 更新・終了 |
| `POST /auth/password/forgot` → `/verify` → `/reset` | パスワード再設定 |
| `GET, PATCH, DELETE /me`、`PUT /me/password` | アカウント |
| `GET, POST /projects`、`PUT, DELETE /projects/{id}` | プロジェクト |
| `GET /tasks?archived=false`、`POST /tasks` | 一覧と作成 |
| `GET, PUT, DELETE /tasks/{id}` | 個別タスク。`PUT` は編集可能な全項目を置き換え |
| `POST /tasks/{id}/complete\|reopen\|archive\|unarchive\|duplicate` | 操作 |
| `GET, POST /tasks/{id}/comments`、`DELETE .../{commentId}` | コメント |
| `GET /focus-sessions?from=yyyy-mm-dd`、`POST /focus-sessions` | 日ごとの集中時間（分）、セッションの記録 |

## タスクの本文
```json
{ "title": "朝会", "description": null, "projectId": null, "priority": 2,
  "dueDate": "2027-01-04", "dueTime": "09:00", "durationMinutes": 15,
  "repeatRule": "WEEKDAYS", "reminderMinutes": 10 }
```
`repeatRule`：`NONE DAILY WEEKDAYS WEEKLY MONTHLY YEARLY`。日付がない場合、時刻・繰り返し・リマインダーは消去されます。

## エラー
安定した `code` を持つ RFC 9457 problem details：
```json
{ "status": 401, "detail": "Invalid email or password", "code": "BAD_CREDENTIALS" }
```
コード：`VALIDATION_FAILED`（`errors` 付き）、`BAD_CREDENTIALS`、`SESSION_EXPIRED`、`EMAIL_TAKEN`、`CODE_INVALID`、`RESET_TOKEN_INVALID`、`WRONG_PASSWORD`、`PROJECT_NOT_FOUND`、`NOT_FOUND`、`CONFLICT`、`RATE_LIMITED`、`GOOGLE_DISABLED`、`GOOGLE_TOKEN_INVALID`。
