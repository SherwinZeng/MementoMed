# Memento Med Go 语音服务

`memento-speech` 是 Memento Med 语音资产处理能力的 Go 运行时。

当前已提供：

- RabbitMQ quorum 请求队列、TTL 重试队列、死信队列、手动 ACK 和 publisher confirm；
- 每词一消息的固定并发 Worker，消费端并发与供应商 QPS 分别配置；
- 阿里云 CosyVoice WebSocket 流式合成（仅阿里云供应商）；
- 阿里云 OSS SDK V2 `HeadObject` 查重、禁止覆盖上传和 CRC64 校验；
- 确定性 OSS 对象键、跨 Java/Go `contentHash` 校验和结果事件 ID；
- Nacos 临时实例注册与优雅注销；
- `/healthz` 存活检查和 `/readyz` 就绪检查；
- 基于系统信号的优雅停机；
- 使用 `log/slog` 的结构化日志，并统一保留项目日志抬头；
- DDD 与 Ports/Adapters 的包边界。

服务不暴露业务 HTTP 接口，也不连接 Java 数据库。Java Workflow 负责去重、任务与发布版本，Go 只处理不可变的语音生成快照并通过 RabbitMQ 回传结果。

## 处理流程

```text
Java Workflow Outbox
  -> education.speech.generation-requested.v1
  -> Go 校验事件、contentHash 与 objectKey
  -> OSS HeadObject（命中时直接补发成功事件）
  -> CosyVoice 并发池 + QPS 限流
  -> OSS PutObject（ForbidOverwrite=true）
  -> speech.asset.generated.v1 / speech.asset.generation-failed.v1
  -> Java Workflow Inbox 幂等入库
```

重试消息进入带 TTL 的 quorum retry queue。只有成功/失败事件经 RabbitMQ publisher confirm 后，Go 才 ACK 原始命令。终止失败同时进入 DLQ，便于人工诊断。

## 目录边界

```text
services/speech-go/
├── cmd/worker
├── contracts/events
├── internal/domain/speech
├── internal/application/generate
├── internal/application/lifecycle
├── internal/ports/{messaging,registry,storage,tts}
└── internal/infrastructure
    ├── discovery/nacos
    ├── health
    ├── messaging/rabbitmq
    ├── observability
    ├── storage/oss
    └── tts/aliyun
```

## 本地运行

先启动本地 Nacos 与 RabbitMQ，再在 IDE 或终端中配置 `.env.example`。确认 DashScope 与 OSS 凭据后将 `SPEECH_WORKER_ENABLED` 设为 `true`，然后运行：

```bash
go run ./cmd/worker
```

默认端点：

- 存活检查：`http://127.0.0.1:8300/healthz`
- 就绪检查：`http://127.0.0.1:8300/readyz`
- Nacos 控制台：`http://127.0.0.1:8080/index.html`

注册到 Nacos 的服务身份：

- 服务名：`memento-speech`
- 分组：`DEFAULT_GROUP`
- 集群：`DEFAULT`
- 实例：`127.0.0.1:8300`

当 Gateway 与 Go 服务不在同一个网络命名空间时，必须显式设置 `SPEECH_GO_REGISTER_IP` 为 Gateway 可访问的地址。

Java 默认生成配置为 `cosyvoice-v3-flash + longxiaochun_v3 + mp3 + 24000Hz`。模型、音色、格式和采样率由每条不可变任务携带，Go 不写死业务配置。
