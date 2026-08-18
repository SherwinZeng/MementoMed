# 参与 MementoMed 开发

感谢参与 MementoMed。所有开发、测试和代码审查必须遵守仓库根目录的 [AGENTS.md](AGENTS.md)。

## 开发流程

1. 从最新 `master` 创建短生命周期分支，例如 `feat/admin-audit-log`、`fix/study-session-completion`。
2. 修改前确认工作区状态并阅读目标模块现有实现。
3. 复用现有 DDD 分层、异常、日志、持久化和测试模式。
4. 完成对应技术栈的本地校验。
5. 使用 Conventional Commits，例如 `feat(workflow): add speech release verification`。
6. 创建 Pull Request，说明业务背景、边界、数据影响、风险和验证结果。

## Pull Request 要求

- 单个 PR 聚焦一个可审查的业务目标。
- 不提交密钥、Token、个人身份信息、生产连接串或生成目录。
- Schema、配置、事件契约和代码必须同步更新。
- 新增领域规则、状态迁移、幂等逻辑和失败补偿必须提供测试。
- 所有 CI 检查通过后才能合并。
- 涉及数据库、RabbitMQ、Nacos 或 OSS 的变更需要说明兼容与回滚方案。

## 分层边界

- Java 使用 `domain / application / interfaces / infrastructure`。
- Go 使用 DDD 与 Ports/Adapters。
- Admin 不访问数据库，只通过内部 Workflow 契约完成管理操作。
- Go 不连接 Java 业务数据库，不承担业务去重。
- AI 对话必须建立独立限界上下文，不得直接塞入现有教育或语音 Worker。

## 提交前检查

请执行 README 中与本次改动相关的全部质量命令。若本地环境无法执行某项校验，需要在 PR 中明确说明原因和替代验证证据。
