# 注册API接口文档

## 1. 基础信息

**文档版本**: v1.0  
**更新时间**: 2025-09-09  
**服务名称**: 用户服务 (user-service)、商家服务 (merchant-service)  
**基础路径**: 
- 消费者注册: `/api/users/register`
- 商家注册: `/api/merchant-register`

## 2. 数据结构说明

### 2.1 UserRegisterDTO 消费者注册DTO

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | String | 是 | 用户名，3-50个字符，只能包含字母、数字和下划线 |
| password | String | 是 | 密码，6-20个字符 |
| phone | String | 否 | 手机号，符合手机号格式 |
| email | String | 否 | 邮箱，符合邮箱格式 |
| nickname | String | 否 | 昵称，最多50个字符 |
| role | Integer | 否 | 用户角色：1-顾客（默认），2-商家，3-管理员 |

### 2.2 MerchantRegisterDTO 商家注册DTO

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | String | 是 | 用户名，3-50个字符，只能包含字母、数字和下划线 |
| password | String | 是 | 密码，6-20个字符 |
| phone | String | 否 | 手机号，符合手机号格式 |
| email | String | 否 | 邮箱，符合邮箱格式 |
| nickname | String | 否 | 昵称，最多50个字符 |
| merchantName | String | 是 | 商家名称，最多100个字符 |
| merchantDescription | String | 否 | 商家描述，最多1000个字符 |
| merchantPhone | String | 否 | 商家联系电话，符合手机号格式 |
| merchantAddress | String | 否 | 商家地址，最多255个字符 |
| businessHours | String | 否 | 营业时间，最多100个字符 |
| deliveryFee | BigDecimal | 否 | 配送费，默认0 |
| minOrderAmount | BigDecimal | 否 | 起送金额，默认0 |

### 2.3 User 用户实体

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 用户ID |
| username | String | 是 | 用户名 |
| password | String | 是 | 加密后的密码 |
| phone | String | 否 | 手机号 |
| email | String | 否 | 邮箱 |
| nickname | String | 否 | 昵称 |
| avatarUrl | String | 否 | 头像URL |
| gender | Integer | 否 | 性别：0-未知，1-男，2-女 |
| birthday | LocalDate | 否 | 生日 |
| role | Integer | 是 | 角色：1-顾客，2-商家，3-管理员 |
| status | Integer | 是 | 状态：0-禁用，1-正常 |
| lastLoginAt | LocalDateTime | 否 | 最后登录时间 |
| createdAt | LocalDateTime | 是 | 创建时间 |
| updatedAt | LocalDateTime | 是 | 更新时间 |

### 2.4 Merchant 商家实体

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 商家ID |
| userId | Long | 是 | 关联用户ID |
| name | String | 是 | 商家名称 |
| description | String | 否 | 商家描述 |
| logoUrl | String | 否 | 商家Logo URL |
| coverUrl | String | 否 | 封面图片URL |
| phone | String | 否 | 联系电话 |
| address | String | 否 | 商家地址 |
| latitude | BigDecimal | 否 | 纬度 |
| longitude | BigDecimal | 否 | 经度 |
| businessHours | String | 否 | 营业时间 |
| deliveryFee | BigDecimal | 否 | 配送费 |
| minOrderAmount | BigDecimal | 否 | 起送金额 |
| rating | BigDecimal | 否 | 评分 |
| status | Integer | 是 | 状态：0-停业，1-营业 |
| createdAt | LocalDateTime | 是 | 创建时间 |
| updatedAt | LocalDateTime | 是 | 更新时间 |

### 2.5 R 统一返回结果

| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| code | Integer | 状态码：200成功，500失败 |
| msg | String | 消息提示 |
| data | T | 响应数据 |

## 3. API接口列表

### 3.1 消费者注册

**接口地址**: `POST /api/users/register`  
**接口描述**: 消费者用户注册  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| registerDTO | UserRegisterDTO | 是 | 消费者注册信息 |

**请求示例**:
```json
{
  "username": "customer123",
  "password": "password123",
  "phone": "13800138001",
  "email": "customer@example.com",
  "nickname": "张三",
  "role": 1
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "注册成功",
  "data": {
    "id": 1001,
    "username": "customer123",
    "password": "$2a$10$...",
    "phone": "13800138001",
    "email": "customer@example.com",
    "nickname": "张三",
    "avatarUrl": null,
    "gender": 0,
    "birthday": null,
    "role": 1,
    "status": 1,
    "lastLoginAt": null,
    "createdAt": "2025-09-09T10:00:00",
    "updatedAt": "2025-09-09T10:00:00"
  }
}
```

### 3.2 商家注册

**接口地址**: `POST /api/merchant-register`  
**接口描述**: 商家用户注册  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| registerDTO | MerchantRegisterDTO | 是 | 商家注册信息 |

**请求示例**:
```json
{
  "username": "merchant123",
  "password": "password123",
  "phone": "13800138002",
  "email": "merchant@example.com",
  "nickname": "李四",
  "merchantName": "张记小炒",
  "merchantDescription": "正宗湘菜馆，味道地道，价格实惠",
  "merchantPhone": "0731-12345678",
  "merchantAddress": "长沙市天心区解放路100号",
  "businessHours": "09:00-22:00",
  "deliveryFee": 5.00,
  "minOrderAmount": 20.00
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "商家注册成功",
  "data": {
    "id": 2001,
    "userId": 1002,
    "name": "张记小炒",
    "description": "正宗湘菜馆，味道地道，价格实惠",
    "logoUrl": null,
    "coverUrl": null,
    "phone": "0731-12345678",
    "address": "长沙市天心区解放路100号",
    "latitude": null,
    "longitude": null,
    "businessHours": "09:00-22:00",
    "deliveryFee": 5.00,
    "minOrderAmount": 20.00,
    "rating": 0.00,
    "status": 1,
    "createdAt": "2025-09-09T10:00:00",
    "updatedAt": "2025-09-09T10:00:00"
  }
}
```

### 3.3 验证用户信息

**接口地址**: `GET /api/merchant-register/validate`  
**接口描述**: 验证用户信息是否可用  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| username | String | 否 | 用户名 |
| phone | String | 否 | 手机号 |
| email | String | 否 | 邮箱 |

**请求示例**:
```
GET /api/merchant-register/validate?username=merchant123&phone=13800138002
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "信息可用",
  "data": true
}
```

## 4. 注册流程说明

### 4.1 消费者注册流程

1. 用户通过 `/api/users/register` 接口提交注册信息
2. 系统验证用户名、手机号、邮箱是否已存在
3. 创建用户账户，设置角色为顾客（role=1）
4. 返回注册成功的用户信息

### 4.2 商家注册流程

1. 用户通过 `/api/merchant-register` 接口提交注册信息
2. 系统验证用户名、手机号、邮箱是否已存在
3. 创建用户账户，设置角色为商家（role=2）
4. 创建商家信息，关联用户ID
5. 返回注册成功的商家信息

## 5. 注意事项

1. 用户名、手机号、邮箱在系统中必须唯一
2. 商家注册会同时创建用户账户和商家信息
3. 消费者注册只创建用户账户
4. 密码在存储时会进行BCrypt加密处理
5. 所有接口请求都需要进行参数验证
6. 注册成功后用户状态默认为启用（status=1）
7. 商家注册成功后商家状态默认为营业（status=1）