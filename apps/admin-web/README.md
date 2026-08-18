# Memento Med Admin Web

Memento Med 综合管理端，基于 Vite、Vue 3、Element Plus 和严格模式 TypeScript。视觉令牌复用 Flutter 客户端的临床青、医学网格、深色纸张与铭铭品牌形象。

## 当前能力

- 通过 Gateway 来源 IP/CIDR 白名单、身份证凭据哈希和密语哈希获取 ADMIN Token。
- ADMIN 会话令牌验证，令牌仅写入 `sessionStorage`，关闭浏览器会话后失效。
- 铭铭 IP 动画首页，展示综合管理平台的模块入口和实时医学内容统计。
- 规范医学词条分页、英文检索、科室过滤、状态过滤和全字段详情查看。
- 医学科室分页、名称检索、状态过滤与词条/语境统计。
- 直接对接现有 Java Admin REST 契约，不使用前端静态数据模拟成功结果。

## DDD 分层

```text
src/
├── domain             # Medical catalog entities, value types, and repository ports
├── application        # Administration query use cases and session orchestration
├── infrastructure     # Gateway HTTP, runtime schemas, REST adapters, session storage
├── presentation       # Vue pages, layout, components, router, and reactive state
├── bootstrap          # Dependency composition root
└── core               # Provider-neutral TypeScript type utilities
```

依赖方向保持为：`presentation -> application -> domain`，基础设施实现领域仓储端口，并且只在 `bootstrap` 组合。

## 查询接口

开发服务器默认将 `/api` 代理到 `http://127.0.0.1:10000`：

```text
GET /api/v1/admin/medical-catalog/terms
GET /api/v1/admin/medical-catalog/terms/{termId}
GET /api/v1/admin/medical-catalog/departments
```

请求必须携带由 Identity 签发且 `client_type=ADMIN` 的 Bearer Token。浏览器不能直接访问内部 `memento-admin:8203`，也不能自行伪造 `X-Memento-Client-Type`。

管理端登录页通过下面的专用入口获取 Token：

```text
POST /api/v1/identity/auth/admin/dev-login
```

该入口只允许经过 Gateway 调用。Gateway 首先校验 TCP 来源白名单，再使用 BCrypt 校验身份证凭据与密语；校验成功后会在转发 Identity 之前删除两项明文。普通登录接口提交 `clientType=ADMIN` 会被拒绝。管理端只接收 15 分钟有效的 access token，不接收 refresh token，过期后必须重新经过完整校验。

页面获取成功后会将 Token 直接填入下方只读框，不写入剪贴板，并阻止该输入框的复制、剪切和右键菜单。浏览器拥有者仍可通过开发者工具观察自身网络请求，因此生产环境必须同时使用 HTTPS、强密语和受限网络。

## 本地运行

```bash
cp .env.example .env.local
yarn install
yarn dev
```

访问 `http://127.0.0.1:5174`。Gateway、Admin、Workflow、Nacos、Redis 与相关数据库需要先启动。

## 验证

```bash
yarn typecheck
yarn test
yarn build
```
