# 外卖服务系统 API 接口文档

## 项目概述

这是一个基于 Spring Cloud Alibaba 的微服务外卖系统，包含商家、消费者、订单、网关四个主要模块。

### 技术栈

- **后端框架**: Spring Boot 3.2.5
- **微服务**: Spring Cloud 2023.0.1
- **云原生**: Spring Cloud Alibaba 2023.0.1.0
- **数据库**: MySQL 8.0 + Spring Data JPA
- **缓存**: Redis
- **注册中心**: Nacos
- **API网关**: Spring Cloud Gateway
- **API文档**: SpringDoc OpenAPI 3
- **工具**: Lombok

### 架构设计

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
   │商家数据库 │      │用户数据库 │      │订单数据库 │
   └─────────┘      └─────────┘      └─────────┘
```

## 模块说明

### 1. takeaway-common (公共模块)

**功能**: 提供通用的工具类、实体基类、异常处理等。

**主要组件**:
- `R<T>`: 统一响应结果封装
- `PageQuery`: 分页查询参数
- `PageResult<T>`: 分页结果封装
- `BaseEntity`: 实体基类（包含ID、创建时间、更新时间）
- `BusinessException`: 业务异常类
- `GlobalExceptionHandler`: 全局异常处理器
- `StatusConstants`: 状态常量定义

### 2. merchant (商家服务模块)

**端口**: 8081  
**数据库**: takeaway_merchant  
**Redis库**: 0  

**主要功能**:
- 商家信息管理
- 菜品分类管理
- 菜品管理

**API接口**:

#### 商家管理
- `POST /api/merchants` - 创建商家
- `PUT /api/merchants/{id}` - 更新商家信息
- `GET /api/merchants/{id}` - 获取商家详情
- `GET /api/merchants/user/{userId}` - 根据用户ID获取商家
- `GET /api/merchants` - 分页查询商家
- `GET /api/merchants/active` - 获取所有营业中的商家
- `PATCH /api/merchants/{id}/status` - 更新商家状态
- `DELETE /api/merchants/{id}` - 删除商家

#### 菜品分类管理
- `POST /api/categories` - 创建菜品分类
- `PUT /api/categories/{id}` - 更新菜品分类
- `GET /api/categories/{id}` - 获取分类详情
- `GET /api/categories/merchant/{merchantId}` - 获取商家的分类列表
- `DELETE /api/categories/{id}` - 删除分类

#### 菜品管理
- `POST /api/dishes` - 创建菜品
- `PUT /api/dishes/{id}` - 更新菜品
- `GET /api/dishes/{id}` - 获取菜品详情
- `GET /api/dishes` - 分页查询菜品
- `GET /api/dishes/search` - 搜索菜品
- `GET /api/dishes/recommended/{merchantId}` - 获取推荐菜品
- `PATCH /api/dishes/{id}/status` - 更新菜品状态
- `DELETE /api/dishes/{id}` - 删除菜品

### 3. consumer (消费者服务模块)

**端口**: 8082  
**数据库**: takeaway_consumer  
**Redis库**: 1  

**主要功能**:
- 用户注册、登录
- 用户信息管理
- 用户地址管理

**API接口**:

#### 用户管理
- `POST /api/users/register` - 用户注册
- `POST /api/users/login` - 用户登录
- `GET /api/users/{id}` - 获取用户信息
- `PUT /api/users/{id}` - 更新用户信息
- `PUT /api/users/{id}/password` - 修改密码
- `PATCH /api/users/{id}/status` - 更新用户状态
- `GET /api/users/check/username` - 检查用户名是否存在
- `GET /api/users/check/phone` - 检查手机号是否存在
- `GET /api/users/check/email` - 检查邮箱是否存在

#### 用户地址管理
- `POST /api/addresses` - 创建用户地址
- `PUT /api/addresses/{id}` - 更新用户地址
- `GET /api/addresses/{id}` - 获取地址详情
- `GET /api/addresses/user/{userId}` - 获取用户地址列表
- `GET /api/addresses/user/{userId}/default` - 获取用户默认地址
- `PATCH /api/addresses/{id}/default` - 设置默认地址
- `DELETE /api/addresses/{id}` - 删除地址

### 4. order (订单服务模块)

**端口**: 8083  
**数据库**: takeaway_order  
**Redis库**: 2  

**主要功能**:
- 订单创建与管理
- 订单状态流转
- 订单详情管理

**API接口**:

#### 订单管理
- `POST /api/orders` - 创建订单
- `GET /api/orders/{id}` - 获取订单详情
- `GET /api/orders/no/{orderNo}` - 根据订单号获取订单
- `GET /api/orders` - 分页查询订单
- `POST /api/orders/{id}/pay` - 支付订单
- `POST /api/orders/{id}/accept` - 接单
- `POST /api/orders/{id}/reject` - 拒绝订单
- `POST /api/orders/{id}/delivery` - 开始配送
- `POST /api/orders/{id}/complete` - 完成订单
- `POST /api/orders/{id}/cancel` - 取消订单
- `PATCH /api/orders/{id}/status` - 更新订单状态

### 5. gateway (网关服务模块)

**端口**: 8080  

**主要功能**:
- 统一路由转发
- 跨域处理
- 服务发现
- 负载均衡

**路由配置**:
- `/api/merchants/**` → merchant-service
- `/api/categories/**` → merchant-service  
- `/api/dishes/**` → merchant-service
- `/api/users/**` → consumer-service
- `/api/addresses/**` → consumer-service
- `/api/orders/**` → order-service

## 数据库设计

### 主要表结构

1. **merchants** - 商家表
2. **dishes** - 菜品表  
3. **dish_categories** - 菜品分类表
4. **users** - 用户表
5. **user_addresses** - 用户地址表
6. **orders** - 订单表
7. **order_items** - 订单详情表

## 启动说明

### 环境要求

- JDK 17+
- Maven 3.5+
- MySQL 8.0+
- Redis 6.0+
- Nacos 2.3.0+

### 启动步骤

1. **启动基础服务**
   ```bash
   # 启动 MySQL
   # 启动 Redis
   # 启动 Nacos
   ```

2. **创建数据库**
   ```sql
   CREATE DATABASE takeaway_merchant;
   CREATE DATABASE takeaway_consumer;
   CREATE DATABASE takeaway_order;
   ```

3. **编译项目**
   ```bash
   mvn clean install
   ```

4. **启动微服务** (建议按以下顺序启动)
   ```bash
   # 1. 启动网关服务
   cd gateway && mvn spring-boot:run
   
   # 2. 启动商家服务
   cd merchant && mvn spring-boot:run
   
   # 3. 启动消费者服务
   cd consumer && mvn spring-boot:run
   
   # 4. 启动订单服务
   cd order && mvn spring-boot:run
   ```

### 访问地址

- **API网关**: http://localhost:8080
- **商家服务**: http://localhost:8081
- **消费者服务**: http://localhost:8082
- **订单服务**: http://localhost:8083
- **Nacos控制台**: http://localhost:8848/nacos

### API文档

各服务启动后，可通过以下地址访问 Swagger API 文档：

- **商家服务文档**: http://localhost:8081/swagger-ui.html
- **消费者服务文档**: http://localhost:8082/swagger-ui.html
- **订单服务文档**: http://localhost:8083/swagger-ui.html

## 状态码说明

### 通用状态
- `0` - 禁用/停业/下架
- `1` - 启用/营业/上架

### 订单状态
- `1` - 待付款
- `2` - 待接单
- `3` - 已接单
- `4` - 配送中
- `5` - 已完成
- `6` - 已取消

### 支付状态
- `0` - 未支付
- `1` - 已支付
- `2` - 已退款

### 用户角色
- `1` - 顾客
- `2` - 商家
- `3` - 管理员

## 开发注意事项

1. **数据库配置**: 需要根据实际环境修改各模块的数据库连接配置
2. **Nacos配置**: 需要确保Nacos服务正常运行
3. **Redis配置**: 各模块使用不同的Redis数据库，避免数据冲突
4. **端口配置**: 确保各服务端口不冲突
5. **API调用**: 建议通过网关访问各服务接口，统一路由管理

## 扩展建议

1. **安全认证**: 可集成JWT或OAuth2进行身份认证
2. **分布式事务**: 可使用Seata处理跨服务事务
3. **消息队列**: 可集成RocketMQ或RabbitMQ处理异步消息
4. **监控告警**: 可集成Prometheus + Grafana进行监控
5. **链路追踪**: 可集成Zipkin或SkyWalking进行链路追踪