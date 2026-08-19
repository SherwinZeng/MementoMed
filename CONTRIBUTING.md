# 参与 MementoMed 开发

感谢参与 MementoMed。所有开发、测试和代码审查必须遵守项目代码规范与远端内容策略。

## 开发流程

1. 首次克隆后执行 `git config core.hooksPath .githooks`，启用仓库内容策略钩子。
2. 从最新 `dev` 创建短生命周期本地分支，例如 `feat/admin-audit-log`、`fix/study-session-completion`。
3. 修改前确认工作区状态并阅读目标模块现有实现。
4. 复用现有 DDD 分层、异常、日志、持久化和测试模式。
5. 完成对应技术栈的本地校验。
6. 使用 Conventional Commits，例如 `feat(workflow): add speech release verification`。
7. 创建 Pull Request，说明业务背景、边界、数据影响、风险和验证结果。

## 分支策略

- 远端只保留 `master`、`future` 和 `dev` 三个分支。
- `master` 是稳定主分支，`future` 是测试与预发布分支，`dev` 是开发集成分支。
- `feat/*`、`fix/*`、`chore/*` 等工作分支只能存在于本地，不得推送到远端。
- 本地功能分支完成后先合并到本地 `dev`，再推送 `dev`；只有 `dev` 的 push 会触发 CI 与 CodeQL。
- 通过 `dev` 验证的提交再依次提升到 `future` 和 `master`，不得绕过验证链路。

## Pull Request 要求

- 单个 PR 聚焦一个可审查的业务目标。
- 不提交密钥、Token、个人身份信息、生产连接串或生成目录。
- Schema、配置、事件契约和代码必须同步更新。
- 新增领域规则、状态迁移、幂等逻辑和失败补偿必须在本地编写并执行测试；测试源码和测试数据不得提交到远端。
- 所有 CI 检查通过后才能合并。
- 涉及数据库、RabbitMQ、Nacos 或 OSS 的变更需要说明兼容与回滚方案。

## 远端内容策略

- 禁止提交 Codex、Cursor、Claude、Copilot 等 AI 编程助手的配置、提示词和生成产物。
- 禁止提交新增或修改后的测试源码、测试配置、测试夹具、快照与端到端测试目录。
- 产品 AI 业务源码不属于 AI 编程助手配置，仍按明确的独立限界上下文正常开发。
- 本地测试仍然是交付要求；Pull Request 必须记录执行命令、结果和必要的验证证据。
- 仓库的 pre-commit 与 pre-push 钩子负责本地拦截，GitHub Actions 的 `Repository Policy` 负责远端审计。

## 分层边界

- Java 使用 `domain / application / interfaces / infrastructure`。
- Go 使用 DDD 与 Ports/Adapters。
- Admin 不访问数据库，只通过内部 Workflow 契约完成管理操作。
- Go 不连接 Java 业务数据库，不承担业务去重。
- AI 对话必须建立独立限界上下文，不得直接塞入现有教育或语音 Worker。

## 提交前检查

请执行 README 中与本次改动相关的全部质量命令。若本地环境无法执行某项校验，需要在 PR 中明确说明原因和替代验证证据。
