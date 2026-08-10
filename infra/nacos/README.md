# Memento Med Nacos Config

医学教育学习服务使用下面这个 Nacos 配置：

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
./publish-medical-education-config.sh
```

脚本会在首次运行时初始化本地 Nacos 管理员密码，默认账号为 `nacos`，密码为 `memento_nacos_123`。这只适合本地开发，生产环境必须替换。

