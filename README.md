# MementoMed

[![Continuous Integration](https://github.com/SherwinZeng/MementoMed/actions/workflows/ci.yml/badge.svg)](https://github.com/SherwinZeng/MementoMed/actions/workflows/ci.yml)
[![CodeQL](https://github.com/SherwinZeng/MementoMed/actions/workflows/codeql.yml/badge.svg)](https://github.com/SherwinZeng/MementoMed/actions/workflows/codeql.yml)

MementoMed 是面向医学生与住院医师的医学学习平台。系统以领域驱动设计为基础，覆盖身份认证、医学词汇、学习计划、记忆调度、管理平台以及版本化医学发音资产生成，并为后续独立 AI 对话服务保留清晰边界。

## 核心架构

```mermaid
flowchart LR
    Mobile["Flutter 移动端"] --> Gateway["Spring Cloud Gateway"]
    AdminWeb["Vue 3 管理端"] --> Gateway
    Gateway --> Identity["Identity 身份服务"]
    Gateway --> Education["Medical Education 教育服务"]
    Gateway --> Admin["Admin 管理接口"]
    Admin -->|"Dubbo Triple"| Workflow["Workflow 内部编排"]
    Workflow -->|"Outbox"| MQ["RabbitMQ"]
    MQ --> Speech["Go Speech Worker"]
    Speech --> CosyVoice["阿里云 CosyVoice"]
    Speech --> OSS["阿里云 OSS"]
    Speech -->|"结果事件"| MQ
    MQ -->|"Inbox"| Workflow
    Identity --> IdentityDB[("memento_identity")]
    Education --> EducationDB[("memento_medical_education")]
    Workflow --> EducationDB
```

固定医学词汇发音采用异步批次发布：Java Workflow 负责去重、事务、任务状态和版本激活；Go Worker 负责高并发 TTS、OSS 幂等上传及结果事件。移动端只从 Java 接口获取当前激活版本的 `audioUrl`，不会在播放时同步调用 TTS。

## 技术栈

| 层级 | 技术 |
|---|---|
| 移动端 | Flutter、Dart |
| 管理端 | Vue 3、TypeScript、Vite、Element Plus、Yarn |
| 业务服务 | Java 17、Spring Boot、Spring Cloud、Dubbo Triple、MyBatis-Plus |
| 语音资产 | Go、RabbitMQ、CosyVoice WebSocket、阿里云 OSS SDK V2 |
| AI 推理预留 | Python、FastAPI、LangGraph |
| 基础设施 | MySQL、Redis、RabbitMQ、Nacos、Docker Compose |

## 仓库结构

```text
apps/
  mobile-flutter/             Flutter 移动端
  admin-web/                  Vue 3 综合管理平台
  h5-vue/                     H5 预留
services/
  backend-springcloud/        Java 业务微服务聚合工程
  speech-go/                  固定医学词汇语音资产 Worker
  ai-fastapi/                 AI Runtime 预留
infra/
  docker/                     本地基础设施与数据库 Schema
  nacos/                      Nacos 配置和发布脚本
docs/architecture/            架构决策与业务说明
```

## Java 服务

| 服务 | 默认端口 | 职责 |
|---|---:|---|
| `memento-gateway` | 10000 | 统一路由、JWT 校验、可信身份头注入 |
| `memento-identity` | 8200 | 登录、Token、用户、设备、头像和身份绑定 |
| `memento-medical-education` | 8201 | 词汇、学习计划、复习会话和记忆算法 |
| `memento-workflow` | 8202 / 50052 | 内部跨库工作流、语音批次、Outbox/Inbox |
| `memento-admin` | 8203 | 管理端 REST 边界，无数据库访问 |
| `memento-speech` | 8300 | Go 内部健康端点和异步语音 Worker |

服务发现、配置管理和 Dubbo 注册均由 Nacos 承担。Go 服务只暴露内部 `/healthz` 与 `/readyz`，不提供公网业务 HTTP API。

## 本地启动

要求：Java 17、Maven 3.9+、Go 1.26.6、Flutter stable、Node.js 22+、Yarn 1.22 和 Docker。

```bash
cd infra/docker
docker compose up -d
```

按需发布 Nacos 配置：

```bash
cd infra/nacos
./publish-gateway-config.sh
./publish-identity-config.sh
./publish-medical-education-config.sh
./publish-workflow-config.sh
./publish-admin-config.sh
```

Java 服务可从 `services/backend-springcloud` 按模块启动。管理端开发服务器：

```bash
cd apps/admin-web
yarn install --frozen-lockfile
yarn dev
```

Go Worker 默认关闭。完成 DashScope 与 OSS 凭据配置后，在 `services/speech-go` 设置 `SPEECH_WORKER_ENABLED=true` 再启动。

## 质量校验

```bash
# Java
cd services/backend-springcloud && mvn clean verify

# Go
cd services/speech-go
gofmt -w ./cmd ./contracts ./internal
go test ./...
go vet ./...
go build ./cmd/worker

# Admin Web
cd apps/admin-web
yarn typecheck && yarn test && yarn build

# Flutter
cd apps/mobile-flutter
flutter analyze && flutter test
```

远端只保留 `master`、`future` 和 `dev`；功能分支仅保存在本地。代码合并并推送到 `dev` 后，GitHub Actions 才会执行仓库内容策略、CI 与 CodeQL。测试必须在本地编写和执行，但测试源码、测试数据及 AI 编程助手配置不得提交到远端。

## 安全与配置

- 生产密码、Token、AccessKey、私钥和连接串必须通过环境变量或安全配置中心注入。
- 禁止提交 `.env`、私钥、真实云凭据和用户隐私数据。
- 示例配置只表达字段结构，本地默认值不得直接用于生产环境。
- 安全问题请通过 GitHub 的私密安全报告渠道提交，详见 [SECURITY.md](SECURITY.md)。

## 参与开发

提交代码前请完整阅读 [CONTRIBUTING.md](CONTRIBUTING.md)。Java 后端必须遵守 DDD 分层；跨服务事件必须版本化；任何新增能力都需要完成本地自动化测试并在 Pull Request 中记录验证结果。

> 当前 AI 对话服务与 H5 客户端仍处于架构预留阶段，不属于已上线能力。
