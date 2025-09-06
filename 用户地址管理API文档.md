# 用户地址管理API文档

## 系统信息

- **服务名称**: 消费者服务 (Consumer Service)
- **服务端口**: 8082
- **网关路由**: http://localhost:8080/api/addresses
- **直接访问**: http://localhost:8082/api/addresses
- **版本**: 1.0
- **最后更新**: 2025-09-06

## 概述

用户地址管理API提供完整的用户地址CRUD操作，包括地址创建、修改、查询、删除，以及默认地址管理功能。支持地理坐标信息存储，适用于外卖配送场景。

## 技术规范

- **认证方式**: 暂无（待实现）
- **数据格式**: JSON
- **字符编码**: UTF-8
- **HTTP状态码**: 遵循RESTful标准
- **响应格式**: 统一使用R类封装

## 接口列表

### 1. 创建用户地址

**接口描述**: 为用户创建新的收货地址

- **URL**: `/api/addresses`
- **方法**: `POST`
- **Content-Type**: `application/json`

#### 请求参数

| 参数名 | 类型 | 必填 | 描述 | 验证规则 |
|--------|------|------|------|----------|
| userId | Long | 是 | 用户ID | 不能为空 |
| name | String | 是 | 收货人姓名 | 不能为空，最大长度50 |
| phone | String | 是 | 联系电话 | 手机号格式：^1[3-9]\\d{9}$ |
| province | String | 否 | 省份 | 最大长度50 |
| city | String | 否 | 城市 | 最大长度50 |
| district | String | 否 | 区县 | 最大长度50 |
| detail | String | 是 | 详细地址 | 不能为空，最大长度255 |
| latitude | BigDecimal | 否 | 纬度 | 范围：-90到90 |
| longitude | BigDecimal | 否 | 经度 | 范围：-180到180 |
| isDefault | Boolean | 否 | 是否默认地址 | 默认false |
| tag | String | 否 | 地址标签 | 最大长度20，如"家"、"公司" |

#### 请求示例

```json
{
  "userId": 1,
  "name": "张三",
  "phone": "13800138000",
  "province": "北京市",
  "city": "北京市",
  "district": "朝阳区",
  "detail": "某某小区1号楼101室",
  "latitude": 39.908823,
  "longitude": 116.397470,
  "isDefault": true,
  "tag": "家"
}
```

#### 响应格式

```json
{
  "code": 200,
  "msg": "地址创建成功",
  "data": {
    "id": 1,
    "userId": 1,
    "name": "张三",
    "phone": "13800138000",
    "province": "北京市",
    "city": "北京市",
    "district": "朝阳区",
    "detail": "某某小区1号楼101室",
    "latitude": 39.908823,
    "longitude": 116.397470,
    "isDefault": true,
    "tag": "家",
    "createdAt": "2025-09-06T15:30:00",
    "updatedAt": "2025-09-06T15:30:00"
  }
}
```

### 2. 更新用户地址

**接口描述**: 更新指定ID的用户地址信息

- **URL**: `/api/addresses/{id}`
- **方法**: `PUT`
- **Content-Type**: `application/json`

#### 路径参数

| 参数名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 地址ID |

#### 请求参数

同创建地址接口，所有字段均可更新。

#### 请求示例

```json
{
  "userId": 1,
  "name": "张三",
  "phone": "13900139000",
  "province": "北京市",
  "city": "北京市",
  "district": "海淀区",
  "detail": "某某大厦A座2001室",
  "latitude": 39.958823,
  "longitude": 116.307470,
  "isDefault": false,
  "tag": "公司"
}
```

#### 响应格式

```json
{
  "code": 200,
  "msg": "地址更新成功",
  "data": {
    "id": 1,
    "userId": 1,
    "name": "张三",
    "phone": "13900139000",
    "province": "北京市",
    "city": "北京市",
    "district": "海淀区",
    "detail": "某某大厦A座2001室",
    "latitude": 39.958823,
    "longitude": 116.307470,
    "isDefault": false,
    "tag": "公司",
    "createdAt": "2025-09-06T15:30:00",
    "updatedAt": "2025-09-06T15:35:00"
  }
}
```

### 3. 根据ID获取地址

**接口描述**: 根据地址ID获取单个地址详情

- **URL**: `/api/addresses/{id}`
- **方法**: `GET`

#### 路径参数

| 参数名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 地址ID |

#### 请求示例

```
GET /api/addresses/1
```

#### 响应格式

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "userId": 1,
    "name": "张三",
    "phone": "13800138000",
    "province": "北京市",
    "city": "北京市",
    "district": "朝阳区",
    "detail": "某某小区1号楼101室",
    "latitude": 39.908823,
    "longitude": 116.397470,
    "isDefault": true,
    "tag": "家",
    "createdAt": "2025-09-06T15:30:00",
    "updatedAt": "2025-09-06T15:30:00"
  }
}
```

### 4. 根据用户ID获取地址列表

**接口描述**: 获取指定用户的所有地址，按默认地址优先、创建时间倒序排列

- **URL**: `/api/addresses/user/{userId}`
- **方法**: `GET`

#### 路径参数

| 参数名 | 类型 | 描述 |
|--------|------|------|
| userId | Long | 用户ID |

#### 请求示例

```
GET /api/addresses/user/1
```

#### 响应格式

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "id": 1,
      "userId": 1,
      "name": "张三",
      "phone": "13800138000",
      "province": "北京市",
      "city": "北京市",
      "district": "朝阳区",
      "detail": "某某小区1号楼101室",
      "latitude": 39.908823,
      "longitude": 116.397470,
      "isDefault": true,
      "tag": "家",
      "createdAt": "2025-09-06T15:30:00",
      "updatedAt": "2025-09-06T15:30:00"
    },
    {
      "id": 2,
      "userId": 1,
      "name": "张三",
      "phone": "13800138000",
      "province": "北京市",
      "city": "北京市",
      "district": "海淀区",
      "detail": "某某大厦A座2001室",
      "latitude": 39.958823,
      "longitude": 116.307470,
      "isDefault": false,
      "tag": "公司",
      "createdAt": "2025-09-06T15:32:00",
      "updatedAt": "2025-09-06T15:32:00"
    }
  ]
}
```

### 5. 获取用户默认地址

**接口描述**: 获取指定用户的默认地址

- **URL**: `/api/addresses/user/{userId}/default`
- **方法**: `GET`

#### 路径参数

| 参数名 | 类型 | 描述 |
|--------|------|------|
| userId | Long | 用户ID |

#### 请求示例

```
GET /api/addresses/user/1/default
```

#### 响应格式

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "userId": 1,
    "name": "张三",
    "phone": "13800138000",
    "province": "北京市",
    "city": "北京市",
    "district": "朝阳区",
    "detail": "某某小区1号楼101室",
    "latitude": 39.908823,
    "longitude": 116.397470,
    "isDefault": true,
    "tag": "家",
    "createdAt": "2025-09-06T15:30:00",
    "updatedAt": "2025-09-06T15:30:00"
  }
}
```

### 6. 设置默认地址

**接口描述**: 将指定地址设为用户的默认地址

- **URL**: `/api/addresses/{id}/default`
- **方法**: `PUT`

#### 路径参数

| 参数名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 地址ID |

#### 查询参数

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |

#### 请求示例

```
PUT /api/addresses/2/default?userId=1
```

#### 响应格式

```json
{
  "code": 200,
  "msg": "默认地址设置成功",
  "data": null
}
```

### 7. 删除地址

**接口描述**: 删除指定ID的地址

- **URL**: `/api/addresses/{id}`
- **方法**: `DELETE`

#### 路径参数

| 参数名 | 类型 | 描述 |
|--------|------|------|
| id | Long | 地址ID |

#### 查询参数

| 参数名 | 类型 | 必填 | 描述 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID（用于权限验证） |

#### 请求示例

```
DELETE /api/addresses/2?userId=1
```

#### 响应格式

```json
{
  "code": 200,
  "msg": "地址删除成功",
  "data": null
}
```

## 数据结构说明

### UserAddress 实体类

| 字段名 | 类型 | 描述 | 约束 |
|--------|------|------|------|
| id | Long | 地址ID | 主键，自增 |
| userId | Long | 用户ID | 外键，关联用户表 |
| name | String | 收货人姓名 | 最大50字符 |
| phone | String | 联系电话 | 手机号格式 |
| province | String | 省份 | 最大50字符 |
| city | String | 城市 | 最大50字符 |
| district | String | 区县 | 最大50字符 |
| detail | String | 详细地址 | 最大255字符，不能为空 |
| latitude | BigDecimal | 纬度 | 范围：-90到90 |
| longitude | BigDecimal | 经度 | 范围：-180到180 |
| isDefault | Boolean | 是否默认地址 | 默认false |
| tag | String | 地址标签 | 最大20字符 |
| createdAt | Timestamp | 创建时间 | 自动生成 |
| updatedAt | Timestamp | 更新时间 | 自动更新 |

### 统一响应格式 R<T>

| 字段名 | 类型 | 描述 |
|--------|------|------|
| code | Integer | 状态码，200成功，500失败 |
| msg | String | 消息提示 |
| data | T | 响应数据，泛型 |

## 错误码说明

| 状态码 | 描述 | 说明 |
|--------|------|------|
| 200 | 成功 | 请求处理成功 |
| 400 | 参数错误 | 请求参数验证失败 |
| 404 | 资源不存在 | 地址不存在 |
| 500 | 服务器错误 | 内部错误 |

### 常见业务异常

| 错误消息 | 原因 | 解决方案 |
|----------|------|----------|
| "地址数量已达上限，最多支持20个地址" | 用户地址超过限制 | 删除不需要的地址后重试 |
| "无权限修改此地址" | 地址不属于当前用户 | 检查用户ID和地址归属 |
| "地址不存在" | 地址ID无效 | 检查地址ID是否正确 |
| "未设置默认地址" | 用户没有默认地址 | 先创建地址或设置默认地址 |

## 业务规则

1. **地址数量限制**: 每个用户最多支持20个地址
2. **默认地址**: 用户只能有一个默认地址，设置新的默认地址时会清除原有标记
3. **首个地址**: 用户的第一个地址会自动设为默认地址
4. **删除默认地址**: 删除默认地址后，系统会自动将第一个地址设为默认
5. **权限控制**: 用户只能操作自己的地址

## 测试示例

### 使用 curl 测试

#### 1. 创建地址
```bash
curl -X POST "http://localhost:8080/api/addresses" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "name": "张三",
    "phone": "13800138000",
    "province": "北京市",
    "city": "北京市",
    "district": "朝阳区",
    "detail": "某某小区1号楼101室",
    "latitude": 39.908823,
    "longitude": 116.397470,
    "isDefault": true,
    "tag": "家"
  }'
```

#### 2. 获取用户地址列表
```bash
curl -X GET "http://localhost:8080/api/addresses/user/1"
```

#### 3. 设置默认地址
```bash
curl -X PUT "http://localhost:8080/api/addresses/1/default?userId=1"
```

#### 4. 删除地址
```bash
curl -X DELETE "http://localhost:8080/api/addresses/1?userId=1"
```

### 使用 Postman 测试

1. **导入环境变量**
   - `baseUrl`: http://localhost:8080
   - `userId`: 1

2. **创建测试集合**
   - 新建Collection: "用户地址管理API"
   - 添加上述7个接口的测试请求
   - 配置预执行脚本设置动态参数

## 注意事项

1. **坐标精度**: 纬度经度建议保留6位小数，满足米级精度要求
2. **手机号验证**: 仅支持中国大陆手机号格式
3. **地址标签**: 建议使用"家"、"公司"、"学校"等常见标签
4. **并发处理**: 设置默认地址时采用事务保证数据一致性
5. **性能优化**: 地址列表查询已按默认地址和创建时间排序

## 版本更新记录

| 版本 | 日期 | 更新内容 |
|------|------|----------|
| 1.0 | 2025-09-06 | 初版发布，包含完整的地址管理功能 |