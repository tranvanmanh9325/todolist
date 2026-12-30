# 아키텍처

```mermaid
flowchart LR
  B[브라우저] --> N[web: nginx + React]
  A[Android] --> N
  I[iOS] --> N
  N -- /api --> S[api: Spring Boot]
  S --> P[(PostgreSQL)]
  S --> M[SMTP / Mailpit]
  S -. 공개 키 .-> G[Google]
```

외부에 공개되는 것은 nginx뿐입니다. 브라우저는 단일 origin을 사용하므로 CORS 설정이 없습니다. API와 데이터베이스는 Compose 네트워크 안에서만 접근할 수 있습니다.

## 데이터 모델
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

## 코드 구조
- **백엔드**는 기능별 패키지(`auth`, `user`, `project`, `task`, `focus`)와 `security`, `common`으로 구성됩니다. 스키마는 Flyway가 관리하고 Hibernate는 검증만 합니다.
- **웹**: `api`(HTTP 클라이언트, 쿼리 훅), `auth`, `features`, `i18n`, `components`. 서버 상태는 TanStack Query가 관리합니다.
- **Android**: `data`, `domain`, `ui`, `reminders`. 단일 Activity, ViewModel의 단방향 상태.
- **iOS**: `TodoKit`(플랫폼 독립 로직, Linux에서 테스트)과 `App`(SwiftUI).

## 설계 결정
| 결정 | 이유 | 대가 |
|---|---|---|
| Java 27이 아닌 25 LTS | 장기 지원 | 최신 언어 기능 보류 |
| PostgreSQL 19가 아닌 18 | Flyway가 검증한 최신 버전 | 추후 업그레이드 |
| TypeScript 6.0 | typescript-eslint가 7 미지원 | 타입 검사가 느림 |
| 시간대 없는 마감 일시 | "금요일 9시"는 어디서나 현지 시간 | 시간대 간 일정 미지원 |
| 클라이언트에서 뷰 필터링 | 즉시 전환, 단순한 API | 대량 데이터에는 페이지네이션 필요 |
| 반복 작업은 완료 시 다음 항목 생성 | 이력 보존, 스케줄러 불필요 | 매월 31일 반복은 28일로 밀림 |

## 디자인 시스템: Liquid Glass

- 유리 효과는 기능 계층(사이드바, 탭 바, 대화상자, 버튼)에 씁니다. 작업 행은 글자가 잘 읽히도록 더 불투명한 재질을 씁니다.
- **웹**: 디자인 토큰은 `web/src/styles.css`에 있습니다. 가장자리 굴절(SVG displacement, `web/src/lib/glass.ts`)은 Chromium에서만 동작하며 Safari와 Firefox는 블러만 표시합니다.
- **iOS**: iOS 26은 시스템 `glassEffect`, iOS 18은 material 대체 표현을 사용합니다(`App/Glass.swift`).
- **Android**: Backdrop 라이브러리(`ui/Glass.kt`). 블러는 Android 12, 굴절은 Android 13이 필요하며 이전 버전은 거의 불투명한 패널을 표시합니다.
- **접근성**: 웹은 투명도 감소, 대비 증가, 동작 줄이기, 강제 색상을 따르고 iOS는 투명도 줄이기를 따릅니다.
- **언어**: 모든 클라이언트가 브라우저나 기기 언어(영어, 베트남어, 중국어 간체, 한국어, 일본어)를 따르며 없으면 영어를 씁니다. 웹은 직접 선택도 가능합니다. 비밀번호 재설정 메일은 `Accept-Language`를 따릅니다.
- **컨트롤**(웹): 드롭다운, 날짜·시간 필드, 색상 견본, 대화상자, 툴팁, 검색은 React Aria Components 기반에 유리 스타일을 입혔습니다. 양식 오류는 앱 언어로 필드 아래에 표시되고, 스크롤바는 `scrollbar-color`를 사용합니다. 기본 `<select>`, 날짜 입력, `window.confirm` 대신 `components/ui`를 사용하세요.
- **컨트롤**(모바일): 드롭다운, 달력, 시간 휠, 대화상자는 시스템 위젯 대신 앱에서 직접 그립니다(`ui/Controls.kt`, `App/Controls.swift`). iOS는 스위치 스타일도 자체 제작입니다. 검색, 스와이프 동작, 시트는 네이티브를 유지합니다.
