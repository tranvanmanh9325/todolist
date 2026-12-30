# 運用

## テスト
```bash
docker compose --profile test run --rm --build backend-test   # 実際の PostgreSQL での結合テスト
docker compose --profile test run --rm --build web-test       # lint、型、単体テスト、ビルド
docker compose --profile ios run --rm ios-test                # Swift コア
docker compose --profile android run --rm --build android-build
docker compose --profile test down                            # テスト DB の停止
```

## CI/CD（`.github`）
| ワークフロー | トリガー | 内容 |
|---|---|---|
| `ci.yml` | pull request、main | バックエンドと Web のテスト、全体のスモークテスト、イメージ検査、Android・iOS ビルド |
| `codeql.yml` | pull request、main、毎週 | 静的解析 |
| `release.yml` | タグ `v*.*.*` | マルチアーキテクチャのイメージを GHCR へ、デバッグ APK 付き GitHub リリース |

## リリース
```bash
git tag v1.0.0
git push origin v1.0.0
```

## 本番デプロイ
DNS を向けて 80・443 を開放したサーバーで、`TAG`、`DOMAIN`、`DB_PASSWORD`、`JWT_SECRET`、`MAIL_HOST`、`MAIL_USERNAME`、`MAIL_PASSWORD`、`MAIL_FROM` を含む `.env` を作成します：
```bash
docker compose -f compose.prod.yaml up -d
```
TLS 証明書は Caddy が取得します。GHCR のパッケージが非公開の場合は先に `docker login ghcr.io` を実行してください。ヘルスチェックは内部の `/actuator/health` とゲートウェイの `/healthz`。

## バックアップと復元
```bash
docker compose -f compose.prod.yaml --profile backup run --rm backup
docker compose -f compose.prod.yaml exec -T db pg_restore -U todolist -d todolist --clean < backups/FILE.dump
```
バックアップはサーバー外に保管し、復元を練習してください。
