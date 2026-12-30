# はじめに

## 必要なもの
Docker Engine と Docker Compose v2.30 以上。Java、Node、Swift はすべてコンテナ内で動くため、他には不要です。

## 起動
```bash
cp .env.example .env
docker compose up -d --build --wait
```
http://localhost:5173 を開いて登録します。`docker compose down` で停止します。`-v` を付けると**全データが削除**されます。

## 設定（`.env`）
| 変数 | 必須 | 意味 |
|---|:-:|---|
| `DB_PASSWORD` | ✅ | PostgreSQL のパスワード。初回起動前に設定します。後で変える場合は `ALTER USER` が必要です。 |
| `JWT_SECRET` | ✅ | 32 バイト以上の乱数。変更すると既存のアクセストークンは無効になります。 |
| `WEB_PORT` | | Web アプリのホスト側ポート（既定 5173） |
| `COOKIE_SECURE` | | HTTPS 配下では `true` |
| `API_DOCS_ENABLED` | | Swagger UI の有効・無効 |
| `GOOGLE_CLIENT_ID` | | Google ログインを有効化 |
| `MAIL_*` | | SMTP サーバー。既定は同梱の Mailpit |
| `ACCEPT_ANDROID_SDK_LICENSES` | | Docker で Android をビルドする場合は `yes` |

## パスワード再設定メール
既定ではメールは外部に送られません。http://localhost:8025 でコードを確認します。実際に送信するには `MAIL_*` を設定してください（Gmail はアプリパスワードが必要）。

## Google ログイン
1. Google Cloud Console で *Web application* タイプの OAuth クライアントを作成します。
2. *Authorized JavaScript origins* に `http://localhost:5173` を追加します。リダイレクト URI とクライアントシークレットは不要です。
3. クライアント ID を `GOOGLE_CLIENT_ID` に設定し、`docker compose up -d` を実行します。

## 旧バージョンからの移行
データベーススキーマは再設計され、新しいボリューム（`todolist_pgdata`）を使います。旧 PostgreSQL 16 ボリュームのデータは自動では**移行されません**。旧ボリュームはそのまま残ります。

## トラブルシューティング
| 症状 | 対処 |
|---|---|
| `set DB_PASSWORD` エラー | `.env.example` から `.env` を作成 |
| ポートが使用中 | `WEB_PORT` か `MAILPIT_PORT` を変更 |
| API が healthy にならない | `docker compose logs api` |
| `password authentication failed` | ボリュームが別のパスワードで作成されている |
