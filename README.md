<h1 align="center">To-do List</h1>
<p align="center">A self-hosted task manager for web, Android and iOS. Runs entirely on Docker Compose.</p>
<p align="center">
  <a href="docs/en/README.md">English</a> · <a href="docs/vi/README.md">Tiếng Việt</a> · <a href="docs/zh/README.md">中文</a> · <a href="docs/ko/README.md">한국어</a> · <a href="docs/ja/README.md">日本語</a>
</p>

## Quick start

```bash
cp .env.example .env      # then set DB_PASSWORD and JWT_SECRET
docker compose up -d --build --wait
```

| What | Where |
|---|---|
| Web app | http://localhost:5173 |
| API reference (Swagger UI) | http://localhost:5173/api/docs |
| Test mailbox (Mailpit) | http://localhost:8025 |

## Repository

| Path | Contents |
|---|---|
| `backend/` | REST API: Java 25, Spring Boot 4.2, PostgreSQL 18, Flyway |
| `web/` | React 19, TypeScript, Vite 8, served by nginx |
| `mobile/android/` | Kotlin, Jetpack Compose |
| `mobile/ios/` | Swift, SwiftUI |
| `docs/` | Documentation in five languages |
| `.github/` | CI, CodeQL, releases, Dependabot |
