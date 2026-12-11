# 接口文档

## 统一约定

- 基础路径：`/api`
- 返回结构：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 认证接口

### 1. 注册

- 方法：`POST`
- 路径：`/api/auth/register`
- 是否鉴权：是，仅 `admin` 账号

请求体：

```json
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三",
  "phone": "13800138001",
  "avatar": "https://example.com/avatar.jpg"
}
```

### 2. 登录

- 方法：`POST`
- 路径：`/api/auth/login`
- 是否鉴权：否
- 后台管理员可在新库启动时通过 BOOTSTRAP_ADMIN_PASSWORD 初始化。
- 默认小程序厨师长：账号 `17355903246`，密码 `123456`，角色 `CHEF`
- 默认小程序用户：账号 `18756061722`，密码 `123456`，角色 `USER`

请求体：

```json
{
  "username": "admin",
  "password": "<你的管理员密码>"
}
```

### 3. 当前登录用户

- 方法：`GET`
- 路径：`/api/auth/me`
- 是否鉴权：是
- 请求头：`Authorization: Bearer <JWT>`

## Swagger

- 地址：`/swagger-ui.html`
- OpenAPI JSON：`/v3/api-docs`

## 小程序菜品接口

### 1. 查询可用分类

- 方法：`GET`
- 路径：`/api/categories`
- 是否鉴权：是

### 2. 查询可点菜品

- 方法：`GET`
- 路径：`/api/dishes`
- 是否鉴权：是
- 查询参数：
  - `categoryId`：可选，分类 ID
- 说明：不传 `categoryId` 时返回小程序可见的全部上架菜品列表。

### 3. 小程序新增菜品

- 方法：`POST`
- 路径：`/api/dishes`
- 是否鉴权：是，管理员
- 说明：小程序内维护菜品时使用，图片先调用上传接口得到 `url`，再写入 `imageUrl`。

请求体：

```json
{
  "categoryId": 1,
  "name": "番茄炒蛋",
  "description": "酸甜口家常菜",
  "remark": "招牌推荐",
  "imageUrl": "/uploads/images/example.jpg",
  "price": 18.00,
  "sortOrder": 10,
  "status": 1
}
```

### 4. 小程序编辑菜品

- 方法：`PUT`
- 路径：`/api/dishes/{id}`
- 是否鉴权：是，管理员

### 5. 小程序编辑菜品名称和图片

- 方法：`PATCH`
- 路径：`/api/dishes/{id}/name-image`
- 是否鉴权：是，管理员

请求体：

```json
{
  "name": "番茄炒蛋",
  "imageUrl": "/uploads/images/example.jpg"
}
```

### 6. 小程序简化新增菜品

- 方法：`POST`
- 路径：`/api/dishes/simple`
- 是否鉴权：是，管理员
- 说明：只维护图片、名称、备注、排名时使用。

请求体：

```json
{
  "categoryId": 1,
  "imageUrl": "/uploads/images/example.jpg",
  "name": "番茄炒蛋",
  "remark": "今日特价",
  "rank": 10
}
```

### 7. 小程序简化编辑菜品

- 方法：`PUT`
- 路径：`/api/dishes/{id}/simple`
- 是否鉴权：是，管理员

请求体：

```json
{
  "categoryId": 1,
  "imageUrl": "/uploads/images/example.jpg",
  "name": "番茄炒蛋",
  "remark": "今日特价",
  "rank": 10
}
```

### 8. 查询小程序菜单

- 方法：`GET`
- 路径：`/api/dishes/menu`
- 是否鉴权：是
- 说明：按分类返回可用分类及分类下已上架菜品，适合小程序点菜首页一次性加载。

## 文件上传接口

### 1. 上传菜品图片

- 方法：`POST`
- 路径：`/api/upload/image`
- 是否鉴权：是
- 请求类型：`multipart/form-data`
- 文件字段：`file`
- 支持格式：`jpg`、`jpeg`、`png`、`webp`、`gif`
- 返回说明：`data.url` 可直接作为菜品的 `imageUrl`。

返回示例：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "fileName": "d6fa4d1e-8c70-4a76-98f9-f71a0a7f9e7a.jpg",
    "url": "/uploads/images/d6fa4d1e-8c70-4a76-98f9-f71a0a7f9e7a.jpg"
  }
}
```

## 小程序订单接口

### 1. 提交点菜单

- 方法：`POST`
- 路径：`/api/orders`
- 是否鉴权：是

请求体：

```json
{
  "contactName": "张三",
  "contactPhone": "13800138001",
  "remark": "少油少盐",
  "items": [
    {
      "dishId": 1,
      "quantity": 2
    }
  ]
}
```

### 2. 查询我的点菜单

- 方法：`GET`
- 路径：`/api/orders/my`
- 是否鉴权：是
- 查询参数：
  - `pageNo`：可选，默认 `1`
  - `pageSize`：可选，默认 `10`，最大 `100`
- 返回结构：分页对象，订单列表在 `data.records`
- 说明：列表会返回每次点过的菜品明细 `items`，并提供 `dishSummary` 方便列表直接展示。

### 3. 查询我的点菜单详情

- 方法：`GET`
- 路径：`/api/orders/{id}`
- 是否鉴权：是

### 4. 取消我的待处理点菜单

- 方法：`PATCH`
- 路径：`/api/orders/{id}/cancel`
- 是否鉴权：是
- 说明：仅允许取消 `PENDING` 状态的本人订单。

### 5. 小程序厨师/管理员查询订单

- 方法：`GET`
- 路径：`/api/orders/manage`
- 是否鉴权：是，厨师或管理员
- 查询参数：
  - `status`：可选，`PENDING`、`ACCEPTED`、`COMPLETED`、`CANCELLED`
  - `pageNo`：可选，默认 `1`
  - `pageSize`：可选，默认 `10`，最大 `100`
- 返回结构：分页对象，订单列表在 `data.records`

### 6. 小程序厨师/管理员查询订单详情

- 方法：`GET`
- 路径：`/api/orders/manage/{id}`
- 是否鉴权：是，厨师或管理员

### 7. 小程序厨师确认订单

- 方法：`PATCH`
- 路径：`/api/orders/{id}/confirm`
- 是否鉴权：是，厨师或管理员
- 说明：仅允许将 `PENDING` 状态订单确认成 `ACCEPTED`。

## 后台页面接口

后台需要 4 个页面：登录、菜品分类、菜品列表、点菜记录。

新增后台页面：用户管理。
新增后台页面：资源管理。

### 1. 登录页

- 登录接口：`POST /api/auth/login`
- 当前用户接口：`GET /api/auth/me`

### 2. 用户管理页：分页查询用户

- 方法：`GET`
- 路径：`/api/admin/users`
- 是否鉴权：是，管理员
- 查询参数：
  - `pageNo`：页码，默认 `1`
  - `pageSize`：每页数量，默认 `10`，最大 `100`
  - `keyword`：可选，登录账号关键字
- 返回字段：`id`、`username`、`avatar`、`role`、`status`、`createdAt`、`updatedAt`

### 3. 用户管理页：新增小程序登录用户

- 方法：`POST`
- 路径：`/api/admin/users`
- 是否鉴权：是，仅 `admin` 账号
- 说明：新增用户默认角色为 `USER`，用于小程序账号密码登录。

请求体：

```json
{
  "username": "testuser01",
  "password": "123456",
  "avatar": "https://example.com/avatar.jpg"
}
```

### 4. 用户管理页：编辑小程序登录用户

- 方法：`PUT`
- 路径：`/api/admin/users/{id}`
- 是否鉴权：是，仅 `admin` 账号
- 说明：支持编辑登录账号、头像；`password` 留空或不传时表示不修改密码。

请求体：

```json
{
  "username": "testuser01",
  "password": "",
  "avatar": "https://example.com/avatar-new.jpg"
}
```

### 5. 菜品分类页：分页查询分类

- 方法：`GET`
- 路径：`/api/admin/categories`
- 是否鉴权：是，管理员
- 查询参数：
  - `pageNo`：可选，页码；不传分页参数时返回全部分类
  - `pageSize`：可选，每页数量
  - `keyword`：可选，分类名称关键字
- 返回字段：`id`、`name`、`sortOrder`、`status`、`dishCount`

### 6. 菜品分类页：新增分类

- 方法：`POST`
- 路径：`/api/admin/categories`
- 是否鉴权：是，管理员

请求体：

```json
{
  "name": "家常菜",
  "sortOrder": 10,
  "status": 1
}
```

### 7. 菜品分类页：编辑分类

- 方法：`PUT`
- 路径：`/api/admin/categories/{id}`
- 是否鉴权：是，管理员

### 8. 菜品分类页：删除分类

- 方法：`DELETE`
- 路径：`/api/admin/categories/{id}`
- 是否鉴权：是，管理员
- 说明：分类下已有菜品时不能删除，需要先把菜品移到其他分类或删除菜品。

### 9. 菜品列表页：分页查询菜品

- 方法：`GET`
- 路径：`/api/admin/dishes`
- 是否鉴权：是，管理员
- 查询参数：
  - `pageNo`：页码，默认 `1`
  - `pageSize`：每页数量，默认 `10`，最大 `100`
  - `keyword`：可选，菜品名称关键字
  - `categoryId`：可选，按分类筛选
- 返回字段：`id`、`categoryId`、`categoryName`、`imageUrl`、`name`、`rank`
- 返回字段补充：`remark`

返回示例：

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 1,
    "pageNo": 1,
    "pageSize": 10,
    "pages": 1,
    "records": [
      {
        "id": 1,
        "categoryId": 1,
        "categoryName": "家常菜",
        "imageUrl": "/uploads/images/example.jpg",
        "name": "番茄炒蛋",
        "remark": "今日特价",
        "rank": 10
      }
    ]
  }
}
```

### 10. 菜品列表页：查询菜品详情

- 方法：`GET`
- 路径：`/api/admin/dishes/{id}`
- 是否鉴权：是，管理员
- 返回字段：`id`、`categoryId`、`categoryName`、`imageUrl`、`name`、`remark`、`rank`

### 11. 菜品列表页：新增菜品

- 方法：`POST`
- 路径：`/api/admin/dishes`
- 是否鉴权：是，管理员

请求体：

```json
{
  "categoryId": 1,
  "imageUrl": "/uploads/images/example.jpg",
  "name": "番茄炒蛋",
  "remark": "今日特价",
  "rank": 10
}
```

### 12. 菜品列表页：编辑菜品

- 方法：`PUT`
- 路径：`/api/admin/dishes/{id}`
- 是否鉴权：是，管理员

请求体：

```json
{
  "categoryId": 1,
  "imageUrl": "/uploads/images/example.jpg",
  "name": "番茄炒蛋",
  "remark": "今日特价",
  "rank": 10
}
```

### 13. 菜品列表页：删除菜品

- 方法：`DELETE`
- 路径：`/api/admin/dishes/{id}`
- 是否鉴权：是，管理员

### 14. 点菜记录页：查询小程序历史点菜记录

- 方法：`GET`
- 路径：`/api/admin/orders`
- 是否鉴权：是，管理员
- 查询参数：
  - `status`：可选，`PENDING`、`ACCEPTED`、`COMPLETED`、`CANCELLED`
  - `pageNo`：可选，默认 `1`
  - `pageSize`：可选，默认 `10`，最大 `100`
- 返回结构：分页对象，订单列表在 `data.records`
- 说明：后台点菜记录页使用，列表会返回每次历史点过的菜品明细 `items`，并提供 `dishSummary` 方便列表直接展示。

### 15. 点菜记录页：查询记录详情

- 方法：`GET`
- 路径：`/api/admin/orders/{id}`
- 是否鉴权：是，管理员

### 16. 资源管理页：查询图片资源列表

- 方法：`GET`
- 路径：`/api/admin/resources/images`
- 是否鉴权：是，管理员
- 查询参数：
  - `keyword`：可选，文件名关键字
- 返回字段：`fileName`、`url`、`size`、`updatedAt`
- 说明：返回服务器 `uploads/images` 目录下的图片资源，可供后台菜品管理页直接选择。

## 分类排序与订单状态

- PATCH /api/admin/categories/sort 接收 {"items":[{"id":3,"sortOrder":1},{"id":2,"sortOrder":2}]}。提交的分类在其原有位置之间重新排序，其他分类保持相对顺序。
- 订单列表返回 records、total、pageNo、pageSize 和 pages，默认每页 10 条。
- PATCH /api/admin/orders/{id}/status 接收 {"status":"COMPLETED"}。待处理可接单或取消，已接单可完成，已完成和已取消为终态。状态冲突通过统一响应体的 code 409 返回。

## 当天点单和家庭菜谱

- GET /api/orders/my 可选 today=true，以北京时间当日筛选当前账号的点单。
- PATCH /api/orders/{id} 接收 remark 和 items。仅允许点单人修改当天未确认的点单，已确认或跨日返回业务码 409。修改保留订单 ID 和订单号，并更新该点单的明细和金额，不重复触发新点单提醒。
- 简版菜谱录入同时支持 description（做法）和 remark（家里做菜备注），上限分别为 500 字和 255 字。老版客户端省略 description 时保留原做法；空字符串可清空做法。
