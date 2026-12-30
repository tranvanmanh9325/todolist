# API

기본 경로는 `/api/v1`이며 JSON을 주고받습니다. 전체 최신 문서는 Swagger UI `/api/docs`(OpenAPI는 `/api/openapi`)에 있습니다.

## 인증
`Authorization: Bearer <accessToken>`을 보냅니다(15분 유효). 리프레시 토큰(30일)은 **일회용**이며 갱신할 때마다 새 토큰이 발급됩니다.
- 브라우저는 `X-Client: web`을 보내고 리프레시 토큰을 HttpOnly, SameSite=Strict 쿠키로 받습니다.
- 네이티브 앱은 본문으로 받고 `{"refreshToken": "..."}`를 보냅니다.

## 엔드포인트
| 메서드와 경로 | 용도 |
|---|---|
| `POST /auth/register`, `/auth/login`, `/auth/google` | 세션 시작 |
| `POST /auth/refresh`, `/auth/logout` | 갱신 또는 종료 |
| `POST /auth/password/forgot` → `/verify` → `/reset` | 비밀번호 재설정 |
| `GET, PATCH, DELETE /me`, `PUT /me/password` | 계정 |
| `GET, POST /projects`, `PUT, DELETE /projects/{id}` | 프로젝트 |
| `GET /tasks?archived=false`, `POST /tasks` | 목록과 생성 |
| `GET, PUT, DELETE /tasks/{id}` | 개별 작업. `PUT`은 편집 가능한 모든 필드를 교체 |
| `POST /tasks/{id}/complete\|reopen\|archive\|unarchive\|duplicate` | 동작 |
| `GET, POST /tasks/{id}/comments`, `DELETE .../{commentId}` | 댓글 |
| `GET /focus-sessions?from=yyyy-mm-dd`, `POST /focus-sessions` | 일별 집중 시간(분); 세션 기록 |

## 작업 본문
```json
{ "title": "스탠드업", "description": null, "projectId": null, "priority": 2,
  "dueDate": "2027-01-04", "dueTime": "09:00", "durationMinutes": 15,
  "repeatRule": "WEEKDAYS", "reminderMinutes": 10 }
```
`repeatRule`: `NONE DAILY WEEKDAYS WEEKLY MONTHLY YEARLY`. 날짜가 없으면 시간, 반복, 알림이 지워집니다.

## 오류
안정적인 `code`가 포함된 RFC 9457 problem details:
```json
{ "status": 401, "detail": "Invalid email or password", "code": "BAD_CREDENTIALS" }
```
코드: `VALIDATION_FAILED`(`errors` 포함), `BAD_CREDENTIALS`, `SESSION_EXPIRED`, `EMAIL_TAKEN`, `CODE_INVALID`, `RESET_TOKEN_INVALID`, `WRONG_PASSWORD`, `PROJECT_NOT_FOUND`, `NOT_FOUND`, `CONFLICT`, `RATE_LIMITED`, `GOOGLE_DISABLED`, `GOOGLE_TOKEN_INVALID`.
