# 운영

## 테스트
```bash
docker compose --profile test run --rm --build backend-test   # 실제 PostgreSQL 통합 테스트
docker compose --profile test run --rm --build web-test       # lint, 타입, 단위 테스트, 빌드
docker compose --profile ios run --rm ios-test                # Swift 코어
docker compose --profile android run --rm --build android-build
docker compose --profile test down                            # 테스트 DB 중지
```

## CI/CD (`.github`)
| 워크플로 | 트리거 | 내용 |
|---|---|---|
| `ci.yml` | pull request, main | 백엔드·웹 테스트, 스택 스모크 테스트, 이미지 스캔, Android·iOS 빌드 |
| `codeql.yml` | pull request, main, 매주 | 정적 분석 |
| `release.yml` | 태그 `v*.*.*` | 멀티 아키텍처 이미지를 GHCR에 푸시, 디버그 APK가 첨부된 GitHub 릴리스 |

## 릴리스
```bash
git tag v1.0.0
git push origin v1.0.0
```

## 프로덕션 배포
DNS가 연결되고 80·443 포트가 열린 서버에서 `TAG`, `DOMAIN`, `DB_PASSWORD`, `JWT_SECRET`, `MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`을 담은 `.env`를 만듭니다:
```bash
docker compose -f compose.prod.yaml up -d
```
TLS 인증서는 Caddy가 발급받습니다. GHCR 패키지가 비공개라면 먼저 `docker login ghcr.io`를 실행하세요. 상태 확인: 내부 네트워크 `/actuator/health`, 게이트웨이 `/healthz`.

## 백업과 복원
```bash
docker compose -f compose.prod.yaml --profile backup run --rm backup
docker compose -f compose.prod.yaml exec -T db pg_restore -U todolist -d todolist --clean < backups/FILE.dump
```
백업은 서버 밖에 보관하고 복원을 연습하세요.
