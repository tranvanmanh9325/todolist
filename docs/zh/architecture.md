# 架构

```mermaid
flowchart LR
  B[浏览器] --> N[web: nginx + React]
  A[Android] --> N
  I[iOS] --> N
  N -- /api --> S[api: Spring Boot]
  S --> P[(PostgreSQL)]
  S --> M[SMTP / Mailpit]
  S -. 公钥 .-> G[Google]
```

只有 nginx 对外开放。浏览器只访问一个源，因此无需配置 CORS。API 和数据库仅在 Compose 网络内部可达。

## 数据模型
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

## 代码结构
- **后端**按功能分包：`auth`、`user`、`project`、`task`、`focus`，以及 `security` 与 `common`。数据库结构由 Flyway 管理，Hibernate 只做校验。
- **网页端**：`api`（HTTP 客户端与查询 hooks）、`auth`、`features`、`i18n`、`components`。服务器状态由 TanStack Query 管理。
- **Android**：`data`、`domain`、`ui`、`reminders`；单 Activity，ViewModel 中单向状态流。
- **iOS**：`TodoKit`（可移植逻辑，在 Linux 上测试）与 `App`（SwiftUI）。

## 设计决策
| 决策 | 理由 | 代价 |
|---|---|---|
| 使用 Java 25 LTS 而非 27 | 长期支持 | 暂缓最新语言特性 |
| 使用 PostgreSQL 18 而非 19 | Flyway 已验证的最新版本 | 以后再升级 |
| TypeScript 6.0 | typescript-eslint 尚不支持 7 | 类型检查较慢 |
| 截止日期时间不带时区 | “周五 9:00”在任何地方都指当地时间 | 不支持跨时区排程 |
| 视图在客户端筛选 | 切换即时，API 简单 | 超大账户需要分页 |
| 重复任务在完成时生成下一条 | 保留历史，无需调度器 | 每月 31 日的重复会逐渐落到 28 日 |

## 设计系统：Liquid Glass（液态玻璃）

- 玻璃用于功能层（侧边栏、标签栏、对话框、按钮）。任务行使用更不透明的材质，保证文字可读。
- **网页端**：设计变量在 `web/src/styles.css`。边缘折射（SVG 位移，`web/src/lib/glass.ts`）仅在 Chromium 运行；Safari 和 Firefox 显示磨砂模糊。
- **iOS**：iOS 26 使用系统 `glassEffect`，iOS 18 使用材质替代（`App/Glass.swift`）。
- **Android**：使用 Backdrop 库（`ui/Glass.kt`）。模糊需要 Android 12，折射需要 Android 13；更旧版本显示近乎不透明的面板。
- **无障碍**：网页端遵循降低透明度、增强对比度、减少动态效果和强制颜色；iOS 遵循“降低透明度”。
- **语言**：各客户端跟随浏览器或设备语言（英语、越南语、简体中文、韩语、日语），否则使用英语；网页端也可手动选择。重置密码邮件依据 `Accept-Language`。
- **控件**（Web）：下拉菜单、日期和时间字段、色板、对话框、工具提示和搜索框基于 React Aria Components 构建，并采用玻璃样式；表单错误以应用语言显示在字段下方。滚动条使用 `scrollbar-color`。请使用 `components/ui`，不要使用原生 `<select>`、日期输入框或 `window.confirm`。
- **控件**（移动端）：下拉菜单、日历、时间滚轮和对话框由应用自行绘制（`ui/Controls.kt`、`App/Controls.swift`），不使用系统组件；iOS 还有自定义开关样式。搜索、滑动操作和 sheet 仍为系统原生。
