# モバイルアプリ

両アプリは Web ゲートウェイ経由で同じ API を利用します。

## Android（`mobile/android`）
Kotlin、Jetpack Compose。最小 Android 8.0（API 26）、ターゲット API 37。

Docker でのビルドとテスト（[ライセンス](https://developer.android.com/studio/terms)を読んだ上で `.env` に `ACCEPT_ANDROID_SDK_LICENSES=yes` を設定）：
```bash
docker compose --profile android run --rm --build android-build
```
APK：`mobile/android/app/build/outputs/apk/debug/`。エミュレーターは既定で `http://10.0.2.2:5173` に接続します。別のサーバーは `-PapiUrl=https://your.host/`（末尾の `/` が必須）。リリースビルドには HTTPS と独自の署名鍵が必要です。

## iOS（`mobile/ios`）
Swift 6、SwiftUI、iOS 18 以上。

コアパッケージのテストは Docker で実行します：
```bash
docker compose --profile ios run --rm ios-test
```
Apple は macOS 以外でのアプリビルドを認めていません。Mac（または CI）で `brew install xcodegen && xcodegen generate` を実行し、`TodoList.xcodeproj` を開きます。シミュレーターは `http://localhost:5173` に接続します。実機では `API_URL` を設定してください。

## リマインダー
最後に読み込んだ一覧からローカル通知を予約します。Android の時刻はおおよそ（WorkManager）、iOS は直近 64 件を保持します。

## モバイル未対応の機能
Google ログイン、コメント、アーカイブ、複製、概要、プロフィール編集、プロジェクト削除、オフラインモード。

## 集中タイマー
タスクから開始するか（タスクの所要時間、未設定なら25分）、「今日」画面から開始します（Web は「概要」）。終了後は5分の休憩です。環境音（雨音、ブラウンノイズ、ホワイトノイズ）は端末上で生成します。実行中のタイマーは端末に、完了したセッションはサーバーに保存されます。Android はカウントダウン通知を表示し、端末のスリープ中は完了通知が遅れることがあります。Web では通知を受けるためにタブを開いたままにする必要があります。音はアプリを開いている間に再生されます。
