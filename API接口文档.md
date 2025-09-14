# 外卖服务API接口文档

## 1. 概述

本文档详细描述了外卖服务系统的API接口，包括订单服务、商家服务、支付服务等相关接口。所有接口均遵循RESTful设计规范。

## 2. 公共说明

### 2.1 响应格式
所有接口返回统一的JSON格式：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 2.2 状态码说明
| 状态码 | 说明 |
|-------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 2.3 认证方式
使用JWT Token进行认证，请求头中需包含：
```
Authorization: Bearer <token>
```

## 3. 订单服务接口

### 3.1 创建订单
**接口地址**: `POST /api/orders`  
**请求方式**: POST  
**请求参数**:
```json
{
  "userId": 1,
  "merchantId": 1,
  "merchantName": "测试商家",
  "totalAmount": 50.00,
  "deliveryFee": 5.00,
  "packagingFee": 2.00,
  "remark": "不要辣",
  "deliveryAddress": "北京市朝阳区xxx街道",
  "deliveryPhone": "13800138000",
  "deliveryName": "张三",
  "items": [
    {
      "dishId": 1,
      "name": "宫保鸡丁",
      "price": 25.00,
      "quantity": 1
    }
  ]
}
```
**响应示例**:
```json
{
  "code": 200,
  "message": "订单创建成功",
  "data": {
    "id": 1,
    "orderNo": "ORD1234567890",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "测试商家",
    "totalAmount": 50.00,
    "deliveryFee": 5.00,
    "discountAmount": 2.00,
    "actualAmount": 50.00,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "北京市朝阳区xxx街道",
    "deliveryPhone": "13800138000",
    "deliveryName": "张三",
    "remark": "不要辣",
    "createdAt": "2025-09-14T10:00:00"
  }
}
```

### 3.2 根据订单号获取订单
**接口地址**: `GET /api/orders/orderNo/{orderNo}`  
**请求方式**: GET  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "获取订单成功",
  "data": {
    "id": 1,
    "orderNo": "ORD1234567890",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "测试商家",
    "totalAmount": 50.00,
    "deliveryFee": 5.00,
    "discountAmount": 2.00,
    "actualAmount": 50.00,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "北京市朝阳区xxx街道",
    "deliveryPhone": "13800138000",
    "deliveryName": "张三",
    "remark": "不要辣",
    "createdAt": "2025-09-14T10:00:00"
  }
}
```

### 3.3 根据订单号获取订单详情（包含菜品信息）
**接口地址**: `GET /api/orders/{orderNo}/detail`  
**请求方式**: GET  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "获取订单详情成功",
  "data": {
    "id": 1,
    "orderNo": "ORD1234567890",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "测试商家",
    "totalAmount": 50.00,
    "deliveryFee": 5.00,
    "discountAmount": 2.00,
    "actualAmount": 50.00,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "北京市朝阳区xxx街道",
    "deliveryPhone": "13800138000",
    "deliveryName": "张三",
    "remark": "不要辣",
    "createdAt": "2025-09-14T10:00:00",
    "orderItems": [
      {
        "id": 1,
        "orderId": "ORD1234567890",
        "dishId": 1,
        "dishName": "宫保鸡丁",
        "price": 25.00,
        "quantity": 1,
        "subtotal": 25.00
      }
    ]
  }
}
```

### 3.4 分页查询订单
**接口地址**: `GET /api/orders`  
**请求方式**: GET  
**请求参数**:
- `userId`: 用户ID（可选）
- `merchantId`: 商家ID（可选）
- `status`: 订单状态（可选）
- `page`: 页码，默认1
- `size`: 每页大小，默认10
**响应示例**:
```json
{
  "code": 200,
  "message": "查询订单成功",
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "ORD1234567890",
        "userId": 1,
        "merchantId": 1,
        "merchantName": "测试商家",
        "totalAmount": 50.00,
        "deliveryFee": 5.00,
        "discountAmount": 2.00,
        "actualAmount": 50.00,
        "status": 1,
        "paymentStatus": 0,
        "deliveryAddress": "北京市朝阳区xxx街道",
        "deliveryPhone": "13800138000",
        "deliveryName": "张三",
        "remark": "不要辣",
        "createdAt": "2025-09-14T10:00:00"
      }
    ],
    "total": 1,
    "current": 1,
    "size": 10
  }
}
```

### 3.5 支付订单
**接口地址**: `PUT /api/orders/{orderNo}/pay`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
- `paymentMethod`: 支付方式（如：微信、支付宝、银行卡等）
**响应示例**:
```json
{
  "code": 200,
  "message": "支付成功",
  "data": null
}
```

### 3.6 接单
**接口地址**: `PUT /api/orders/{orderNo}/accept`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "接单成功",
  "data": null
}
```

### 3.7 拒绝订单
**接口地址**: `PUT /api/orders/{orderNo}/reject`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
- `reason`: 拒绝原因
**响应示例**:
```json
{
  "code": 200,
  "message": "拒绝订单成功",
  "data": null
}
```

### 3.8 开始配送
**接口地址**: `PUT /api/orders/{orderNo}/deliver`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "开始配送",
  "data": null
}
```

### 3.9 完成订单
**接口地址**: `PUT /api/orders/{orderNo}/complete`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "订单完成",
  "data": null
}
```

### 3.10 取消订单
**接口地址**: `PUT /api/orders/{orderNo}/cancel`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
- `reason`: 取消原因
**响应示例**:
```json
{
  "code": 200,
  "message": "订单取消成功",
  "data": null
}
```

### 3.11 更新订单状态
**接口地址**: `PUT /api/orders/{orderNo}/status`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
- `status`: 订单状态
**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": null
}
```

## 4. 支付服务接口

### 4.1 发起支付宝支付
**接口地址**: `POST /api/orders/alipay/pay/{orderNo}`  
**请求方式**: POST  
**请求参数**:
- `orderNo`: 订单号
**响应**: 支付宝支付页面HTML表单

### 4.2 支付宝异步通知
**接口地址**: `POST /api/orders/alipay/notify`  
**请求方式**: POST  
**说明**: 支付宝异步通知回调接口

### 4.3 支付宝同步返回
**接口地址**: `GET /api/orders/alipay/return`  
**请求方式**: GET  
**说明**: 支付宝同步返回接口

## 5. 商家服务接口

### 5.1 根据订单号获取订单详情
**接口地址**: `GET /api/merchant/orders/{orderNo}/detail`  
**请求方式**: GET  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "获取订单详情成功",
  "data": {
    "id": 1,
    "orderNo": "ORD1234567890",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "测试商家",
    "totalAmount": 50.00,
    "deliveryFee": 5.00,
    "discountAmount": 2.00,
    "actualAmount": 50.00,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "北京市朝阳区xxx街道",
    "deliveryPhone": "13800138000",
    "deliveryName": "张三",
    "remark": "不要辣",
    "createdAt": "2025-09-14T10:00:00",
    "orderItems": [
      {
        "id": 1,
        "orderId": "ORD1234567890",
        "dishId": 1,
        "dishName": "宫保鸡丁",
        "price": 25.00,
        "quantity": 1,
        "subtotal": 25.00
      }
    ]
  }
}
```

### 5.2 支付订单
**接口地址**: `PUT /api/merchant/orders/{orderNo}/pay`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
- `paymentMethod`: 支付方式
**响应示例**:
```json
{
  "code": 200,
  "message": "支付成功",
  "data": null
}
```

### 5.3 接单
**接口地址**: `PUT /api/merchant/orders/{orderNo}/accept`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "接单成功",
  "data": null
}
```

### 5.4 拒绝订单
**接口地址**: `PUT /api/merchant/orders/{orderNo}/reject`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
- `reason`: 拒绝原因
**响应示例**:
```json
{
  "code": 200,
  "message": "拒绝订单成功",
  "data": null
}
```

### 5.5 开始配送
**接口地址**: `PUT /api/merchant/orders/{orderNo}/deliver`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "开始配送",
  "data": null
}
```

### 5.6 完成订单
**接口地址**: `PUT /api/merchant/orders/{orderNo}/complete`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
**响应示例**:
```json
{
  "code": 200,
  "message": "订单完成",
  "data": null
}
```

### 5.7 取消订单
**接口地址**: `PUT /api/merchant/orders/{orderNo}/cancel`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
- `reason`: 取消原因
**响应示例**:
```json
{
  "code": 200,
  "message": "订单取消成功",
  "data": null
}
```

### 5.8 更新订单状态
**接口地址**: `PUT /api/merchant/orders/{orderNo}/status`  
**请求方式**: PUT  
**请求参数**:
- `orderNo`: 订单号
- `status`: 订单状态
**响应示例**:
```json
{
  "code": 200,
  "message": "状态更新成功",
  "data": null
}
```

## 6. 订单状态说明

| 状态码 | 状态描述 | 说明 |
|-------|---------|------|
| 1 | 待付款 | 订单已创建，等待用户付款 |
| 2 | 待接单 | 用户已付款，等待商家接单 |
| 3 | 已接单 | 商家已接单，准备制作 |
| 4 | 配送中 | 商家已出餐，正在配送 |
| 5 | 已完成 | 订单已完成 |
| 6 | 已取消 | 订单已取消 |

## 7. 支付状态说明

| 状态码 | 状态描述 | 说明 |
|-------|---------|------|
| 0 | 未支付 | 订单未支付 |
| 1 | 已支付 | 订单已支付 |
| 2 | 已退款 | 订单已退款 |

## 8. 错误响应格式

当请求出现错误时，系统会返回以下格式的错误信息：
```json
{
  "code": 400,
  "message": "请求参数错误",
  "data": null
}
```

常见错误码：
| 错误码 | 说明 |
|-------|------|
| 400 | 请求参数错误 |
| 401 | 未授权访问 |
| 403 | 禁止访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 9. 安全说明

1. 所有接口均需通过JWT Token认证
2. 敏感操作需要进行权限验证
3. 数据传输使用HTTPS加密
4. 密码等敏感信息需进行加密存储

## 10. 版本信息

- API版本: v1.0
- 文档版本: 1.0
- 最后更新时间: 2025-09-14