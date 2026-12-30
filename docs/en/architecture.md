# Architecture

```mermaid
flowchart LR
  B[Browser] --> N[web: nginx + React]
  A[Android] --> N
  I[iOS] --> N
  N -- /api --> S[api: Spring Boot]
  S --> P[(PostgreSQL)]
  S --> M[SMTP / Mailpit]
  S -. public keys .-> G[Google]
```

Only nginx is published. The browser uses one origin, so there is no CORS configuration. The API and database are reachable only inside the Compose network.

## Data model
```mermaid
erDiagram
  users ||--o{ projects : owns
  users ||--o{ tasks : owns
  users ||--o{ refresh_tokens : has
  users ||--o| password_resets : has
  projects |o--o{ tasks : groups
  tasks ||--o{ comments : has
```

## Code layout
- **Backend** is packaged by feature: `auth`, `user`, `project`, `task`, plus `security` and `common`. Flyway owns the schema; Hibernate only validates it.
- **Web**: `api` (HTTP client, query hooks), `auth`, `features`, `i18n`, `components`. Server state lives in TanStack Query.
- **Android**: `data`, `domain`, `ui`, `reminders`; single activity, unidirectional state in view models.
- **iOS**: `TodoKit` (portable logic, tested on Linux) and `App` (SwiftUI).

## Decisions
| Decision | Reason | Trade-off |
|---|---|---|
| Java 25 LTS, not 27 | Long-term support | Newer language features wait |
| PostgreSQL 18, not 19 | Newest version Flyway has verified | Upgrade later |
| TypeScript 6.0 | typescript-eslint does not support 7 yet | Slower type check |
| Due date and time without time zone | "9:00 on Friday" means local time everywhere | No cross-zone scheduling |
| Views filtered on the client | Instant switching, simple API | Needs pagination for very large accounts |
| Repeating tasks create the next copy on completion | Keeps history; no scheduler | Monthly repeats from the 31st drift to the 28th |
