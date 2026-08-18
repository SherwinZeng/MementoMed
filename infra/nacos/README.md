# Memento Med Nacos Config

目前本地 Java 服务使用下面这些 Nacos 配置：

- Data ID：`memento-gateway.yml`
- Data ID：`memento-identity.yml`
- Data ID：`memento-medical-education.yml`
- Data ID：`memento-workflow.yml`
- Data ID：`memento-admin.yml`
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
./publish-workflow-config.sh
./publish-admin-config.sh
```

网关配置发布：

```bash
cd ../nacos
./publish-gateway-config.sh
```

脚本会在首次运行时初始化本地 Nacos 管理员密码，默认账号为 `nacos`，密码为 `mingmingzeng`。这只适合本地开发，生产环境必须替换。

## Admin Token 安全配置

Admin Token 入口默认只允许本机 TCP 来源，但凭据哈希和 Gateway–Identity 内部授权密钥没有默认值；缺少任意配置时入口会拒绝签发 Token。

身份证号和密语只能以 BCrypt 哈希形式配置，不能把明文写入 Nacos、YAML、Shell 脚本或 Git。macOS 可以分别执行两次下面的交互式命令，按提示输入身份证号和密语，并只保留输出中冒号右侧的哈希：

```bash
/usr/sbin/htpasswd -nBC 12 admin
```

随后为 Gateway 和 Identity 进程注入：

```text
ADMIN_TOKEN_ALLOWED_SOURCE_ADDRESSES=127.0.0.1/32,::1/128
ADMIN_TOKEN_IDENTITY_CREDENTIAL_HASH=<身份证号 BCrypt 哈希>
ADMIN_TOKEN_PASSPHRASE_HASH=<密语 BCrypt 哈希>
ADMIN_TOKEN_GATEWAY_GRANT_SECRET=<至少 32 字节的随机内部密钥>
IDENTITY_ADMIN_ACCESS_TOKEN_TTL=PT15M
```

本地通过 Vite 代理访问 Gateway 时来源通常是 `127.0.0.1`。远程直连 Gateway 时应配置管理员网络的公网 IP `/32`；如果前面还有 Nginx、SLB 或 CDN，当前实现不会信任客户端传入的 `X-Forwarded-For`，需要在受信入口层同步限制来源，不能简单把公共代理地址当成管理员身份。
