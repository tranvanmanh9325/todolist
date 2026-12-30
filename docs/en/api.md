# API

Base path `/api/v1`. JSON in and out. The live, complete reference is Swagger UI at `/api/docs` (OpenAPI at `/api/openapi`).

## Authentication
Send `Authorization: Bearer <accessToken>` (valid 15 minutes). A refresh token (30 days) is **single-use**: every refresh returns a new one.
- Browsers send `X-Client: web` and get the refresh token as an HttpOnly, SameSite=Strict cookie.
- Native apps receive it in the body and send `{"refreshToken": "..."}`.

## Endpoints
| Method and path | Purpose |
|---|---|
| `POST /auth/register`, `/auth/login`, `/auth/google` | Start a session |
| `POST /auth/refresh`, `/auth/logout` | Renew or end it |
| `POST /auth/password/forgot` → `/verify` → `/reset` | Reset a password |
| `GET, PATCH, DELETE /me`, `PUT /me/password` | Account |
| `GET, POST /projects`, `PUT, DELETE /projects/{id}` | Projects |
| `GET /tasks?archived=false`, `POST /tasks` | List and create |
| `GET, PUT, DELETE /tasks/{id}` | One task. `PUT` replaces all editable fields |
| `POST /tasks/{id}/complete\|reopen\|archive\|unarchive\|duplicate` | Actions |
| `GET, POST /tasks/{id}/comments`, `DELETE .../{commentId}` | Comments |
| `GET /focus-sessions?from=yyyy-mm-dd`, `POST /focus-sessions` | Focus minutes per day; record a session |

## Task body
```json
{ "title": "Stand-up", "description": null, "projectId": null, "priority": 2,
  "dueDate": "2027-01-04", "dueTime": "09:00", "durationMinutes": 15,
  "repeatRule": "WEEKDAYS", "reminderMinutes": 10 }
```
`repeatRule`: `NONE DAILY WEEKDAYS WEEKLY MONTHLY YEARLY`. Without a date, time, repeat and reminder are cleared.

## Errors
RFC 9457 problem details with a stable `code`:
```json
{ "status": 401, "detail": "Invalid email or password", "code": "BAD_CREDENTIALS" }
```
Codes: `VALIDATION_FAILED` (with `errors`), `BAD_CREDENTIALS`, `SESSION_EXPIRED`, `EMAIL_TAKEN`, `CODE_INVALID`, `RESET_TOKEN_INVALID`, `WRONG_PASSWORD`, `PROJECT_NOT_FOUND`, `NOT_FOUND`, `CONFLICT`, `RATE_LIMITED`, `GOOGLE_DISABLED`, `GOOGLE_TOKEN_INVALID`.
