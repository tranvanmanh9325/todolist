# Mobile apps

Both apps talk to the same API through the web gateway.

## Android (`mobile/android`)
Kotlin, Jetpack Compose, minimum Android 8.0 (API 26), target API 37.

Build and test in Docker (set `ACCEPT_ANDROID_SDK_LICENSES=yes` in `.env` after reading the [licence](https://developer.android.com/studio/terms)):
```bash
docker compose --profile android run --rm --build android-build
```
APK: `mobile/android/app/build/outputs/apk/debug/`. An emulator reaches the stack at `http://10.0.2.2:5173` by default. For another server pass `-PapiUrl=https://your.host/` (the trailing slash is required). Release builds require HTTPS and your own signing key.

## iOS (`mobile/ios`)
Swift 6, SwiftUI, iOS 18 or newer.

The core package tests run in Docker:
```bash
docker compose --profile ios run --rm ios-test
```
Apple does not allow building the app outside macOS. On a Mac (or in CI): `brew install xcodegen && xcodegen generate`, open `TodoList.xcodeproj`. The simulator reaches `http://localhost:5173`; set `API_URL` for a device.

## Reminders
Local notifications scheduled from the last task list loaded. Android timing is approximate (WorkManager); iOS keeps the next 64.

## Not yet in the mobile apps
Google sign-in, comments, archive, duplicate, overview, profile editing, project deletion, offline mode.

## Focus timer
Start it on a task (using its duration, else 25 minutes) or from Today (web: Overview); a 5 minute break follows. Ambient sound (rain, brown or white noise) is synthesised on the device. The running timer lives on the device; finished sessions are stored on the server. Android shows a live countdown notification and may deliver the "finished" alert late while dozing; on the web the alert needs the tab to stay open. Sound plays while the app is open.
