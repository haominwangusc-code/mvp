# 教学内容平台 v0.1

一个最小可运行的教学内容平台，支持用户注册/登录、浏览文章与视频、参与投票。项目采用现代化全栈技术，预留了短信OTP、Stripe订阅、腾讯云VOD/COS等功能的接口和特性开关。

## 技术栈

### 前端
- **框架**: Next.js 14 (App Router)
- **语言**: TypeScript
- **样式**: Tailwind CSS + shadcn/ui
- **状态管理**: Zustand
- **表单**: react-hook-form + zod
- **渲染策略**: 公共内容 SSG/ISR，登录区块 CSR

### 后端
- **语言**: Java 21
- **框架**: Spring Boot 3 (Web/Security/Validation/Data JPA)
- **数据库**: PostgreSQL + Flyway 迁移
- **缓存**: Redis
- **认证**: JWT (HttpOnly Cookie) + Refresh Token
- **密码**: BCrypt 哈希

### 开发环境
- **容器**: Docker Compose (PostgreSQL + Redis + MailHog)
- **邮件**: MailHog (开发环境邮件测试)

## 项目结构

```
/
├── app/
│   ├── web/          # Next.js 前端
│   └── server/       # Spring Boot 后端
├── docker-compose.yml
├── .env.example
└── README.md
```

## 快速开始

### 1. 环境准备

确保已安装以下工具：
- Docker & Docker Compose
- Node.js 18+ & pnpm
- Java 21+ & Gradle

### 2. 克隆项目并配置环境

```bash
# 复制环境变量配置
cp .env.example .env

# 根据需要修改 .env 文件中的配置
```

### 3. 启动基础服务

```bash
# 启动 PostgreSQL、Redis 和 MailHog
docker compose up -d

# 检查服务状态
docker compose ps
```

### 4. 启动后端服务

```bash
# 进入后端目录
cd app/server

# 启动 Spring Boot 应用 (自动执行 Flyway 迁移和种子数据)
./gradlew bootRun
```

后端服务将在 `http://localhost:8080` 启动

### 5. 启动前端服务

```bash
# 进入前端目录
cd app/web

# 安装依赖
pnpm install

# 启动开发服务器
pnpm dev
```

前端服务将在 `http://localhost:3000` 启动

## 功能特性

### v0.1 已实现功能

✅ **用户认证**
- 邮箱 + 密码注册/登录
- JWT Cookie 认证
- 用户信息查询 `/auth/me`

✅ **内容浏览**
- 文章列表与详情页面
- 视频列表与详情页面 (使用公开 demo 播放源)
- 付费内容预览 (显示摘要，完整内容需付费解锁)

✅ **投票系统**
- 登录用户可参与投票
- 数据库唯一约束防止重复投票
- 实时投票结果展示

✅ **权限控制**
- 基础 RBAC: viewer/paid_viewer/creator/admin
- 付费内容访问控制 (当前显示"未启用")

### 页面路由

- `/` - 首页 (展示文章/视频/投票入口)
- `/login` - 登录页面
- `/signup` - 注册页面
- `/account` - 用户账户页面
- `/articles` - 文章列表
- `/articles/[slug]` - 文章详情
- `/videos` - 视频列表
- `/videos/[slug]` - 视频详情
- `/polls` - 投票列表
- `/polls/[id]` - 投票详情
- `/pricing` - 定价页面 (占位)
- `/creator/*` - 创作者页面 ("即将上线")
- `/admin` - 管理员页面 ("即将上线")

## 测试账户

系统预置了以下测试账户：

| 角色 | 邮箱 | 密码 | 权限 |
|------|------|------|------|
| 管理员 | admin@example.com | Admin#123 | 全部权限 |
| 创作者 | creator@example.com | Creator#123 | 内容创作 |
| 普通用户 | viewer@example.com | Viewer#123 | 基础浏览 |

## 特性开关

项目预留了以下功能的接口和开关，当前版本 (v0.1) 均为关闭状态：

- `FEATURE_SMS_LOGIN=0` - 短信 OTP 登录
- `FEATURE_STRIPE=0` - Stripe 订阅支付
- `FEATURE_VOD_UPLOAD=0` - 腾讯云 VOD 上传
- `FEATURE_VOD_PSIGN=0` - VOD 私有播放
- `FEATURE_COS_UPLOADS=0` - 腾讯云 COS 图片上传
- `FEATURE_KYC=0` - 实名认证
- `FEATURE_CONTENT_REVIEW=0` - 内容审核

要启用某个功能，将对应开关设为 `1` 并实现相应的 Provider 接口。

## 开发工具

### MailHog (邮件测试)
访问 `http://localhost:8025` 查看开发环境中发送的邮件

### 数据库管理
```bash
# 连接 PostgreSQL
psql -h localhost -p 5432 -U postgres -d app

# 连接 Redis
redis-cli -h localhost -p 6379
```

## API 文档

### 认证接口
- `POST /api/auth/signup` - 用户注册
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 用户登出
- `GET /api/auth/me` - 获取当前用户信息
- `POST /api/auth/refresh` - 刷新访问令牌

### 内容接口
- `GET /api/articles` - 获取文章列表 (支持分页、搜索、标签过滤)
- `GET /api/articles/:slug` - 获取文章详情
- `GET /api/videos` - 获取视频列表
- `GET /api/videos/:slug` - 获取视频详情

### 投票接口
- `GET /api/polls` - 获取投票列表
- `GET /api/polls/:id` - 获取投票详情
- `POST /api/polls/:id/votes` - 提交投票

## 安全特性

- **认证**: JWT + HttpOnly Cookie + Refresh Token
- **密码**: BCrypt 哈希存储
- **CORS**: 配置允许的前端域名
- **安全头**: X-Content-Type-Options, X-Frame-Options, X-XSS-Protection
- **CSP**: 内容安全策略
- **输入验证**: 后端统一参数校验

## 测试

### 后端测试
```bash
cd app/server
./gradlew test
```

### 前端测试
```bash
cd app/web
pnpm test
```

### E2E 测试 (可选)
```bash
cd app/web
pnpm test:e2e
```

## 部署

### 生产环境配置
1. 修改 `.env` 文件中的生产环境配置
2. 设置安全的 `JWT_SECRET`
3. 配置正确的域名和 CORS 设置
4. 启用 HTTPS 和安全 Cookie 设置

### Docker 部署
```bash
# 构建镜像
docker compose -f docker-compose.prod.yml build

# 启动生产环境
docker compose -f docker-compose.prod.yml up -d
```

## 贡献指南

1. Fork 项目
2. 创建功能分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 打开 Pull Request

## 许可证

MIT License

## 联系方式

如有问题或建议，请通过 GitHub Issues 联系我们。