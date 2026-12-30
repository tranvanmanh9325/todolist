# 运维

## 测试
```bash
docker compose --profile test run --rm --build backend-test   # 基于真实 PostgreSQL 的集成测试
docker compose --profile test run --rm --build web-test       # lint、类型、单元测试、构建
docker compose --profile ios run --rm ios-test                # Swift 核心
docker compose --profile android run --rm --build android-build
docker compose --profile test down                            # 停止测试数据库
```

## CI/CD（`.github`）
| 工作流 | 触发 | 内容 |
|---|---|---|
| `ci.yml` | pull request、main | 后端与网页测试、整体冒烟测试、镜像扫描、Android 与 iOS 构建 |
| `codeql.yml` | pull request、main、每周 | 静态分析 |
| `release.yml` | 标签 `v*.*.*` | 多架构镜像推送到 GHCR，创建附带调试 APK 的 GitHub Release |

## 发布
```bash
git tag v1.0.0
git push origin v1.0.0
```

## 生产部署
在已配置 DNS、开放 80 和 443 端口的服务器上创建 `.env`，包含 `TAG`、`DOMAIN`、`DB_PASSWORD`、`JWT_SECRET`、`MAIL_HOST`、`MAIL_USERNAME`、`MAIL_PASSWORD`、`MAIL_FROM`：
```bash
docker compose -f compose.prod.yaml up -d
```
Caddy 自动申请 TLS 证书。如果 GHCR 软件包为私有，请先执行 `docker login ghcr.io`。健康检查：内部网络 `/actuator/health`，网关 `/healthz`。

## 备份与恢复
```bash
docker compose -f compose.prod.yaml --profile backup run --rm backup
docker compose -f compose.prod.yaml exec -T db pg_restore -U todolist -d todolist --clean < backups/FILE.dump
```
请将备份复制到服务器之外，并定期演练恢复。
