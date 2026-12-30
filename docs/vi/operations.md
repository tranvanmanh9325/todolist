# Vận hành

## Kiểm thử
```bash
docker compose --profile test run --rm --build backend-test   # test tích hợp trên PostgreSQL thật
docker compose --profile test run --rm --build web-test       # lint, kiểu, unit test, build
docker compose --profile ios run --rm ios-test                # phần lõi Swift
docker compose --profile android run --rm --build android-build
docker compose --profile test down                            # dừng cơ sở dữ liệu test
```

## CI/CD (`.github`)
| Workflow | Khi nào | Làm gì |
|---|---|---|
| `ci.yml` | pull request, main | test backend và web, smoke test toàn stack, quét image, build Android, build iOS |
| `codeql.yml` | pull request, main, hằng tuần | phân tích tĩnh |
| `release.yml` | tag `v*.*.*` | đẩy image đa kiến trúc lên GHCR, tạo GitHub release kèm APK debug |

## Phát hành
```bash
git tag v1.0.0
git push origin v1.0.0
```

## Triển khai production
Trên máy chủ đã trỏ DNS, mở cổng 80 và 443, tạo `.env` gồm `TAG`, `DOMAIN`, `DB_PASSWORD`, `JWT_SECRET`, `MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`:
```bash
docker compose -f compose.prod.yaml up -d
```
Caddy tự cấp chứng chỉ TLS. Nếu package trên GHCR ở chế độ riêng tư, chạy `docker login ghcr.io` trước. Health: `/actuator/health` trong mạng nội bộ, `/healthz` ở cổng web.

## Sao lưu và khôi phục
```bash
docker compose -f compose.prod.yaml --profile backup run --rm backup
docker compose -f compose.prod.yaml exec -T db pg_restore -U todolist -d todolist --clean < backups/FILE.dump
```
Chép bản sao lưu ra ngoài máy chủ và tập khôi phục thử.
