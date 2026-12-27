# 食材配送进销存系统（RuoYi + uni-app 二次开发）

基于 RuoYi-Vue 3.9.3（Java 17 / Spring Boot 4 / MyBatis / Spring Security）+ RuoYi-Vue3 PC 端 + uni-app 小程序端的食材配送进销存系统。

## 目录

| 目录 | 内容 |
|---|---|
| `ruoyi-fresh/` | 后端（RuoYi 多模块），业务模块 `ruoyi-biz`，SQL 脚本在 `sql/` |
| `ruoyi-ui3/` | PC 前端（RuoYi-Vue3 + Vite），业务页面 `src/views/biz/`，接口 `src/api/biz/` |
| `ruoyi-mini/` | uni-app 小程序，`src/pages/{customer,staff}/`，接口 `src/api/` |
| `docs/` | 部署手册、操作手册、接口文档说明、测试用例与验收记录、移交清单、运维确认 |
| `docs/demo/` | 产品功能演示视频（10:34，57 帧全页面讲解）、可交互浏览页、讲解词与复现脚本 |
| `dev-env.sh` | 本机 dev 环境一键脚本 |

## 快速开始

```bash
zsh dev-env.sh deps
zsh dev-env.sh build
zsh dev-env.sh backend
zsh dev-env.sh check
```

详见 `docs/部署手册.md`。产品功能演示见 `docs/demo/产品功能演示.mp4`（或打开 `docs/demo/产品功能演示.html` 逐页浏览）。接口文档：`http://localhost:8080/swagger-ui/index.html`。

## 技术红线

- 统一 MyBatis + Spring Security，不使用 MyBatis-Plus、不混用 Sa-Token。
- 库存改动只经 `InventoryService.change()` 唯一入口（行锁 + 乐观锁 + append-only 流水）。
- 写接口幂等：`@Idempotent` + `biz_idempotent.request_no` 唯一索引。
- 双接口分组 `/api/pc/**` 与 `/api/mini/**`；客户 token 最小权限隔离。
