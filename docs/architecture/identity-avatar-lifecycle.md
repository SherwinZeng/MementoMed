# Identity Avatar Lifecycle

## 1. Objective

Memento Med treats an uploaded avatar as a managed identity asset rather than a plain URL. The implementation guarantees that a newly uploaded avatar can become visible immediately while replacement and failure cleanup remain reliable, observable, and idempotent.

The design uses:

- a domain state machine for avatar lifecycle rules;
- a local database transaction for user, avatar, audit, and Outbox changes;
- RabbitMQ for asynchronous cleanup;
- publisher confirms before an Outbox event is considered published;
- an Inbox table for idempotent consumption;
- delayed retry and a dead-letter queue for operational recovery.

## 2. Module Responsibilities

| Module | Responsibility |
| --- | --- |
| `memento-event` | Provider-neutral domain event envelope shared by backend services |
| `memento-identity` domain | Avatar states and legal transitions |
| `memento-identity` application | Upload orchestration and transactional lifecycle use cases |
| `memento-identity` infrastructure | MySQL repositories, Aliyun OSS, RabbitMQ publication and consumption |
| MySQL | Avatar truth, transition audit, Outbox, and Inbox |
| RabbitMQ | Reliable asynchronous delivery, delayed retry, and dead-letter storage |
| Aliyun OSS | Avatar binary storage only; it is not the lifecycle source of truth |

`memento-event` deliberately contains no RabbitMQ type. Domain and application code therefore do not depend on one message broker.

## 3. Avatar State Machine

```mermaid
stateDiagram-v2
    [*] --> PENDING_UPLOAD: upload requested
    PENDING_UPLOAD --> ACTIVE: OSS upload confirmed
    PENDING_UPLOAD --> UPLOAD_FAILED: OSS upload failed
    ACTIVE --> RETIREMENT_PENDING: newer avatar activated
    UPLOAD_FAILED --> RETIRED: cleanup confirmed
    RETIREMENT_PENDING --> RETIRED: cleanup confirmed
    UPLOAD_FAILED --> RETIREMENT_FAILED: retries exhausted
    RETIREMENT_PENDING --> RETIREMENT_FAILED: retries exhausted
```

Only the aggregate can perform these transitions. Persistence adapters cannot invent lifecycle changes. A unique database marker also enforces at most one `ACTIVE` avatar per user.

## 4. Successful Replacement Flow

```mermaid
sequenceDiagram
    participant App as Mobile App
    participant API as Identity API
    participant DB as MySQL
    participant OSS as Aliyun OSS
    participant Pub as Outbox Publisher
    participant MQ as RabbitMQ
    participant Con as Retirement Consumer

    App->>API: upload avatar
    API->>DB: create PENDING_UPLOAD and audit row
    API->>OSS: upload deterministic object key
    OSS-->>API: public URL
    API->>DB: activate new avatar, mark old RETIREMENT_PENDING, append Outbox event
    API-->>App: new avatar URL
    Pub->>DB: atomically claim pending Outbox row
    Pub->>MQ: publish persistent event
    MQ-->>Pub: publisher confirm
    Pub->>DB: mark Outbox PUBLISHED
    MQ->>Con: retirement event
    Con->>DB: atomically register Inbox delivery
    Con->>DB: load managed object key from avatar record
    Con->>OSS: idempotent delete
    Con->>DB: mark avatar RETIRED, append audit, mark Inbox PROCESSED
    Con-->>MQ: ACK
```

The consumer never trusts an object key from the message payload. It uses the asset identifier to load the identity-owned object key from MySQL before deleting anything.

## 5. Failure and Retry Flow

### Upload failure

If OSS fails after the pending record is created, the avatar becomes `UPLOAD_FAILED`. A cleanup event is written to the same transaction as that transition. Deletion is idempotent, so cleanup is safe even when OSS never persisted the object.

### Interrupted upload recovery

A scheduled recovery job scans `PENDING_UPLOAD` assets whose processing lease has expired. It moves each stale asset to `UPLOAD_FAILED` through the same application service and appends the normal cleanup Outbox event. This closes the crash window between creating the pending database record, uploading to OSS, and activating the avatar.

### Outbox publication failure

The event remains in MySQL. The publisher uses an atomic claim, waits for RabbitMQ publisher confirmation, and applies bounded exponential backoff. A stale `PUBLISHING` claim becomes eligible again after the configured claim timeout.

### Consumer failure

The consumer publishes the event to a retry exchange and waits for broker confirmation before acknowledging the original delivery. The retry queue applies a TTL and routes the event back to the domain exchange. After the configured attempt limit, the event is copied to the dead-letter queue and the asset becomes `RETIREMENT_FAILED`.

### Duplicate delivery

`identity_inbox_message.event_id` is unique. The first delivery is created with an atomic `INSERT IGNORE`; terminal or concurrently processing duplicates are acknowledged without repeating OSS deletion or state changes. A `RETRY_PENDING` delivery can be resumed, while a crashed `PROCESSING` delivery becomes claimable only after its configurable processing lease expires.

## 6. Persistent Data

| Table | Purpose |
| --- | --- |
| `identity_avatar_asset` | Avatar aggregate state and identity-owned OSS metadata |
| `identity_outbox_event` | Events committed with domain state before broker publication |
| `identity_inbox_message` | Consumer idempotency and retry attempts |
| `identity_state_transition_log` | Immutable lifecycle audit trail |

All identity tables remain in the single `memento_identity.sql` schema file required by the repository convention.

## 7. RabbitMQ Topology

| Type | Name | Purpose |
| --- | --- | --- |
| Topic exchange | `memento.domain.events` | Versioned domain events |
| Quorum queue | `memento.identity.avatar-retirement` | Avatar retirement work |
| Direct exchange | `memento.identity.retry` | Failed delivery routing |
| TTL quorum queue | `memento.identity.avatar-retirement.retry` | Delayed retry |
| Direct exchange | `memento.identity.dead-letter` | Terminal failure routing |
| Quorum queue | `memento.identity.avatar-retirement.dead` | Manual diagnosis and replay source |

The management console is exposed locally at `http://127.0.0.1:15672`. Credentials must come from the deployment environment or a protected configuration center and must never be recorded in this document.

## 8. Configuration and Operations

1. Start `mysql`, `redis`, `nacos`, and `rabbitmq` with the repository Docker Compose file.
2. Apply `infra/docker/mysql/schema/memento_identity.sql` to existing volumes because Docker initialization scripts run only when a MySQL volume is first created.
3. Publish `infra/nacos/configs/memento-identity.yml` to the identity service Data ID, or provide equivalent environment variables.
4. Restart `memento-identity` so Spring declares the durable RabbitMQ topology.
5. Monitor Outbox rows in `FAILED`, Inbox rows in `DEAD`, avatar rows in `RETIREMENT_FAILED`, and the dead-letter queue depth.

## 9. Consistency Boundary

The design provides at-least-once message delivery with idempotent business effects. It does not use a distributed transaction across MySQL, RabbitMQ, and OSS. Instead, MySQL is the lifecycle source of truth, Outbox closes the database-to-broker gap, Inbox closes duplicate delivery, and idempotent OSS deletion closes external side-effect retries.

Existing legacy avatar URLs without an `identity_avatar_asset` row are intentionally not deleted. This prevents the service from deleting an object it cannot prove it owns. A separate verified migration can adopt those assets later.

For future long-running workflows across identity, notification, learning, and billing, introduce a dedicated internal workflow module or service. Keep short aggregate transitions, including this avatar lifecycle, inside their owning bounded context.
