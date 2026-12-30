# 移动应用

两个应用通过网页网关访问同一套 API。

## Android（`mobile/android`）
Kotlin、Jetpack Compose，最低 Android 8.0（API 26），目标 API 37。

在 Docker 中构建和测试（阅读[许可协议](https://developer.android.com/studio/terms)后在 `.env` 中设置 `ACCEPT_ANDROID_SDK_LICENSES=yes`）：
```bash
docker compose --profile android run --rm --build android-build
```
APK 位于 `mobile/android/app/build/outputs/apk/debug/`。模拟器默认通过 `http://10.0.2.2:5173` 访问服务。其他服务器请传入 `-PapiUrl=https://your.host/`（末尾斜杠必需）。正式版要求 HTTPS 和您自己的签名密钥。

## iOS（`mobile/ios`）
Swift 6、SwiftUI，iOS 18 及以上。

核心包测试在 Docker 中运行：
```bash
docker compose --profile ios run --rm ios-test
```
Apple 不允许在 macOS 之外构建应用。在 Mac（或 CI）上执行 `brew install xcodegen && xcodegen generate`，打开 `TodoList.xcodeproj`。模拟器访问 `http://localhost:5173`；真机需设置 `API_URL`。

## 提醒
根据最近一次加载的任务列表安排本地通知。Android 时间为近似值（WorkManager）；iOS 保留最近的 64 条。

## 移动端尚未支持
Google 登录、评论、归档、复制、概览、编辑资料、删除项目、离线模式。
