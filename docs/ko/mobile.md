# 모바일 앱

두 앱은 웹 게이트웨이를 통해 같은 API를 사용합니다.

## Android (`mobile/android`)
Kotlin, Jetpack Compose. 최소 Android 8.0(API 26), 대상 API 37.

Docker에서 빌드와 테스트([라이선스](https://developer.android.com/studio/terms)를 읽고 `.env`에 `ACCEPT_ANDROID_SDK_LICENSES=yes` 설정):
```bash
docker compose --profile android run --rm --build android-build
```
APK: `mobile/android/app/build/outputs/apk/debug/`. 에뮬레이터는 기본적으로 `http://10.0.2.2:5173`에 접속합니다. 다른 서버는 `-PapiUrl=https://your.host/`(끝의 `/` 필수). 릴리스 빌드는 HTTPS와 직접 만든 서명 키가 필요합니다.

## iOS (`mobile/ios`)
Swift 6, SwiftUI, iOS 18 이상.

코어 패키지 테스트는 Docker에서 실행합니다:
```bash
docker compose --profile ios run --rm ios-test
```
Apple은 macOS 밖에서의 앱 빌드를 허용하지 않습니다. Mac(또는 CI)에서 `brew install xcodegen && xcodegen generate` 후 `TodoList.xcodeproj`를 엽니다. 시뮬레이터는 `http://localhost:5173`에 접속하며 실기기는 `API_URL`을 설정합니다.

## 알림
마지막으로 불러온 목록으로 로컬 알림을 예약합니다. Android 시간은 근사치(WorkManager)이며 iOS는 가장 가까운 64개를 유지합니다.

## 모바일에 아직 없는 기능
Google 로그인, 댓글, 보관, 복제, 개요, 프로필 편집, 프로젝트 삭제, 오프라인 모드.

## 집중 타이머
작업에서 시작하거나(작업의 소요 시간, 없으면 25분) 오늘 화면에서 시작합니다(웹은 개요). 이후 5분 휴식이 이어집니다. 배경음(빗소리, 브라운·백색 소음)은 기기에서 직접 생성합니다. 실행 중인 타이머는 기기에, 완료된 세션은 서버에 저장됩니다. Android는 실시간 카운트다운 알림을 표시하며 절전 중에는 완료 알림이 늦을 수 있습니다. 웹은 탭을 열어 두어야 알림을 받습니다. 소리는 앱이 열려 있을 때 재생됩니다.
