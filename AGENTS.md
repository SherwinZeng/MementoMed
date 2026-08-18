# MementoMed 代码规范（强制）

本文件适用于整个 MementoMed 仓库。后续开发、重构、测试和代码审查必须遵守本规范；子目录若存在更具体的 `AGENTS.md`，只能补充本规范，不能降低这里的要求。

## 1. 基本原则

- 修改前必须先运行 `git status`，确认并保护已有修改。
- 修改前必须阅读同模块现有代码，复用已有命名、分层、异常、日志、持久化和测试模式。
- 不删除、不覆盖、不回退用户已有修改；不创建与现有能力重复的第二套架构。
- 优先修复根因，不通过绕过校验、吞掉异常或写死数据掩盖问题。
- 配置、数据库脚本、事件契约和代码必须同步演进，不允许只修改其中一处。
- 源码注释必须说明业务意图、医学语义、边界条件或失败原因，不写重复代码字面的无效注释。

## 2. 技术职责边界

- Java 17 + Spring Boot/Spring Cloud：当前业务服务的数据权威、去重、事务、工作流、权限和对外接口。
- 当前 Go `memento-speech`：固定医学词汇的语音资产 Worker、TTS 厂商调用、OSS 语音资产处理和高并发 I/O。
- 当前 Python AI Runtime：大模型、LangGraph、Agent 和医学 AI 推理能力；它不是未来 AI 对话业务微服务的默认最终边界。
- Flutter：移动端交互；固定词汇音频地址必须从 Java 接口获取，不直接依赖 Go 或数据库。
- Go 不读取 Java 业务数据库、不共享 Java 数据库、不承担业务数据去重。
- Go 当前不暴露业务 HTTP API；仅允许标准库提供内部 `/healthz`、`/readyz` 和未来的 `/metrics`。
- Go 消息驱动 Worker 不使用 Gin。将来出现动态、低延迟 TTS 时，再单独评估内部 gRPC。

### 2.1 未来 AI 对话业务边界

- MementoMed 不只是医学词汇、翻译或发音系统；未来还会建设完整的 AI 对话业务。
- AI 对话必须建设为新的独立微服务和独立限界上下文，不得默认塞入当前 `memento-workflow`、`memento-medical-education` 或 Go `memento-speech`。
- 当前 Java–Go 固定词汇语音链路不是 AI 对话微服务，也不能据此推导未来对话服务的技术栈和通信协议。
- 新服务开始实现前，必须单独确认：服务名称、开发语言、会话数据所有权、上下文模型、流式协议、鉴权、额度、审计、医学安全、Agent Runtime、ASR 和 TTS 边界。
- 新对话微服务可以通过稳定契约调用 Python 推理能力或 Go 语音能力，但不得直接共享它们的内部数据库或领域模型。
- 固定词汇生成继续使用 RabbitMQ 异步工作流；实时 AI 对话不得未经评估就照搬批处理链路，必须根据首字延迟、流式传输、断线恢复和成本结算要求另行设计。
- 在用户明确确认 AI 对话架构前，禁止提前创建对话服务、数据库表、事件契约或同步 RPC 接口。

## 3. 注释与作者规范

### 3.1 注释语言

- 所有新建或修改的生产源码注释统一使用专业、清晰的医学领域英文。
- 医学语音代码优先使用准确术语，例如：`canonical medical term`、`clinical pronunciation`、`speech asset`、`speech synthesis`、`provider-neutral`。
- 未来 AI 对话代码应使用准确术语，例如：`clinical conversation`、`conversation turn`、`clinical context`、`agent execution`、`tool invocation` 和 `safety policy`；不得把所有 AI 对话行为笼统写成 `translation`。
- Java、Go、Python、Dart、SQL、YAML 和 Shell 源码中的注释都不得使用中英混杂表达。
- UI 文案、国际化资源、启动横幅和日志内容不属于源码注释，可按产品要求使用中文。

### 3.2 Java 注释

- 所有新增 Java 生产类型必须有英文类级 Javadoc。
- 作者必须严格写成以下内容，大小写、姓名、空格和邮箱均不得改变：

```java
/**
 * Coordinates pronunciation asset generation for canonical medical terms.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
```

- 作者字段严禁使用以下错误邮箱：

```java
mingmingzeng@zengxiangruiit@gmail.com
```

- 公共 API、领域规则、跨库工作流和非显然算法必须有英文 Javadoc；简单 getter、setter 和一眼可知的测试步骤不强制添加冗余注释。

### 3.3 Go 注释

- Go 注释遵守 GoDoc：包、导出类型、导出函数和关键生命周期必须使用以符号名开头的英文说明。
- 每个新增 Go 生产文件的包说明中保留以下作者行：

```go
// Package speech contains the provider-neutral medical terminology speech asset domain.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package speech
```

- 关键并发、幂等、计费保护、确认/拒绝消息和优雅停机顺序必须解释“为什么”，而不是复述语句。

## 4. 日志规范

- 所有项目自有日志必须保留以下抬头：

```text
【mingmingzeng@zengxiangruiit@gmail.com】
```

- 作者邮箱与日志抬头是两个不同概念，不得互换。
- 日志必须结构化且可追踪。按场景记录：`taskId`、`releaseVersion`、`termId`、`contentHash`、`provider`、`model`、`voice`、`attempt`、`routingKey`、`durationMs` 和最终状态。
- 不得记录 API Key、AccessKey、密码、Token、完整鉴权头或连接串。
- 将来处理用户动态文本时，不得直接记录可能包含隐私或医疗健康信息的原文。
- 异常日志必须包含业务上下文和异常对象，不得只写 `failed`、不得静默吞异常。
- 第三方 SDK 自有日志无法统一抬头时可以保留；项目主动输出的日志必须统一抬头。

## 5. 启动日志规范

- 服务必须在关键依赖初始化成功、Nacos 注册成功并进入就绪状态后打印启动成功横幅。
- 横幅沿用 Memento Med 现有格式，至少包含：应用名、环境、运行时、团队、邮箱、域名、Local/External 地址、Health、Readiness 和 Nacos 地址。
- 启动失败不得打印“启动成功”。
- 停机顺序必须可从日志确认：停止接收新任务、取消就绪、注销 Nacos、关闭监听、结束进程。

## 6. Java DDD 分层

- Java 后端必须严格遵守 DDD 分层：
  - `domain`：聚合、实体、值对象、领域服务、领域事件、仓储端口。
  - `application`：用例编排、事务边界、命令/查询、端口调用。
  - `interfaces`：REST、消息消费者、请求响应 DTO 和协议适配。
  - `infrastructure`：MyBatis、RabbitMQ、Nacos、OSS、第三方 SDK 和端口实现。
- `domain` 不得依赖 Spring、MyBatis、RabbitMQ、OSS 或供应商 SDK。
- Controller 和消息 Listener 不得直接写业务规则或拼装数据库状态。
- Application Service 负责用例编排，但核心状态迁移和业务不变量必须由领域模型表达。
- 跨数据库访问只能由内部 Workflow 服务通过显式命名的数据源完成；不得让 Go 访问数据库，也不得形成隐式共享库。

## 7. Go 分层

- Go 服务采用 DDD + Ports/Adapters：
  - `internal/domain`：医学语音资产不变量和供应商无关模型。
  - `internal/application`：生成用例、幂等判断和生命周期编排。
  - `internal/ports`：消息、TTS、存储、注册中心等接口。
  - `internal/infrastructure`：RabbitMQ、阿里云 CosyVoice、阿里云 OSS、Nacos 和可观测性适配器。
  - `contracts/events`：跨语言、版本化事件契约。
- Domain/Application 不得导入 Nacos、RabbitMQ、OSS 或 TTS SDK。
- 使用 `context` 传播取消和超时；进程生命周期使用 `signal`、`errgroup` 等标准机制。
- 日志使用 `log/slog`；限流使用 `golang.org/x/time/rate`；RabbitMQ 使用官方 `amqp091-go`。
- 禁止为了“看起来可扩展”提前引入框架或没有实际边界意义的抽象。

## 8. 医学词汇与 TTS 不变量

- 音频必须绑定 `edu_medical_term` 的规范词条，不得绑定 `edu_medical_term_context` 科室语境。
- 同一个英文词属于多个科室时只能复用同一份规范音频，不得按科室重复生成。
- TTS 输入使用 `speechText`，不得直接使用 IPA。
- 医学药名、缩写、数字、连字符和斜杠词必须允许通过 `speechText` 修正发音。
- 中文释义、临床描述和科室关系变化不得触发音频重新生成。
- `contentHash` 只能由以下字段按稳定顺序计算：

```text
speechText + provider + model + voice + format + sampleRate
```

- Provider、model、voice、format、sampleRate 和并发/QPS 必须配置化，不得散落硬编码。
- 当前唯一 TTS 供应商为阿里云 CosyVoice，语音资产存储使用阿里云 OSS；不得在未确认新架构前引入其他 TTS 供应商。
- 全量生成前必须先使用阿里云候选模型和音色完成约 200 个高难度医学术语盲测。

## 9. Java、Go 与消息工作流

- 固定词汇音频采用异步消息架构：

```text
Management / Education
  -> Java Workflow validation and deduplication
  -> transactional task and Outbox
  -> RabbitMQ
  -> Go speech asset worker
  -> TTS provider
  -> Alibaba Cloud OSS
  -> success/failure event
  -> Java Inbox idempotent consumer
  -> workflow/read-model persistence
  -> Flutter receives audioUrl from Java
```

- Java 是任务、去重和最终业务状态的数据权威；Go 是可重放、无业务数据库状态的执行 Worker。
- 一个规范词条一条消息，不允许把一万个词条塞进一条消息。
- Java Outbox 可分批投递约 200 条；Go 根据供应商 QPS 限制并发，初始并发可配置为 5。
- 使用 persistent message、quorum queue、manual ack、publisher confirm、TTL retry queue 和 dead-letter queue。
- Java Inbox 和 Go 消费处理都必须幂等；关键幂等键为 `taskId` 与 `contentHash`。
- 消息事件必须版本化、语言无关，禁止直接序列化 Java Entity 或 Go 内部结构体作为跨服务契约。

## 10. 批次发布、补偿与 OSS

- 大批量语音生成必须版本化发布，状态至少包括：

```text
CREATED -> DISPATCHING -> GENERATING -> VERIFYING -> ACTIVATED
```

- 异常状态包括 `PARTIAL_FAILED` 和 `CANCELLED`。
- 新版本全部生成并校验完成前，旧版音频必须继续在线；不得生成一个就覆盖一个。
- OSS 对象键必须确定且可重复计算，例如：

```text
medical-vocabulary/releases/{releaseVersion}/{provider}/{model}/{voice}/{termId}-{contentHash}.mp3
```

- Go 在调用收费 TTS 前必须执行 OSS `HeadObject`。对象已存在时不得重复调用 TTS，只补发成功事件。
- Go 上传 OSS 后、发布完成事件前崩溃时，RabbitMQ 重投必须安全，不能导致重复计费或重复资产。
- 只有业务状态真正落库后才确认消息；可重试失败进入重试队列，不可恢复失败进入死信并发布明确失败原因。

## 11. Nacos 与内部端点

- Go 服务使用能力名 `memento-speech` 注册到 Nacos，语言和运行时放入 metadata，不写入服务名。
- Nacos 服务名、namespace、group、cluster、注册地址和端口必须配置化。
- 本地默认可使用 public namespace、`DEFAULT_GROUP`、`DEFAULT` cluster 和端口 `8300`。
- 注册使用 ephemeral instance；正常停机必须先取消就绪，再主动注销。
- `SPEECH_GO_REGISTER_IP` 必须是 Java Gateway/Workflow 可访问的具体地址，不能发布 `0.0.0.0`。
- `/healthz` 仅表示进程存活；`/readyz` 只有在关键依赖和 Nacos 注册成功后才能返回 `UP`。
- 健康、就绪和指标端点不经过公网网关暴露。

## 12. 配置与安全

- 密钥、AccessKey、Token、密码和生产连接串必须通过环境变量或安全配置中心注入。
- 示例配置只能表达字段结构；生产凭据不得提交到仓库。
- 本地开发默认值不得被误用于生产环境，生产启动必须显式覆盖敏感配置。
- 外部调用必须配置连接超时、请求超时、重试上限和取消机制。
- 重试只用于可恢复错误，并结合退避、抖动、幂等和供应商限流；禁止无限重试。

## 13. 数据库规范

- 表、字段、索引、唯一约束和状态枚举必须体现领域含义，禁止无语义缩写。
- Schema 变更必须同步到 `infra/docker/mysql/schema`，并提供兼容已有数据的迁移策略。
- `taskId`、`contentHash`、release/version 和 Inbox/Outbox 幂等字段必须有数据库唯一约束兜底。
- 查询必须避免 N+1；批量场景使用分页或游标，不一次性加载全部词汇。
- 事务只覆盖本地数据库状态；数据库事务中不得执行 TTS、OSS 或远程网络调用。

## 14. 测试与交付

- 新增领域规则、状态迁移、幂等逻辑、哈希算法、事件映射和失败补偿必须有自动化测试。
- Java 至少执行相关模块测试；Go 至少执行：

```bash
gofmt -w ./cmd ./contracts ./internal
go test ./...
go vet ./...
go build ./cmd/worker
```

- Python 执行对应 `pytest` 和静态检查；Flutter 执行 `flutter analyze` 与相关测试。
- Nacos、RabbitMQ、MySQL、OSS 等集成改动必须在可用环境进行真实联调，不能只以编译通过代替运行验证。
- 完成后必须报告：修改内容、验证命令与结果、未实现边界、配置/迁移要求和工作区中保留的既有修改。

## 15. 禁止事项

- 禁止错误作者邮箱和缺失日志抬头。
- 禁止在源码注释中使用中文或不专业的中英混写。
- 禁止 Go 直连 Java 业务数据库。
- 禁止固定词汇 TTS 使用同步 HTTP、Dubbo 或 gRPC 替代既定 RabbitMQ 工作流。
- 禁止音频绑定科室语境、使用 IPA 直接合成或因中文释义变化重复生成。
- 禁止生成完成一个词条就覆盖当前线上版本。
- 禁止在未执行 `HeadObject` 的情况下对可重放任务再次调用收费 TTS。
- 禁止硬编码供应商模型、音色和生产密钥。
- 禁止为了赶进度跳过幂等、Outbox/Inbox、重试、死信、发布确认或自动化测试。
- 禁止把未来 AI 对话业务直接并入当前 Java Workflow、Education 或 Go Speech 服务；必须先建立并确认新的微服务边界。
