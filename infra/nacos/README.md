# Memento Med Nacos Config

目前本地 Java 服务使用下面这些 Nacos 配置：

- Data ID：`memento-gateway.yml`
- Data ID：`memento-identity.yml`
- Data ID：`memento-medical-education.yml`
- Group：`DEFAULT_GROUP`
- Namespace：`public`
- Format：`YAML`

## 发布到本地 Nacos

先启动 Java 依赖容器：

```bash
cd ../docker
docker compose --env-file .env.example up -d
```

再发布配置：

```bash
cd ../nacos
./publish-identity-config.sh
./publish-medical-education-config.sh
```

网关配置发布：

```bash
cd ../nacos
./publish-gateway-config.sh
```

脚本会在首次运行时初始化本地 Nacos 管理员密码，默认账号为 `nacos`，密码为 `mingmingzeng`。这只适合本地开发，生产环境必须替换。
