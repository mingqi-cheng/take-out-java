# 订单服务API文档

## 1. 概述

订单服务提供订单的全生命周期管理功能，包括创建订单、支付订单、商家接单、配送管理、订单查询等。

## 2. 基础信息

- **服务名称**: order-service
- **基础路径**: `/api/orders`
- **统一响应格式**: 所有接口返回统一的JSON格式

### 2.1 统一响应结构

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

字段说明:
- `code`: 状态码，200表示成功，500表示失败
- `msg`: 响应消息
- `data`: 响应数据

### 2.2 分页查询参数

所有分页查询接口都支持以下参数:

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| page | Integer | 是 | 页码，最小为1 |
| size | Integer | 是 | 每页大小，最小为1 |

### 2.3 订单状态说明

| 状态值 | 状态说明 |
|-------|---------|
| 1 | 待付款 |
| 2 | 待接单 |
| 3 | 已接单 |
| 4 | 配送中 |
| 5 | 已完成 |
| 6 | 已取消 |

### 2.4 支付状态说明

| 状态值 | 状态说明 |
|-------|---------|
| 0 | 未支付 |
| 1 | 已支付 |
| 2 | 已退款 |

## 3. API接口列表

### 3.1 创建订单

**接口地址**: `POST /api/orders`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| userId | Long | 是 | 用户ID |
| addressId | Long | 是 | 地址ID |
| merchantId | Long | 是 | 商家ID |
| items | Array | 是 | 订单项列表 |
| items[].dishId | Long | 是 | 菜品ID |
| items[].name | String | 是 | 菜品名称 |
| items[].price | BigDecimal | 是 | 菜品价格 |
| items[].quantity | Integer | 是 | 数量 |
| totalAmount | BigDecimal | 是 | 订单总金额 |
| deliveryFee | BigDecimal | 是 | 配送费 |
| packagingFee | BigDecimal | 是 | 包装费（存储在discountAmount字段中） |
| remark | String | 否 | 备注 |

**请求示例**:
```json
{
  "userId": 1,
  "addressId": 1,
  "merchantId": 1,
  "items": [
    {
      "dishId": 1,
      "name": "宫保鸡丁",
      "price": 28.00,
      "quantity": 1
    },
    {
      "dishId": 2,
      "name": "可乐",
      "price": 5.00,
      "quantity": 2
    }
  ],
  "totalAmount": 61.00,
  "deliveryFee": 5.00,
  "packagingFee": 3.00,
  "remark": "请尽快配送"
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "订单创建成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20250907001",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "默认商家",
    "totalAmount": 61.00,
    "deliveryFee": 5.00,
    "discountAmount": 3.00,
    "actualAmount": 61.00,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "默认地址",
    "deliveryPhone": "13800138000",
    "deliveryName": "默认收货人",
    "remark": "请尽快配送",
    "createdAt": "2025-09-07T20:25:03",
    "updatedAt": "2025-09-07T20:25:03"
  }
}
```

### 3.2 根据ID获取订单

**接口地址**: `GET /api/orders/{id}`

**请求参数**:
- 路径参数: `id` (订单ID)

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20250907001",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "默认商家",
    "totalAmount": 61.00,
    "deliveryFee": 5.00,
    "discountAmount": 3.00,
    "actualAmount": 61.00,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "默认地址",
    "deliveryPhone": "13800138000",
    "deliveryName": "默认收货人",
    "remark": "请尽快配送",
    "createdAt": "2025-09-07T20:25:03",
    "updatedAt": "2025-09-07T20:25:03"
  }
}
```

### 3.3 根据订单号获取订单

**接口地址**: `GET /api/orders/orderNo/{orderNo}`

**请求参数**:
- 路径参数: `orderNo` (订单号)

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20250907001",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "默认商家",
    "totalAmount": 61.00,
    "deliveryFee": 5.00,
    "discountAmount": 3.00,
    "actualAmount": 61.00,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "默认地址",
    "deliveryPhone": "13800138000",
    "deliveryName": "默认收货人",
    "remark": "请尽快配送",
    "createdAt": "2025-09-07T20:25:03",
    "updatedAt": "2025-09-07T20:25:03"
  }
}
```

### 3.4 分页查询订单

**接口地址**: `GET /api/orders`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| userId | Long | 否 | 用户ID |
| merchantId | Long | 否 | 商家ID |
| status | Integer | 否 | 订单状态 |
| paymentStatus | Integer | 否 | 支付状态 |
| orderNo | String | 否 | 订单号 |
| startTime | String | 否 | 开始时间 (格式: yyyy-MM-dd HH:mm:ss) |
| endTime | String | 否 | 结束时间 (格式: yyyy-MM-dd HH:mm:ss) |
| page | Integer | 是 | 页码 |
| size | Integer | 是 | 每页大小 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "ORD20250907001",
        "userId": 1,
        "merchantId": 1,
        "merchantName": "默认商家",
        "totalAmount": 61.00,
        "deliveryFee": 5.00,
        "discountAmount": 3.00,
        "actualAmount": 61.00,
        "status": 1,
        "paymentStatus": 0,
        "deliveryAddress": "默认地址",
        "deliveryPhone": "13800138000",
        "deliveryName": "默认收货人",
        "remark": "请尽快配送",
        "createdAt": "2025-09-07T20:25:03",
        "updatedAt": "2025-09-07T20:25:03"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 10,
    "pages": 1
  }
}
```

### 3.5 支付订单

**接口地址**: `PUT /api/orders/{id}/pay`

**请求参数**:
- 路径参数: `id` (订单ID)
- 查询参数: `paymentMethod` (支付方式)

**响应示例**:
```json
{
  "code": 200,
  "msg": "支付成功",
  "data": null
}
```

### 3.6 接单

**接口地址**: `PUT /api/orders/{id}/accept`

**请求参数**:
- 路径参数: `id` (订单ID)

**响应示例**:
```json
{
  "code": 200,
  "msg": "接单成功",
  "data": null
}
```

### 3.7 拒绝订单

**接口地址**: `PUT /api/orders/{id}/reject`

**请求参数**:
- 路径参数: `id` (订单ID)
- 查询参数: `reason` (拒绝原因)

**响应示例**:
```json
{
  "code": 200,
  "msg": "拒绝订单成功",
  "data": null
}
```

### 3.8 开始配送

**接口地址**: `PUT /api/orders/{id}/deliver`

**请求参数**:
- 路径参数: `id` (订单ID)

**响应示例**:
```json
{
  "code": 200,
  "msg": "开始配送",
  "data": null
}
```

### 3.9 完成订单

**接口地址**: `PUT /api/orders/{id}/complete`

**请求参数**:
- 路径参数: `id` (订单ID)

**响应示例**:
```json
{
  "code": 200,
  "msg": "订单完成",
  "data": null
}
```

### 3.10 取消订单

**接口地址**: `PUT /api/orders/{id}/cancel`

**请求参数**:
- 路径参数: `id` (订单ID)
- 查询参数: `reason` (取消原因)

**响应示例**:
```json
{
  "code": 200,
  "msg": "订单取消成功",
  "data": null
}
```

### 3.11 更新订单状态

**接口地址**: `PUT /api/orders/{id}/status`

**请求参数**:
- 路径参数: `id` (订单ID)
- 查询参数: `status` (订单状态)

**响应示例**:
```json
{
  "code": 200,
  "msg": "状态更新成功",
  "data": null
}
```

### 3.12 支付宝支付

**接口地址**: `POST /api/orders/alipay/pay/{orderNo}`

**请求参数**:
- 路径参数: `orderNo` (订单号)

**响应示例**:
```
支付宝支付页面HTML表单
```

### 3.13 支付宝异步通知

**接口地址**: `POST /api/orders/alipay/notify`

**请求参数**:
- 支付宝异步通知参数

**响应示例**:
```
success 或 fail
```

### 3.14 支付宝同步返回

**接口地址**: `GET /api/orders/alipay/return`

**请求参数**:
- 支付宝同步返回参数

**响应示例**:
```json
{
  "code": 200,
  "msg": "支付成功",
  "data": null
}
```

### 3.15 查询支付状态

**接口地址**: `GET /api/orders/alipay/status/{orderNo}`

**请求参数**:
- 路径参数: `orderNo` (订单号)

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": true
}
```

## 4. 支付宝支付API

支付宝支付相关接口请参考[支付宝支付API文档](alipay-api.md)

## 5. 错误码说明

| 错误码 | 说明 |
|-------|------|
| 200 | 操作成功 |
| 500 | 操作失败 |

## 6. 注意事项

1. 所有时间字段均使用ISO 8601格式 (yyyy-MM-ddTHH:mm:ss)
2. 订单状态变更需遵循业务流程，不能随意跳转状态
3. 订单创建后需在30分钟内支付，否则系统将自动取消
4. 创建订单时需要提供完整的订单信息，包括金额、配送信息等
5. 包装费存储在discountAmount字段中
6. 支付宝支付使用沙箱环境进行测试
