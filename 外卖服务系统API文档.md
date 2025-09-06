# 外卖服务系统 API 接口文档

## 📋 项目概述

这是一个基于 Spring Cloud Alibaba 的微服务外卖系统，包含消费者、商家、订单、网关四个主要模块。

### 🛠 技术栈

- **后端框架**: Spring Boot 3.1.5
- **微服务**: Spring Cloud 2022.0.4
- **云原生**: Spring Cloud Alibaba 2022.0.0.0
- **ORM框架**: MyBatis-Plus 3.5.4.1
- **数据库**: MySQL 8.0
- **缓存**: Redis 6.0+
- **注册中心**: Nacos 2.3.0+
- **API网关**: Spring Cloud Gateway
- **工具**: Lombok, Maven

### 🏗 系统架构

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│             │    │             │    │             │
│  前端应用    │────│   API网关    │────│   注册中心   │
│             │    │  (8080)     │    │   (Nacos)   │
└─────────────┘    └─────────────┘    └─────────────┘
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
   ┌────▼────┐      ┌────▼────┐      ┌────▼────┐
   │ 商家服务  │      │ 消费者服务│      │ 订单服务  │
   │ (8081)  │      │ (8082)  │      │ (8083)  │
   └─────────┘      └─────────┘      └─────────┘
        │                 │                 │
   ┌────▼────┐      ┌────▼────┐      ┌────▼────┐
   │  MySQL  │      │  MySQL  │      │  MySQL  │
   │ Redis:0 │      │ Redis:1 │      │ Redis:2 │
   └─────────┘      └─────────┘      └─────────┘
```

### 🌐 服务端口

| 服务名称 | 端口 | 描述 |
|---------|-----|------|
| API网关 | 8080 | 统一请求入口 |
| 商家服务 | 8081 | 商家、菜品管理 |
| 消费者服务 | 8082 | 用户、地址管理 |
| 订单服务 | 8083 | 订单管理 |

### 📝 通用响应格式

所有API接口都使用统一的响应格式：

```json
{
  "code": 200,      // 状态码：200成功，500失败，400参数错误
  "msg": "操作成功", // 消息提示
  "data": {}        // 响应数据
}
```

### 🎯 状态码说明

| 状态码 | 说明 |
|-------|------|
| 200 | 操作成功 |
| 400 | 参数错误 |
| 500 | 业务异常或系统错误 |

---

## 🙋‍♂️ 一、消费者服务 (Consumer Service)

**基础路径**: `/api/users`  
**服务端口**: 8082

### 👤 用户管理

#### 1.1 用户注册

- **接口**: `POST /api/users/register`
- **描述**: 新用户注册
- **请求体**:

```json
{
  "username": "testuser",     // 必填，用户名，3-50字符，只能包含字母数字下划线
  "password": "123456",       // 必填，密码，6-20字符
  "phone": "13800138000",     // 可选，手机号，11位数字
  "email": "test@example.com", // 可选，邮箱地址
  "nickname": "测试用户"       // 可选，昵称，最大50字符
}
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "注册成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "phone": "13800138000",
    "email": "test@example.com",
    "nickname": "测试用户",
    "role": 1,        // 角色：1-顾客，2-商家，3-管理员
    "status": 1,      // 状态：0-禁用，1-正常
    "createdAt": "2025-09-06T12:00:00",
    "updatedAt": "2025-09-06T12:00:00"
  }
}
```

#### 1.2 用户登录

- **接口**: `POST /api/users/login`
- **描述**: 用户登录验证
- **请求体**:

```json
{
  "account": "testuser",    // 必填，账号（用户名或手机号）
  "password": "123456"      // 必填，密码
}
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "登录成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "nickname": "测试用户",
    "role": 1,
    "status": 1,
    "lastLoginAt": "2025-09-06T12:00:00"
  }
}
```

#### 1.3 获取用户信息

- **接口**: `GET /api/users/{id}`
- **描述**: 根据用户ID获取用户详细信息
- **路径参数**:
  - `id`: 用户ID
- **响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "phone": "13800138000",
    "email": "test@example.com",
    "nickname": "测试用户",
    "avatarUrl": "http://example.com/avatar.jpg",
    "gender": 1,      // 性别：0-未知，1-男，2-女
    "birthday": "1990-01-01",
    "role": 1,
    "status": 1,
    "lastLoginAt": "2025-09-06T12:00:00"
  }
}
```

#### 1.4 更新用户信息

- **接口**: `PUT /api/users/{id}`
- **描述**: 更新用户个人信息
- **路径参数**:
  - `id`: 用户ID
- **请求体**:

```json
{
  "phone": "13900139000",           // 可选，手机号
  "email": "new@example.com",       // 可选，邮箱
  "nickname": "新昵称",             // 可选，昵称
  "avatarUrl": "http://example.com/new-avatar.jpg", // 可选，头像URL
  "gender": 1,                      // 可选，性别
  "birthday": "1990-01-01"          // 可选，生日
}
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "信息更新成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "phone": "13900139000",
    "email": "new@example.com",
    "nickname": "新昵称",
    "avatarUrl": "http://example.com/new-avatar.jpg",
    "gender": 1,
    "birthday": "1990-01-01"
  }
}
```

#### 1.5 修改密码

- **接口**: `PUT /api/users/{id}/password`
- **描述**: 修改用户密码
- **路径参数**:
  - `id`: 用户ID
- **请求参数**:
  - `oldPassword`: 原密码
  - `newPassword`: 新密码
- **请求示例**:

```
PUT /api/users/1/password?oldPassword=123456&newPassword=654321
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "密码修改成功",
  "data": null
}
```

#### 1.6 更新用户状态

- **接口**: `PATCH /api/users/{id}/status`
- **描述**: 更新用户状态（管理员功能）
- **路径参数**:
  - `id`: 用户ID
- **请求参数**:
  - `status`: 状态（0-禁用，1-正常）
- **请求示例**:

```
PATCH /api/users/1/status?status=0
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "状态更新成功",
  "data": null
}
```

### 🔍 用户验证接口

#### 1.7 检查用户名是否存在

- **接口**: `GET /api/users/check/username`
- **描述**: 检查用户名是否已被注册
- **请求参数**:
  - `username`: 要检查的用户名
- **请求示例**:

```
GET /api/users/check/username?username=testuser
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": true    // true表示已存在，false表示可用
}
```

#### 1.8 检查手机号是否存在

- **接口**: `GET /api/users/check/phone`
- **描述**: 检查手机号是否已被注册
- **请求参数**:
  - `phone`: 要检查的手机号
- **请求示例**:

```
GET /api/users/check/phone?phone=13800138000
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": false   // true表示已存在，false表示可用
}
```

#### 1.9 检查邮箱是否存在

- **接口**: `GET /api/users/check/email`
- **描述**: 检查邮箱是否已被注册
- **请求参数**:
  - `email`: 要检查的邮箱
- **请求示例**:

```
GET /api/users/check/email?email=test@example.com
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": true    // true表示已存在，false表示可用
}
```

---

## 🏪 二、商家服务 (Merchant Service)

**基础路径**: `/api/merchants`, `/api/categories`  
**服务端口**: 8081

### 🏢 商家管理

#### 2.1 创建商家

- **接口**: `POST /api/merchants`
- **描述**: 创建新商家
- **请求体**:

```json
{
  "userId": 1,                    // 必填，关联的用户ID
  "name": "张记小炒",              // 必填，商家名称
  "description": "正宗湘菜馆",     // 可选，商家描述
  "phone": "0731-12345678",       // 可选，联系电话
  "address": "长沙市天心区xxx街道", // 可选，地址
  "latitude": 28.123456,          // 可选，纬度
  "longitude": 112.654321,        // 可选，经度
  "coverImage": "http://example.com/cover.jpg", // 可选，封面图片
  "businessHours": "09:00-22:00", // 可选，营业时间
  "deliveryFee": 5.0,             // 可选，配送费
  "minOrderAmount": 20.0,         // 可选，起送金额
  "avgDeliveryTime": 30           // 可选，平均配送时间（分钟）
}
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "商家创建成功",
  "data": {
    "id": 1,
    "userId": 1,
    "name": "张记小炒",
    "description": "正宗湘菜馆",
    "phone": "0731-12345678",
    "address": "长沙市天心区xxx街道",
    "status": 1,                  // 状态：0-停业，1-营业
    "rating": 0.0,                // 评分
    "salesVolume": 0,             // 销量
    "createdAt": "2025-09-06T12:00:00"
  }
}
```

#### 2.2 更新商家信息

- **接口**: `PUT /api/merchants/{id}`
- **描述**: 更新商家信息
- **路径参数**:
  - `id`: 商家ID

#### 2.3 获取商家详情

- **接口**: `GET /api/merchants/{id}`
- **描述**: 根据ID获取商家详细信息

#### 2.4 根据用户ID获取商家

- **接口**: `GET /api/merchants/user/{userId}`
- **描述**: 根据用户ID获取关联的商家信息

#### 2.5 分页查询商家

- **接口**: `GET /api/merchants`
- **描述**: 分页查询商家列表，支持按距离排序
- **请求参数**:
  - `page`: 页码（默认1）
  - `size`: 每页数量（默认10）
  - `name`: 商家名称（模糊查询）
  - `latitude`: 当前位置纬度
  - `longitude`: 当前位置经度

#### 2.6 获取营业中的商家

- **接口**: `GET /api/merchants/active`
- **描述**: 获取所有营业中的商家列表

#### 2.7 更新商家状态

- **接口**: `PATCH /api/merchants/{id}/status`
- **描述**: 更新商家营业状态
- **请求参数**:
  - `status`: 状态（0-停业，1-营业）

#### 2.8 删除商家

- **接口**: `DELETE /api/merchants/{id}`
- **描述**: 删除商家（软删除）

### 🍽 菜品分类管理

#### 2.9 创建菜品分类

- **接口**: `POST /api/categories`
- **描述**: 为商家创建菜品分类
- **请求体**:

```json
{
  "merchantId": 1,              // 必填，商家ID
  "name": "热销菜品",           // 必填，分类名称
  "description": "店内热销菜品", // 可选，分类描述
  "sortOrder": 1,               // 可选，排序顺序
  "status": 1                   // 可选，状态（0-禁用，1-启用）
}
```

#### 2.10 更新菜品分类

- **接口**: `PUT /api/categories/{id}`
- **描述**: 更新菜品分类信息

#### 2.11 获取分类详情

- **接口**: `GET /api/categories/{id}`
- **描述**: 根据ID获取分类详情

#### 2.12 获取商家的分类列表

- **接口**: `GET /api/categories/merchant/{merchantId}`
- **描述**: 获取指定商家的所有分类

#### 2.13 获取商家的启用分类

- **接口**: `GET /api/categories/merchant/{merchantId}/active`
- **描述**: 获取指定商家的所有启用状态的分类

#### 2.14 删除分类

- **接口**: `DELETE /api/categories/{id}`
- **描述**: 删除菜品分类

---

## 📋 三、订单服务 (Order Service)

**基础路径**: `/api/orders`  
**服务端口**: 8083

### 📦 订单管理

#### 3.1 创建订单

- **接口**: `POST /api/orders`
- **描述**: 创建新订单
- **请求体**:

```json
{
  "userId": 1,                  // 必填，用户ID
  "merchantId": 1,              // 必填，商家ID
  "addressId": 1,               // 必填，收货地址ID
  "remark": "少辣",             // 可选，备注
  "items": [                    // 必填，订单项目
    {
      "dishId": 1,              // 菜品ID
      "quantity": 2,            // 数量
      "price": 25.0             // 单价
    },
    {
      "dishId": 2,
      "quantity": 1,
      "price": 15.0
    }
  ]
}
```

- **响应示例**:

```json
{
  "code": 200,
  "msg": "订单创建成功",
  "data": {
    "id": 1,
    "orderNo": "ORD202509061200001",
    "userId": 1,
    "merchantId": 1,
    "status": 1,                // 状态：1-待付款，2-待接单，3-已接单，4-配送中，5-已完成，6-已取消
    "totalAmount": 65.0,        // 总金额
    "deliveryFee": 5.0,         // 配送费
    "actualAmount": 65.0,       // 实付金额
    "paymentStatus": 0,         // 支付状态：0-未支付，1-已支付，2-已退款
    "deliveryAddress": "xxx小区xx栋xx号",
    "deliveryPhone": "13800138000",
    "remark": "少辣",
    "createdAt": "2025-09-06T12:00:00"
  }
}
```

#### 3.2 获取订单详情

- **接口**: `GET /api/orders/{id}`
- **描述**: 根据订单ID获取订单详情

#### 3.3 根据订单号获取订单

- **接口**: `GET /api/orders/no/{orderNo}`
- **描述**: 根据订单号获取订单信息

#### 3.4 分页查询订单

- **接口**: `GET /api/orders`
- **描述**: 分页查询订单列表
- **请求参数**:
  - `page`: 页码（默认1）
  - `size`: 每页数量（默认10）
  - `userId`: 用户ID（查询用户订单）
  - `merchantId`: 商家ID（查询商家订单）
  - `status`: 订单状态

#### 3.5 支付订单

- **接口**: `POST /api/orders/{id}/pay`
- **描述**: 支付订单
- **请求体**:

```json
{
  "paymentMethod": "ALIPAY",    // 支付方式：ALIPAY、WECHAT、BALANCE
  "paymentAmount": 65.0         // 支付金额
}
```

#### 3.6 商家接单

- **接口**: `POST /api/orders/{id}/accept`
- **描述**: 商家接受订单
- **请求体**:

```json
{
  "estimatedDeliveryTime": 30   // 预计配送时间（分钟）
}
```

#### 3.7 商家拒单

- **接口**: `POST /api/orders/{id}/reject`
- **描述**: 商家拒绝订单
- **请求体**:

```json
{
  "rejectReason": "商品售完"     // 拒单原因
}
```

#### 3.8 订单配送

- **接口**: `POST /api/orders/{id}/deliver`
- **描述**: 开始配送订单

#### 3.9 订单完成

- **接口**: `POST /api/orders/{id}/complete`
- **描述**: 确认订单完成

#### 3.10 取消订单

- **接口**: `POST /api/orders/{id}/cancel`
- **描述**: 取消订单
- **请求体**:

```json
{
  "cancelReason": "不想要了"     // 取消原因
}
```

---

## 🌐 四、API网关 (Gateway Service)

**服务端口**: 8080

### 路由配置

API网关负责统一的请求路由和跨域处理：

| 路径 | 目标服务 | 说明 |
|-----|---------|------|
| `/api/merchants/**` | merchant-service | 商家相关接口 |
| `/api/categories/**` | merchant-service | 分类相关接口 |
| `/api/dishes/**` | merchant-service | 菜品相关接口 |
| `/api/users/**` | consumer-service | 用户相关接口 |
| `/api/addresses/**` | consumer-service | 地址相关接口 |
| `/api/orders/**` | order-service | 订单相关接口 |

### 访问方式

可以通过网关统一访问：

```
# 直接访问服务
http://localhost:8082/api/users/1

# 通过网关访问（推荐）
http://localhost:8080/api/users/1
```

---

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.5+
- MySQL 8.0+
- Redis 6.0+
- Nacos 2.3.0+（可选）

### 数据库部署

1. **创建数据库**
   ```sql
   CREATE DATABASE `take-out` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. **执行表结构脚本**
   ```bash
   mysql -u root -p take-out < 数据库表结构.sql
   ```

3. **验证表创建**
   ```sql
   USE take-out;
   SHOW TABLES;
   ```

### 服务启动

1. **启动基础服务**
   ```bash
   # 启动 MySQL
   # 启动 Redis
   # 启动 Nacos（可选）
   ```

2. **创建数据库**
   ```sql
   CREATE DATABASE `take-out` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

3. **编译项目**
   ```bash
   mvn clean compile
   ```

4. **启动微服务**
   ```bash
   # 启动消费者服务
   mvn spring-boot:run -pl consumer
   
   # 启动商家服务
   mvn spring-boot:run -pl merchant
   
   # 启动订单服务
   mvn spring-boot:run -pl order
   
   # 启动网关服务
   mvn spring-boot:run -pl gateway
   ```

### 测试接口

使用 Postman 或 curl 测试接口：

```bash
# 测试用户注册
curl -X POST "http://localhost:8082/api/users/register" \
     -H "Content-Type: application/json" \
     -d '{
       "username": "testuser",
       "password": "123456",
       "phone": "13800138000",
       "email": "test@example.com",
       "nickname": "测试用户"
     }'

# 测试用户登录
curl -X POST "http://localhost:8082/api/users/login" \
     -H "Content-Type: application/json" \
     -d '{
       "account": "testuser",
       "password": "123456"
     }'
```

---

## 📊 数据库设计

### 表结构概览

| 表名 | 中文名 | 主要功能 | 关联关系 |
|------|--------|----------|----------|
| users | 用户表 | 用户基本信息管理 | 一对多：user_addresses, merchants, orders |
| user_addresses | 用户地址表 | 用户收货地址管理 | 多对一：users |
| merchants | 商家表 | 商家信息和营业管理 | 多对一：users；一对多：dish_categories, dishes, orders |
| dish_categories | 菜品分类表 | 商家菜品分类管理 | 多对一：merchants；一对多：dishes |
| dishes | 菜品表 | 菜品详细信息管理 | 多对一：merchants, dish_categories；一对多：order_items |
| orders | 订单表 | 订单主信息管理 | 多对一：users, merchants；一对多：order_items |
| order_items | 订单详情表 | 订单商品详情管理 | 多对一：orders, dishes |

### 详细表结构

#### 1. 用户表 (users)
**功能**: 系统用户基础信息管理，支持多角色
```sql
-- 主要字段
id              bigint      主键，自增ID
username        varchar(50) 用户名，唯一
password        varchar(255) 密码
phone           varchar(20) 手机号，唯一
email           varchar(100) 邮箱，唯一
nickname        varchar(50) 昵称
avatar_url      varchar(255) 头像URL
gender          tinyint     性别：0-未知 1-男 2-女
birthday        date        生日
role            tinyint     角色：1-顾客 2-商家 3-管理员
status          tinyint     状态：0-禁用 1-正常
last_login_at   datetime    最后登录时间
```

#### 2. 用户地址表 (user_addresses)
**功能**: 用户收货地址管理，支持多地址和默认地址
```sql
-- 主要字段
id              bigint      主键，自增ID
user_id         bigint      用户ID，外键关联users.id
name            varchar(50) 收货人姓名
phone           varchar(20) 联系电话
province        varchar(50) 省份
city            varchar(50) 城市
district        varchar(50) 区县
detail          varchar(255) 详细地址
latitude        decimal(10,7) 纬度
longitude       decimal(10,7) 经度
is_default      tinyint(1)  是否默认地址
tag             varchar(20) 地址标签：家、公司等
```

#### 3. 商家表 (merchants)
**功能**: 商家信息管理，包含营业状态和地理位置
```sql
-- 主要字段
id                  bigint      主键，自增ID
user_id             bigint      关联用户ID，外键
name                varchar(100) 商家名称
description         text        商家描述
logo_url            varchar(255) Logo URL
cover_url           varchar(255) 封面图片URL
phone               varchar(20) 联系电话
address             varchar(255) 商家地址
latitude            decimal(10,7) 纬度
longitude           decimal(10,7) 经度
business_hours      varchar(100) 营业时间
delivery_fee        decimal(10,2) 配送费
min_order_amount    decimal(10,2) 起送金额
avg_delivery_time   int         平均配送时间(分钟)
rating              decimal(3,2) 评分(0.00-5.00)
sales_volume        int         销量
status              tinyint     状态：0-停业 1-营业
```

#### 4. 菜品分类表 (dish_categories)
**功能**: 商家菜品分类管理，支持排序
```sql
-- 主要字段
id              bigint      主键，自增ID
merchant_id     bigint      商家ID，外键关联merchants.id
name            varchar(50) 分类名称
description     varchar(255) 分类描述
sort_order      int         排序顺序
status          tinyint     状态：0-禁用 1-启用
```

#### 5. 菜品表 (dishes)
**功能**: 菜品详细信息管理，包含价格、库存、销量等
```sql
-- 主要字段
id              bigint      主键，自增ID
merchant_id     bigint      商家ID，外键
category_id     bigint      分类ID，外键
name            varchar(100) 菜品名称
description     text        菜品描述
image_url       varchar(255) 菜品图片URL
price           decimal(10,2) 价格
original_price  decimal(10,2) 原价
unit            varchar(10) 单位
stock           int         库存：-1表示无限
sales_count     int         销量
rating          decimal(3,2) 评分
is_recommended  tinyint(1)  是否推荐
status          tinyint     状态：0-下架 1-上架
sort_order      int         排序顺序
```

#### 6. 订单表 (orders)
**功能**: 订单主信息管理，包含完整订单流程状态
```sql
-- 主要字段
id                      bigint      主键，自增ID
order_no                varchar(32) 订单号，唯一
user_id                 bigint      用户ID，外键
merchant_id             bigint      商家ID，外键
merchant_name           varchar(100) 商家名称
total_amount            decimal(10,2) 订单总金额
delivery_fee            decimal(10,2) 配送费
discount_amount         decimal(10,2) 优惠金额
actual_amount           decimal(10,2) 实付金额
status                  tinyint     订单状态：1-待付款 2-待接单 3-已接单 4-配送中 5-已完成 6-已取消
payment_status          tinyint     支付状态：0-未支付 1-已支付 2-已退款
payment_method          varchar(20) 支付方式
delivery_address        varchar(500) 配送地址
delivery_phone          varchar(20) 收货电话
delivery_name           varchar(50) 收货人姓名
remark                  varchar(255) 订单备注
estimated_delivery_time datetime    预计送达时间
actual_delivery_time    datetime    实际送达时间
```

#### 7. 订单详情表 (order_items)
**功能**: 订单商品详情，保存下单时的商品快照信息
```sql
-- 主要字段
id          bigint      主键，自增ID
order_id    bigint      订单ID，外键关联orders.id
dish_id     bigint      菜品ID，外键
dish_name   varchar(100) 菜品名称
dish_image  varchar(255) 菜品图片URL
price       decimal(10,2) 单价
quantity    int         数量
subtotal    decimal(10,2) 小计金额
```

### 索引设计

#### 性能优化索引
```sql
-- 用户表
idx_role_status (role, status)      -- 按角色和状态查询
uk_username (username)              -- 用户名唯一
uk_phone (phone)                    -- 手机号唯一
uk_email (email)                    -- 邮箱唯一

-- 商家表
idx_status_rating (status, rating DESC)  -- 营业状态和评分排序
idx_location (latitude, longitude)       -- 地理位置查询

-- 菜品表
idx_merchant_category (merchant_id, category_id)  -- 商家分类查询
idx_merchant_status (merchant_id, status)         -- 商家菜品状态查询
idx_recommended (is_recommended, status)          -- 推荐菜品查询

-- 订单表
idx_user_status (user_id, status)       -- 用户订单状态查询
idx_merchant_status (merchant_id, status) -- 商家订单状态查询
uk_order_no (order_no)                  -- 订单号唯一
```

### 数据完整性约束

1. **外键约束**: 保证数据关联完整性
2. **唯一性约束**: 防止重复数据
3. **非空约束**: 确保必要字段不为空
4. **检查约束**: 验证数据有效性（状态值范围等）

### 初始数据

数据库脚本包含以下初始数据：
- 系统管理员账号
- 测试用户和商家账号
- 示例地址、商家、菜品分类和菜品数据
- 便于开发和测试的完整数据集

### 统计视图

#### merchant_stats - 商家统计视图
```sql
-- 包含商家的菜品数量、订单数量、总收入等统计信息
SELECT m.id, m.name, m.rating, COUNT(DISTINCT d.id) as dish_count,
       COUNT(DISTINCT o.id) as order_count, SUM(o.actual_amount) as total_revenue
FROM merchants m
LEFT JOIN dishes d ON m.id = d.merchant_id
LEFT JOIN orders o ON m.id = o.merchant_id
```

#### user_order_stats - 用户订单统计视图
```sql
-- 包含用户的订单数量、总消费金额、最后下单时间等
SELECT u.id, u.username, COUNT(o.id) as order_count,
       SUM(o.actual_amount) as total_spent, MAX(o.created_at) as last_order_time
FROM users u
LEFT JOIN orders o ON u.id = o.user_id
```

### SQL脚本说明

项目根目录下的 `数据库表结构.sql` 文件包含：
- ✅ 完整的数据库表结构定义
- ✅ 合理的索引设计优化查询性能
- ✅ 外键约束保证数据完整性
- ✅ 初始测试数据便于开发调试
- ✅ 统计视图支持业务分析
- ✅ 符合MySQL 8.0+ 语法规范

可以通过以下命令执行：
```bash
mysql -u root -p < 数据库表结构.sql
```

1. **外键约束**: 保证数据关联完整性
2. **唯一性约束**: 防止重复数据
3. **非空约束**: 确保必要字段不为空
4. **检查约束**: 验证数据有效性（状态值范围等）

### 初始数据

数据库脚本包含以下初始数据：
- 系统管理员账号
- 测试用户和商家账号
- 示例地址、商家、菜品分类和菜品数据
- 便于开发和测试的完整数据集

### 统计视图

#### merchant_stats - 商家统计视图
```sql
-- 包含商家的菜品数量、订单数量、总收入等统计信息
SELECT m.id, m.name, m.rating, COUNT(DISTINCT d.id) as dish_count,
       COUNT(DISTINCT o.id) as order_count, SUM(o.actual_amount) as total_revenue
FROM merchants m
LEFT JOIN dishes d ON m.id = d.merchant_id
LEFT JOIN orders o ON m.id = o.merchant_id
```

#### user_order_stats - 用户订单统计视图
```sql
-- 包含用户的订单数量、总消费金额、最后下单时间等
SELECT u.id, u.username, COUNT(o.id) as order_count,
       SUM(o.actual_amount) as total_spent, MAX(o.created_at) as last_order_time
FROM users u
LEFT JOIN orders o ON u.id = o.user_id
```

---

## 🔧 常见问题

### 1. 端口冲突
如果遇到端口占用，可以修改 `application.yml` 中的端口配置。

### 2. 数据库连接
确保 MySQL 服务已启动，数据库配置正确。

### 3. Redis 连接
当前消费者服务的 Redis 配置已暂时禁用，如需启用请取消注释相关配置。

### 4. Nacos 连接
当前 Nacos 配置已暂时禁用，如需启用请取消注释相关配置。

---

## 📈 扩展建议

1. **安全认证**: 集成 JWT 或 OAuth2 进行身份认证
2. **分布式事务**: 使用 Seata 处理跨服务事务
3. **消息队列**: 集成 RocketMQ 或 RabbitMQ 处理异步消息
4. **监控告警**: 集成 Prometheus + Grafana 进行监控
5. **链路追踪**: 集成 Zipkin 或 SkyWalking 进行链路追踪
6. **API文档**: 集成 Swagger 或 Knife4j 自动生成API文档

---

## 👥 联系方式

- **作者**: cmq
- **创建时间**: 2025-09-06
- **版本**: 1.0

---

*本文档会随着项目的更新而持续维护，请关注最新版本。*