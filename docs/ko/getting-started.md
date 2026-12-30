# 시작하기

## 요구 사항
Docker Engine과 Docker Compose v2.30 이상. 그 외에는 필요 없습니다. Java, Node, Swift는 모두 컨테이너에서 실행됩니다.

## 실행
```bash
cp .env.example .env
docker compose up -d --build --wait
```
http://localhost:5173 을 열고 가입하세요. `docker compose down`으로 중지합니다. `-v`를 붙이면 **모든 데이터가 삭제**됩니다.

## 설정 (`.env`)
| 변수 | 필수 | 의미 |
|---|:-:|---|
| `DB_PASSWORD` | ✅ | PostgreSQL 비밀번호. 첫 실행 전에 설정하며 이후 변경은 `ALTER USER`가 필요합니다. |
| `JWT_SECRET` | ✅ | 32바이트 이상의 무작위 값. 바꾸면 기존 액세스 토큰이 무효화됩니다. |
| `WEB_PORT` | | 웹 앱의 호스트 포트(기본 5173) |
| `COOKIE_SECURE` | | HTTPS 뒤에서 `true` |
| `API_DOCS_ENABLED` | | Swagger UI 켜기/끄기 |
| `GOOGLE_CLIENT_ID` | | Google 로그인 활성화 |
| `MAIL_*` | | SMTP 서버. 기본값은 내장 Mailpit |
| `ACCEPT_ANDROID_SDK_LICENSES` | | Docker에서 Android를 빌드하려면 `yes` |

## 비밀번호 재설정 메일
기본 설정에서는 메일이 외부로 나가지 않습니다. http://localhost:8025 에서 코드를 확인하세요. 실제 발송하려면 `MAIL_*`를 설정합니다(Gmail은 앱 비밀번호 필요).

## Google 로그인
1. Google Cloud Console에서 *Web application* 유형의 OAuth 클라이언트를 만듭니다.
2. *Authorized JavaScript origins*에 `http://localhost:5173`을 추가합니다. 리디렉션 URI와 클라이언트 시크릿은 필요 없습니다.
3. 클라이언트 ID를 `GOOGLE_CLIENT_ID`에 넣고 `docker compose up -d`를 실행합니다.

## 이전 버전에서 업그레이드
데이터베이스 스키마가 새로 설계되었고 새 볼륨(`todolist_pgdata`)을 사용합니다. 기존 PostgreSQL 16 볼륨의 데이터는 자동 이전되지 **않으며**, 기존 볼륨은 그대로 남습니다.

## 문제 해결
| 증상 | 해결 |
|---|---|
| `set DB_PASSWORD` 오류 | `.env.example`로 `.env` 생성 |
| 포트 사용 중 | `WEB_PORT` 또는 `MAILPIT_PORT` 변경 |
| API가 healthy가 아님 | `docker compose logs api` |
| `password authentication failed` | 볼륨이 다른 비밀번호로 생성됨 |
