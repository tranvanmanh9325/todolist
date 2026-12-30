# 快速开始

## 环境要求
Docker Engine 与 Docker Compose v2.30 及以上。无需其他工具：Java、Node、Swift 都在容器中运行。

## 运行
```bash
cp .env.example .env
docker compose up -d --build --wait
```
打开 http://localhost:5173 注册账户。用 `docker compose down` 停止；加上 `-v` 会**清除全部数据**。

## 配置（`.env`）
| 变量 | 必填 | 含义 |
|---|:-:|---|
| `DB_PASSWORD` | ✅ | PostgreSQL 密码。首次启动前设置；之后修改需执行 `ALTER USER`。 |
| `JWT_SECRET` | ✅ | 至少 32 字节随机值。修改后现有访问令牌失效。 |
| `WEB_PORT` | | 网页应用的主机端口，默认 5173 |
| `COOKIE_SECURE` | | 在 HTTPS 之后运行时设为 `true` |
| `API_DOCS_ENABLED` | | 开关 Swagger UI |
| `GOOGLE_CLIENT_ID` | | 启用 Google 登录 |
| `MAIL_*` | | SMTP 服务器，默认使用内置的 Mailpit |
| `ACCEPT_ANDROID_SDK_LICENSES` | | 设为 `yes` 以在 Docker 中构建 Android |

## 重置密码邮件
默认情况下邮件不会发出本机：在 http://localhost:8025 查看验证码。如需真实发送，请设置 `MAIL_*` 变量（Gmail 需使用应用专用密码）。

## Google 登录
1. 在 Google Cloud Console 创建类型为 *Web application* 的 OAuth 客户端。
2. 将 `http://localhost:5173` 加入 *Authorized JavaScript origins*。无需重定向 URI 和客户端密钥。
3. 把客户端 ID 填入 `GOOGLE_CLIENT_ID`，执行 `docker compose up -d`。

## 从旧版本升级
数据库结构已重新设计，并使用新数据卷（`todolist_pgdata`）。旧 PostgreSQL 16 数据卷中的数据**不会**自动迁移；旧卷保持原样。

## 故障排查
| 现象 | 处理 |
|---|---|
| 提示 `set DB_PASSWORD` | 由 `.env.example` 创建 `.env` |
| 端口被占用 | 修改 `WEB_PORT` 或 `MAILPIT_PORT` |
| API 未就绪 | `docker compose logs api` |
| `password authentication failed` | 数据卷是用其他密码创建的 |
