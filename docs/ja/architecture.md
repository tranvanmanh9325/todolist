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
  users ||--o{ focus_sessions : records
  tasks |o--o{ focus_sessions : times
  tasks ||--o{ comments : has
```

## コード構成
- **バックエンド**は機能ごとのパッケージ（`auth`、`user`、`project`、`task`、`focus`）と `security`、`common`。スキーマは Flyway が管理し、Hibernate は検証のみ行います。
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

## デザインシステム：Liquid Glass

- ガラスは機能レイヤー（サイドバー、タブバー、ダイアログ、ボタン）に使います。タスク行は文字が読めるよう、より不透明な素材にします。
- **Web**：デザイントークンは `web/src/styles.css`。縁の屈折（SVG displacement、`web/src/lib/glass.ts`）は Chromium のみで、Safari と Firefox はすりガラス表示です。
- **iOS**：iOS 26 ではシステムの `glassEffect`、iOS 18 では material で代替します（`App/Glass.swift`）。
- **Android**：Backdrop ライブラリ（`ui/Glass.kt`）。ぼかしは Android 12、屈折は Android 13 が必要で、それ以前はほぼ不透明なパネルになります。
- **アクセシビリティ**：Web は透明度の低減、コントラスト増加、視差効果の低減、強制カラーに従い、iOS は「透明度を下げる」に従います。
- **言語**：各クライアントはブラウザや端末の言語（英語・ベトナム語・簡体字中国語・韓国語・日本語）に従い、それ以外は英語になります。Web は手動選択も可能です。パスワード再設定メールは `Accept-Language` に従います。
- **コントロール**（Web）：ドロップダウン、日付・時刻フィールド、カラースウォッチ、ダイアログ、ツールチップ、検索は React Aria Components を土台にガラス調で装飾しています。入力エラーはアプリの言語でフィールドの下に表示し、スクロールバーは `scrollbar-color` を使います。ネイティブの `<select>`、日付入力、`window.confirm` ではなく `components/ui` を使ってください。
- **コントロール**（モバイル）：ドロップダウン、カレンダー、時刻ホイール、ダイアログはシステム部品ではなくアプリ独自の実装です（`ui/Controls.kt`、`App/Controls.swift`）。iOS はスイッチのスタイルも独自です。検索、スワイプ操作、シートはネイティブのままです。
