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
Create the OAuth clients yourself in [Google Cloud Console](https://console.cloud.google.com/auth/clients), all in one project. Client IDs are not secrets; no client secret is used.

1. **Web** (needed for the web app and Android): type *Web application*, with `http://localhost:5173` under *Authorized JavaScript origins*. Put its ID in `GOOGLE_CLIENT_ID`, then run `docker compose up -d`.
2. **Android**: also create a client of type *Android* with package `io.github.tranvanmanh9325.todolist` and the SHA-1 of your signing key. The app keeps using the Web client ID. For the debug key built in Docker:

```bash
docker compose --profile android run --rm android-build keytool -list -v -keystore /android-home/debug.keystore -storepass android
```

   Build the app with `GOOGLE_CLIENT_ID` set (the Docker build reads it from `.env`).
3. **iOS**: create a client of type *iOS* with bundle ID `io.github.tranvanmanh9325.todolist`. Put its ID in `GOOGLE_IOS_CLIENT_ID` for the server and build with `xcodebuild ... GOOGLE_IOS_CLIENT_ID=<id>`. Before publishing to the App Store, guideline 4.8 also requires an equivalent privacy-preserving sign-in such as Sign in with Apple.

## Upgrading from the previous version
The database schema was redesigned and runs in a new volume (`todolist_pgdata`). Data from the old PostgreSQL 16 volume is **not** migrated automatically; the old volume is left untouched.

## Troubleshooting
| Symptom | Fix |
|---|---|
| `set DB_PASSWORD` error | Create `.env` from `.env.example` |
| Port already in use | Change `WEB_PORT` or `MAILPIT_PORT` |
| API not healthy | `docker compose logs api` |
| `password authentication failed` | The volume was created with another password |
