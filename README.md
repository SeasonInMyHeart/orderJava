# 家庭点菜系统后端

基于 `Java 17 + Spring Boot 3 + MySQL 8 + Maven` 的后端项目骨架，适合配合家庭点菜小程序和管理后台使用。当前版本已包含用户注册/登录、JWT 鉴权、统一返回结构、全局异常处理、数据库建表 SQL、Swagger 接口文档以及 Linux 生产部署示例。

## 1. 项目目录结构

```text
family-ordering-backend
├── pom.xml
├── README.md
├── docs
│   └── api-doc.md
├── src
│   ├── main
│   │   ├── java/com/family/ordering
│   │   │   ├── FamilyOrderingApplication.java
│   │   │   ├── common
│   │   │   ├── config
│   │   │   ├── controller
│   │   │   ├── dto
│   │   │   ├── entity
│   │   │   ├── mapper
│   │   │   ├── security
│   │   │   ├── service
│   │   │   └── service/impl
│   │   └── resources
│   │       ├── application.yml
│   │       ├── application-prod.yml
│   │       └── sql/schema.sql
│   └── test
│       └── java/com/family/ordering
└── target
```

## 2. 核心接口

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/auth/me`
- `GET /api/categories`
- `GET /api/dishes`
- `GET /api/dishes/menu`
- `POST /api/dishes`
- `POST /api/dishes/simple`
- `PUT /api/dishes/{id}`
- `PUT /api/dishes/{id}/simple`
- `PATCH /api/dishes/{id}/name-image`
- `POST /api/upload/image`
- `POST /api/orders`
- `GET /api/orders/my`
- `GET /api/orders/manage`
- `PATCH /api/orders/{id}/confirm`
- `GET /api/admin/users`
- `POST /api/admin/users`
- `PUT /api/admin/users/{id}`
- `GET /api/admin/resources/images`
- `GET /api/admin/categories`
- `POST /api/admin/categories`
- `PUT /api/admin/categories/{id}`
- `DELETE /api/admin/categories/{id}`
- `GET /api/admin/dishes`
- `PATCH /api/admin/dishes/{id}/name-image`
- `GET /api/admin/orders`
- `GET /api/health`

Swagger UI：

- [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## 3. 环境配置

| 环境变量 | 用途 |
| --- | --- |
| DB_URL | MySQL JDBC 地址。开发可使用本机默认值，生产必填。 |
| DB_USERNAME | 数据库账号。开发默认 root，生产必填。 |
| DB_PASSWORD | 数据库密码，由部署环境注入。 |
| JWT_SECRET | Base64 编码的随机 JWT 密钥，解码后至少 32 字节。可用 openssl rand -base64 32 生成。 |
| BOOTSTRAP_ADMIN_PASSWORD | 新库首次创建 admin 时设置。已有 admin 不会被覆盖，创建后可移除。 |

## 4. 本地开发

设置必需的环境变量，再用 mvn spring-boot:run -Dspring-boot.run.profiles=dev 启动。dev 会执行建表脚本，Swagger 默认端口为 8081。需要厨师和普通成员测试账号时，分别设置 DEV_CHEF_PASSWORD、DEV_USER_PASSWORD，启动时会创建 dev-chef 和 dev-user。

## 5. 生产部署

先执行 [建表脚本](src/main/resources/sql/schema.sql)，再以 prod 配置启动。prod 不会自动执行 SQL。新库可通过 BOOTSTRAP_ADMIN_PASSWORD 创建初始管理员。已有库会保留账号、密码和角色；历史默认密码需通过自己的管理流程更换。重新生成 JWT 密钥后，现有会话需重新登录。

## 6. Maven 打包命令

```bash
mvn clean package -DskipTests
```

## 7. Linux 服务器部署命令

```bash
# CentOS / Alibaba Cloud Linux
sudo yum install -y java-17-openjdk java-17-openjdk-devel nginx

sudo mkdir -p /data/apps/family-ordering
sudo mkdir -p /data/logs/family-ordering

cd /data/apps/family-ordering

nohup java -jar family-ordering-backend-1.0.0.jar \
  --spring.profiles.active=prod \
  > /data/logs/family-ordering/app.log 2>&1 &

tail -f /data/logs/family-ordering/app.log
```

## 8. Nginx 反向代理示例

```nginx
server {
    listen 80;
    server_name api.your-domain.com;

    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

重载：

```bash
sudo nginx -t
sudo systemctl reload nginx
```

## 9. 接口文档

### 注册

- 路径：`POST /api/auth/register`

```json
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三",
  "phone": "13800138001",
  "avatar": "https://example.com/avatar.jpg"
}
```

### 登录

- 路径：`POST /api/auth/login`

```json
{
  "username": "admin",
  "password": "<你的管理员密码>"
}
```

### 当前用户

- 路径：`GET /api/auth/me`
- 请求头：`Authorization: Bearer <token>`

统一返回示例：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "系统管理员",
    "phone": "13800138000",
    "avatar": null,
    "role": "ADMIN"
  }
}
```

更详细接口说明见 [docs/api-doc.md](docs/api-doc.md)。
