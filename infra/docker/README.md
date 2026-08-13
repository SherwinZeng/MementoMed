# Memento Med Runtime Containers

Java 服务本地运行依赖：

- MySQL 8.4：医学教育学习服务业务库
- MySQL 8.4：身份认证服务业务库
- Redis 7.4：缓存、会话、学习任务队列预留
- Nacos 3.0.3：Spring Cloud Alibaba 服务发现与配置中心

## 启动

```bash
cd infra/docker
docker compose --env-file .env.example up -d
```

## MySQL SQL 目录规范

- `mysql/schema/memento_medical_education.sql`：医学教育库唯一 schema 文件，只放建库和建表 DDL。
- `mysql/schema/memento_identity.sql`：身份认证库唯一 schema 文件，只放建库和建表 DDL。
- `mysql/data/*.sql`：初始化数据文件，只放可重复导入的 DML。
- Docker 首次初始化 MySQL 时会先执行 schema，再执行 data 中当前挂载的种子数据。

## 身份认证表

`mysql/schema/memento_identity.sql` 当前只包含登录闭环需要的表，不包含 RBAC：

- `identity_user`：Memento Med 本地用户。
- `identity_social_account`：支付宝、微信、Apple、QQ 等第三方账号与本地用户的绑定关系。
- `identity_refresh_token`：服务端刷新令牌记录，用于续期、退出登录、强制下线和多设备管理。

## 医学词汇数据生成规则

`mysql/data/memento_medical_education_medical_terms.sql` 是当前医学英语词汇种子数据。
后续生成或补全数据时必须以这个文件里的人工修订为准，不要覆盖已经人工调整过的中文释义、描述、缩写或音标。

词条 ID 使用前两位控制学科：

- `10`：心血管医学，范围 `100010001` - `100010500`
- `20`：神经医学，范围 `200010001` - `200010500`
- `30`：检验医学，范围 `300010001` - `300010500`
- `40`：医学影像，范围 `400010001` - `400010500`
- `50`：妇产科学，范围 `500010001` - `500010500`

补全音标和缩写使用脚本：

```bash
python3 infra/docker/mysql/tools/enrich_medical_terms.py
```

默认只规范 ID，不调用外部 API。需要补全音标和缩写时，先配置 API key：

```bash
export MW_LEARNERS_API_KEY=your_merriam_webster_learners_key
export UMLS_API_KEY=your_umls_api_key

python3 infra/docker/mysql/tools/enrich_medical_terms.py \
  --enrich-pronunciation \
  --enrich-abbreviation
```

- Merriam-Webster Learner's Dictionary API 用于补全 `pronunciation`，只在拿到 IPA 时写入。
- UMLS REST API 用于尽量补全 `abbreviation`，脚本只在候选值像临床缩写或短写时写入。
- 默认不会覆盖已有 `pronunciation` 和 `abbreviation`。需要覆盖时显式加
  `--overwrite-pronunciation` 或 `--overwrite-abbreviation`。

如果本地已经创建过 `memento-med-mysql-data` volume，MySQL 官方镜像不会重复执行初始化脚本。需要重新按最新 SQL 初始化时，先确认没有重要数据，再执行：

```bash
cd infra/docker
docker compose --env-file .env.example down
docker volume rm memento-med-mysql-data
docker compose --env-file .env.example up -d
```

## 地址

- MySQL：`127.0.0.1:3306`
- Redis：`127.0.0.1:6379`
- Nacos Console：`http://127.0.0.1:8080/index.html`
- Nacos Server：`127.0.0.1:8848`
- Nacos gRPC：`127.0.0.1:9848`

## Java 服务环境变量

```bash
NACOS_SERVER_ADDR=127.0.0.1:8848
NACOS_USERNAME=nacos
NACOS_PASSWORD=mingmingzeng
NACOS_CONFIG_GROUP=DEFAULT_GROUP
NACOS_DISCOVERY_GROUP=DEFAULT_GROUP
MYSQL_HOST=127.0.0.1
MYSQL_PORT=3306
MYSQL_DATABASE=memento_medical_education
IDENTITY_MYSQL_DATABASE=memento_identity
MYSQL_USER=memento_med
MYSQL_PASSWORD=mingmingzeng
REDIS_HOST=127.0.0.1
REDIS_PORT=6379
REDIS_PASSWORD=mingmingzeng
```

## 说明

所有端口默认只绑定 `127.0.0.1`，避免把开发数据库和注册中心暴露到局域网。`.env.example` 中的密码只适合本地开发，生产环境必须替换。

Nacos 使用独立容器内置存储，并通过 Docker volume 持久化 `data` 和 `logs`。如果后续要上生产或需要 Nacos 集群，再改为外部 MySQL 存储并挂载完整 `application.properties`。
