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
[Google Cloud Console](https://console.cloud.google.com/auth/clients) で OAuth クライアントをご自身で作成します（すべて同じプロジェクト）。クライアント ID は秘密情報ではなく、クライアントシークレットは使いません。

1. **Web**（Web と Android に必要）：種類は *Web application*、*Authorized JavaScript origins* に `http://localhost:5173` を追加します。ID を `GOOGLE_CLIENT_ID` に設定し、`docker compose up -d` を実行します。
2. **Android**：パッケージ名 `io.github.tranvanmanh9325.todolist` と署名鍵の SHA-1 で *Android* 種類のクライアントも作成します。アプリは引き続き Web クライアント ID を使います。Docker で作られるデバッグ鍵は次で確認できます：

```bash
docker compose --profile android run --rm android-build keytool -list -v -keystore /android-home/debug.keystore -storepass android
```

   `GOOGLE_CLIENT_ID` を設定した状態でアプリをビルドします（Docker ビルドは `.env` から読み込みます）。
3. **iOS**：バンドル ID `io.github.tranvanmanh9325.todolist` で *iOS* 種類のクライアントを作成します。サーバー側は `GOOGLE_IOS_CLIENT_ID` に設定し、`xcodebuild ... GOOGLE_IOS_CLIENT_ID=<id>` でビルドします。App Store で公開する前に、ガイドライン 4.8 により Sign in with Apple のようなプライバシーに配慮したログインも必要です。

## 旧バージョンからの移行
データベーススキーマは再設計され、新しいボリューム（`todolist_pgdata`）を使います。旧 PostgreSQL 16 ボリュームのデータは自動では**移行されません**。旧ボリュームはそのまま残ります。

## トラブルシューティング
| 症状 | 対処 |
|---|---|
| `set DB_PASSWORD` エラー | `.env.example` から `.env` を作成 |
| ポートが使用中 | `WEB_PORT` か `MAILPIT_PORT` を変更 |
| API が healthy にならない | `docker compose logs api` |
| `password authentication failed` | ボリュームが別のパスワードで作成されている |
