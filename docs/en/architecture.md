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
  users ||--o{ focus_sessions : records
  tasks |o--o{ focus_sessions : times
  tasks ||--o{ comments : has
```

## Code layout
- **Backend** is packaged by feature: `auth`, `user`, `project`, `task`, `focus`, plus `security` and `common`. Flyway owns the schema; Hibernate only validates it.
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

## Design system: Liquid Glass

- Glass is used for the functional layer (sidebar, tab bar, dialogs, buttons). Task rows use a more opaque material so text stays readable.
- **Web**: tokens in `web/src/styles.css`. Edge refraction (SVG displacement, `web/src/lib/glass.ts`) runs in Chromium only; Safari and Firefox show frosted blur.
- **iOS**: the system `glassEffect` on iOS 26, a material fallback on iOS 18 (`App/Glass.swift`).
- **Android**: the Backdrop library (`ui/Glass.kt`). Blur needs Android 12 and refraction Android 13; older versions get a nearly opaque pane.
- **Accessibility**: web follows reduced transparency, increased contrast, reduced motion and forced colors; iOS follows Reduce Transparency.
- **Languages**: every client follows the browser or device language (English, Vietnamese, Simplified Chinese, Korean, Japanese) and falls back to English; the web also offers a manual choice. The password reset email follows `Accept-Language`.
- **Controls** (web): dropdowns, date and time fields, colour swatches, dialogs, tooltips and search are built on React Aria Components and styled as glass; form errors appear inline in the app's language. Scrollbars use `scrollbar-color`. Use `components/ui` rather than native `<select>`, date inputs or `window.confirm`.
- **Controls** (mobile): dropdowns, calendar, time wheel and dialogs are the app's own (`ui/Controls.kt`, `App/Controls.swift`) instead of the system widgets; iOS also has its own switch style. Search, swipe actions and sheets remain native.
