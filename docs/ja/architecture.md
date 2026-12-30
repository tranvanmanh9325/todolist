# アーキテクチャ

```mermaid
flowchart LR
  B[ブラウザ] --> N[web: nginx + React]
  A[Android] --> N
  I[iOS] --> N
  N -- /api --> S[api: Spring Boot]
  S --> P[(PostgreSQL)]
  S --> M[SMTP / Mailpit]
  S -. 公開鍵 .-> G[Google]
```

公開されるのは nginx だけです。ブラウザは単一オリジンを使うため CORS 設定はありません。API とデータベースには Compose ネットワーク内からのみ接続できます。

## データモデル
```mermaid
erDiagram
  users ||--o{ projects : owns
  users ||--o{ tasks : owns
  users ||--o{ refresh_tokens : has
  users ||--o| password_resets : has
  projects |o--o{ tasks : groups
  tasks ||--o{ comments : has
```

## コード構成
- **バックエンド**は機能ごとのパッケージ（`auth`、`user`、`project`、`task`）と `security`、`common`。スキーマは Flyway が管理し、Hibernate は検証のみ行います。
- **Web**：`api`（HTTP クライアント、クエリフック）、`auth`、`features`、`i18n`、`components`。サーバー状態は TanStack Query が管理します。
- **Android**：`data`、`domain`、`ui`、`reminders`。単一 Activity、ViewModel の単方向状態。
- **iOS**：`TodoKit`（移植可能なロジック、Linux でテスト）と `App`（SwiftUI）。

## 設計判断
| 判断 | 理由 | トレードオフ |
|---|---|---|
| Java 27 ではなく 25 LTS | 長期サポート | 最新の言語機能は見送り |
| PostgreSQL 19 ではなく 18 | Flyway が検証済みの最新版 | 後で更新 |
| TypeScript 6.0 | typescript-eslint が 7 に未対応 | 型チェックが遅い |
| タイムゾーンなしの期限日時 | 「金曜 9 時」はどこでも現地時刻 | タイムゾーンをまたぐ予定は非対応 |
| 表示の絞り込みはクライアント側 | 即時切り替え、簡潔な API | 大量データにはページングが必要 |
| 繰り返しタスクは完了時に次を作成 | 履歴が残り、スケジューラ不要 | 毎月 31 日の繰り返しは 28 日にずれる |
