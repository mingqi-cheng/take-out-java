# 登录与注册API接口文档

## 一、消费者模块

### 1.1 用户注册

**接口地址：** `POST /api/users/register`

**接口说明：** 用户通过填写用户名、密码、手机号等信息完成注册，系统对用户名进行唯一性校验，并对密码进行BCrypt加密存储。

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | string | 是 | 用户名，3-50个字符，只能包含字母、数字和下划线 |
| password | string | 是 | 密码，6-20个字符 |
| phone | string | 否 | 手机号，需符合中国大陆手机号格式 |
| email | string | 否 | 邮箱地址 |
| nickname | string | 否 | 昵称，最长50个字符 |
| role | integer | 否 | 用户角色：1-顾客(默认)、2-商家、3-管理员 |

**请求示例：**
```json
{
  "username": "zhangsan",
  "password": "123456",
  "phone": "13800138001",
  "email": "zhangsan@example.com",
  "nickname": "张三",
  "role": 1
}
```

**响应参数：**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | integer | 状态码，200表示成功 |
| message | string | 提示信息 |
| data | object | 用户信息对象 |
| data.id | integer | 用户ID |
| data.username | string | 用户名 |
| data.phone | string | 手机号 |
| data.email | string | 邮箱 |
| data.nickname | string | 昵称 |
| data.role | integer | 用户角色 |
| data.status | integer | 用户状态：0-禁用、1-正常 |
| data.createdAt | string | 创建时间 |

**响应示例：**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "zhangsan",
    "phone": "13800138001",
    "email": "zhangsan@example.com",
    "nickname": "张三",
    "role": 1,
    "status": 1,
    "createdAt": "2025-01-15T10:30:00"
  }
}
```

**错误码说明：**

| 错误码 | 说明 |
|--------|------|
| 400 | 参数校验失败 |
| 409 | 用户名已存在 |
| 409 | 手机号已存在 |
| 409 | 邮箱已存在 |

---

### 1.2 用户登录

**接口地址：** `POST /api/users/login`

**接口说明：** 用户通过用户名或手机号进行登录，系统验证成功后返回JWT Token，支持Access Token和Refresh Token双Token机制。

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| account | string | 是 | 用户名或手机号 |
| password | string | 是 | 密码 |

**请求示例：**
```json
{
  "account": "zhangsan",
  "password": "123456"
}
```

**响应参数：**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | integer | 状态码，200表示成功 |
| message | string | 提示信息 |
| data | object | 登录响应数据 |
| data.token | string | Access Token，有效期30分钟 |
| data.tokenType | string | Token类型，固定为"Bearer" |
| data.expiresAt | long | Token过期时间戳（毫秒） |
| data.refreshToken | string | Refresh Token，用于刷新Access Token |
| data.userInfo | object | 用户信息 |
| data.userInfo.id | integer | 用户ID |
| data.userInfo.username | string | 用户名 |
| data.userInfo.nickname | string | 昵称 |
| data.userInfo.phone | string | 手机号 |
| data.userInfo.email | string | 邮箱 |
| data.userInfo.gender | integer | 性别：0-未知、1-男、2-女 |
| data.userInfo.role | integer | 用户角色：1-顾客、2-商家、3-管理员 |
| data.userInfo.status | integer | 用户状态 |

**响应示例：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresAt": 1705315800000,
    "refreshToken": "dGhpcyBpcyBhIHJlZnJlc2ggdG9rZW4...",
    "userInfo": {
      "id": 1,
      "username": "zhangsan",
      "nickname": "张三",
      "phone": "13800138001",
      "email": "zhangsan@example.com",
      "gender": 1,
      "role": 1,
      "status": 1
    }
  }
}
```

**错误码说明：**

| 错误码 | 说明 |
|--------|------|
| 400 | 参数校验失败 |
| 401 | 账号或密码错误 |
| 403 | 账号已被禁用 |

---

## 二、商家模块

### 2.1 商家注册

**接口地址：** `POST /api/merchant-register`

**接口说明：** 商家注册采用用户+商家信息同时提交的方式，系统自动创建用户账号并关联商家店铺信息，密码采用BCrypt加密存储。

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| username | string | 是 | 用户名，3-50个字符，只能包含字母、数字和下划线 |
| password | string | 是 | 密码，6-20个字符 |
| phone | string | 否 | 手机号 |
| email | string | 否 | 邮箱地址 |
| nickname | string | 否 | 昵称 |
| merchantName | string | 是 | 商家名称，最长100个字符 |
| merchantDescription | string | 否 | 商家描述，最长1000个字符 |
| merchantPhone | string | 否 | 商家联系电话 |
| merchantAddress | string | 否 | 商家地址，最长255个字符 |
| businessHours | string | 否 | 营业时间，最长100个字符 |
| deliveryFee | decimal | 否 | 配送费，默认为0 |
| minOrderAmount | decimal | 否 | 起送金额，默认为0 |

**请求示例：**
```json
{
  "username": "merchant001",
  "password": "123456",
  "phone": "13900139001",
  "email": "merchant@example.com",
  "nickname": "商家001",
  "merchantName": "张记小炒",
  "merchantDescription": "正宗湘菜馆，味道地道，价格实惠",
  "merchantPhone": "13900139001",
  "merchantAddress": "长沙市天心区解放路100号",
  "businessHours": "09:00-22:00",
  "deliveryFee": 5.00,
  "minOrderAmount": 20.00
}
```

**响应参数：**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | integer | 状态码，200表示成功 |
| message | string | 提示信息 |
| data | object | 商家信息对象 |
| data.id | integer | 商家ID |
| data.userId | integer | 关联用户ID |
| data.name | string | 商家名称 |
| data.description | string | 商家描述 |
| data.phone | string | 联系电话 |
| data.address | string | 商家地址 |
| data.businessHours | string | 营业时间 |
| data.deliveryFee | decimal | 配送费 |
| data.minOrderAmount | decimal | 起送金额 |
| data.status | integer | 商家状态：0-停业、1-营业 |

**响应示例：**
```json
{
  "code": 200,
  "message": "商家注册成功",
  "data": {
    "id": 1,
    "userId": 2,
    "name": "张记小炒",
    "description": "正宗湘菜馆，味道地道，价格实惠",
    "phone": "13900139001",
    "address": "长沙市天心区解放路100号",
    "businessHours": "09:00-22:00",
    "deliveryFee": 5.00,
    "minOrderAmount": 20.00,
    "status": 1
  }
}
```

**错误码说明：**

| 错误码 | 说明 |
|--------|------|
| 400 | 参数校验失败 |
| 409 | 用户名已存在 |
| 409 | 手机号已存在 |
| 409 | 邮箱已存在 |

---

### 2.2 商家登录

**接口地址：** `POST /api/users/login`

**接口说明：** 商家登录复用消费者服务的登录接口，通过role字段区分用户角色。商家使用注册时的用户名/手机号和密码进行登录。

**请求参数：**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| account | string | 是 | 用户名或手机号 |
| password | string | 是 | 密码 |

**请求示例：**
```json
{
  "account": "merchant001",
  "password": "123456"
}
```

**响应参数：**

| 参数名 | 类型 | 说明 |
|--------|------|------|
| code | integer | 状态码，200表示成功 |
| message | string | 提示信息 |
| data | object | 登录响应数据 |
| data.token | string | Access Token |
| data.tokenType | string | Token类型，固定为"Bearer" |
| data.expiresAt | long | Token过期时间戳（毫秒） |
| data.refreshToken | string | Refresh Token |
| data.userInfo | object | 用户信息 |
| data.userInfo.id | integer | 用户ID |
| data.userInfo.username | string | 用户名 |
| data.userInfo.nickname | string | 昵称 |
| data.userInfo.phone | string | 手机号 |
| data.userInfo.role | integer | 用户角色：2-商家 |

**响应示例：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresAt": 1705315800000,
    "refreshToken": "dGhpcyBpcyBhIHJlZnJlc2ggdG9rZW4...",
    "userInfo": {
      "id": 2,
      "username": "merchant001",
      "nickname": "商家001",
      "phone": "13900139001",
      "email": "merchant@example.com",
      "role": 2,
      "status": 1
    }
  }
}
```

**角色判断说明：**

商家登录成功后，响应中的`data.userInfo.role`字段值为2，前端可根据该字段判断用户身份，跳转至商家管理后台。

---

## 三、接口通用说明

### 3.1 请求头规范

除登录、注册等白名单接口外，其他接口需在请求头中携带Token：

```
Authorization: Bearer {accessToken}
```

### 3.2 响应格式规范

所有接口统一返回以下格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 3.3 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权，Token无效或过期 |
| 403 | 禁止访问，权限不足 |
| 404 | 资源不存在 |
| 409 | 资源冲突，如用户名已存在 |
| 500 | 服务器内部错误 |
