# Getting started

## Requirements
Docker Engine with Docker Compose v2.30 or newer. Nothing else: Java, Node and Swift all run in containers.

## Run
```bash
cp .env.example .env
docker compose up -d --build --wait
```
Open http://localhost:5173 and register. Stop with `docker compose down`; add `-v` to **erase all data**.

## Configuration (`.env`)
| Variable | Required | Meaning |
|---|:-:|---|
| `DB_PASSWORD` | ✅ | PostgreSQL password. Set before the first start; later changes need `ALTER USER`. |
| `JWT_SECRET` | ✅ | At least 32 random bytes. Changing it invalidates access tokens. |
| `WEB_PORT` | | Host port of the web app, default 5173 |
| `COOKIE_SECURE` | | `true` behind HTTPS |
| `API_DOCS_ENABLED` | | Swagger UI on or off |
| `GOOGLE_CLIENT_ID` | | Enables Google sign-in |
| `MAIL_*` | | SMTP server. The default is the bundled Mailpit. |
| `ACCEPT_ANDROID_SDK_LICENSES` | | `yes` to build Android in Docker |

## Password reset email
By default no email leaves your machine: read the code at http://localhost:8025. For real delivery set the `MAIL_*` variables (Gmail needs an app password).

## Google sign-in
1. In Google Cloud Console create an OAuth client of type *Web application*.
2. Add `http://localhost:5173` to *Authorized JavaScript origins*. No redirect URI and no client secret are needed.
3. Put the client ID in `GOOGLE_CLIENT_ID` and run `docker compose up -d`.

## Upgrading from the previous version
The database schema was redesigned and runs in a new volume (`todolist_pgdata`). Data from the old PostgreSQL 16 volume is **not** migrated automatically; the old volume is left untouched.

## Troubleshooting
| Symptom | Fix |
|---|---|
| `set DB_PASSWORD` error | Create `.env` from `.env.example` |
| Port already in use | Change `WEB_PORT` or `MAILPIT_PORT` |
| API not healthy | `docker compose logs api` |
| `password authentication failed` | The volume was created with another password |
