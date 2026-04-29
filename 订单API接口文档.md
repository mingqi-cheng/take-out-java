# 订单API接口文档

## 概述

本文档描述了外卖服务系统中订单模块的API接口，包括订单管理、支付、统计等功能。

**基础路径**: `/api/orders`

**统一响应格式**:
```json
{
  "code": 200,      // 状态码：200成功，500失败
  "msg": "操作成功", // 消息提示
  "data": {}        // 响应数据
}
```

---

## 一、订单管理接口

### 1.1 创建订单

**接口地址**: `POST /api/orders`

**接口描述**: 创建新的订单

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 是 | 用户ID |
| merchantId | Long | 是 | 商家ID |
| items | List | 是 | 订单项列表 |
| totalAmount | BigDecimal | 是 | 订单总金额 |
| deliveryFee | BigDecimal | 是 | 配送费 |
| packagingFee | BigDecimal | 是 | 包装费 |
| merchantName | String | 是 | 商家名称 |
| deliveryAddress | String | 是 | 配送地址 |
| deliveryPhone | String | 是 | 收货人电话 |
| deliveryName | String | 是 | 收货人姓名 |
| username | String | 否 | 下单用户姓名 |
| remark | String | 否 | 备注 |

**订单项(items)结构**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dishId | Long | 是 | 菜品ID |
| name | String | 是 | 菜品名称 |
| price | BigDecimal | 是 | 菜品价格 |
| quantity | Integer | 是 | 数量 |

**请求示例**:
```json
{
  "userId": 1,
  "merchantId": 2,
  "items": [
    {
      "dishId": 101,
      "name": "宫保鸡丁",
      "price": 28.00,
      "quantity": 1
    },
    {
      "dishId": 102,
      "name": "鱼香肉丝",
      "price": 26.00,
      "quantity": 2
    }
  ],
  "totalAmount": 80.00,
  "deliveryFee": 5.00,
  "packagingFee": 3.00,
  "merchantName": "美味餐厅",
  "deliveryAddress": "北京市朝阳区xxx街道xxx号",
  "deliveryPhone": "13800138000",
  "deliveryName": "张三",
  "remark": "少放辣"
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "订单创建成功",
  "data": {
    "id": 1,
    "orderNo": "202603210001",
    "userId": 1,
    "merchantId": 2,
    "merchantName": "美味餐厅",
    "totalAmount": 80.00,
    "deliveryFee": 5.00,
    "discountAmount": 3.00,
    "actualAmount": 80.00,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "北京市朝阳区xxx街道xxx号",
    "deliveryPhone": "13800138000",
    "deliveryName": "张三",
    "remark": "少放辣"
  }
}
```

---

### 1.2 根据订单号获取订单

**接口地址**: `GET /api/orders/orderNo/{orderNo}`

**接口描述**: 根据订单号获取订单基本信息

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "202603210001",
    "userId": 1,
    "merchantId": 2,
    "merchantName": "美味餐厅",
    "totalAmount": 80.00,
    "deliveryFee": 5.00,
    "discountAmount": 3.00,
    "actualAmount": 80.00,
    "status": 1,
    "paymentStatus": 0,
    "paymentMethod": null,
    "alipayTradeNo": null,
    "deliveryAddress": "北京市朝阳区xxx街道xxx号",
    "deliveryPhone": "13800138000",
    "deliveryName": "张三",
    "remark": "少放辣",
    "estimatedDeliveryTime": null,
    "actualDeliveryTime": null,
    "cancelReason": null
  }
}
```

---

### 1.3 根据订单号获取订单详情

**接口地址**: `GET /api/orders/{orderNo}/detail`

**接口描述**: 根据订单号获取订单详情（包含菜品信息）

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "202603210001",
    "userId": 1,
    "merchantId": 2,
    "merchantName": "美味餐厅",
    "totalAmount": 80.00,
    "deliveryFee": 5.00,
    "discountAmount": 3.00,
    "actualAmount": 80.00,
    "status": 1,
    "paymentStatus": 0,
    "paymentMethod": null,
    "deliveryAddress": "北京市朝阳区xxx街道xxx号",
    "deliveryPhone": "13800138000",
    "deliveryName": "张三",
    "remark": "少放辣",
    "estimatedDeliveryTime": null,
    "actualDeliveryTime": null,
    "createdAt": "2026-03-21T10:30:00",
    "orderItems": [
      {
        "id": 1,
        "orderId": "202603210001",
        "dishId": 101,
        "dishName": "宫保鸡丁",
        "dishImage": null,
        "price": 28.00,
        "quantity": 1,
        "subtotal": 28.00
      },
      {
        "id": 2,
        "orderId": "202603210001",
        "dishId": 102,
        "dishName": "鱼香肉丝",
        "dishImage": null,
        "price": 26.00,
        "quantity": 2,
        "subtotal": 52.00
      }
    ]
  }
}
```

---

### 1.4 分页查询订单

**接口地址**: `GET /api/orders`

**接口描述**: 分页查询订单列表

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| page | Integer | 是 | 页码（最小为1） |
| size | Integer | 是 | 每页大小（最小为1） |
| userId | Long | 否 | 用户ID |
| merchantId | Long | 否 | 商家ID |
| status | Integer | 否 | 订单状态 |
| paymentStatus | Integer | 否 | 支付状态 |
| orderNo | String | 否 | 订单号 |
| startTime | DateTime | 否 | 开始时间 |
| endTime | DateTime | 否 | 结束时间 |

**订单状态说明**:

| 状态值 | 说明 |
|--------|------|
| 1 | 待付款 |
| 2 | 待接单 |
| 3 | 已接单 |
| 4 | 配送中 |
| 5 | 已完成 |
| 6 | 已取消 |

**支付状态说明**:

| 状态值 | 说明 |
|--------|------|
| 0 | 未支付 |
| 1 | 已支付 |
| 2 | 已退款 |

**请求示例**:
```
GET /api/orders?page=1&size=10&userId=1&status=1
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "202603210001",
        "userId": 1,
        "merchantId": 2,
        "merchantName": "美味餐厅",
        "totalAmount": 80.00,
        "status": 1,
        "paymentStatus": 0
      }
    ],
    "total": 100,
    "page": 1,
    "size": 10
  }
}
```

---

### 1.5 支付订单

**接口地址**: `PUT /api/orders/{orderNo}/pay`

**接口描述**: 更新订单支付状态

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| paymentMethod | String | 是 | 支付方式 |

**请求示例**:
```
PUT /api/orders/202603210001/pay?paymentMethod=alipay
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "支付成功",
  "data": null
}
```

---

### 1.6 接单

**接口地址**: `PUT /api/orders/{orderNo}/accept`

**接口描述**: 商家接单

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "接单成功",
  "data": null
}
```

---

### 1.7 拒绝订单

**接口地址**: `PUT /api/orders/{orderNo}/reject`

**接口描述**: 商家拒绝订单

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| reason | String | 是 | 拒绝原因 |

**请求示例**:
```
PUT /api/orders/202603210001/reject?reason=菜品已售完
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "拒绝订单成功",
  "data": null
}
```

---

### 1.8 开始配送

**接口地址**: `PUT /api/orders/{orderNo}/deliver`

**接口描述**: 订单开始配送

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "开始配送",
  "data": null
}
```

---

### 1.9 完成订单

**接口地址**: `PUT /api/orders/{orderNo}/complete`

**接口描述**: 订单完成

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "订单完成",
  "data": null
}
```

---

### 1.10 取消订单

**接口地址**: `PUT /api/orders/{orderNo}/cancel`

**接口描述**: 取消订单

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| reason | String | 是 | 取消原因 |

**请求示例**:
```
PUT /api/orders/202603210001/cancel?reason=不想买了
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "订单取消成功",
  "data": null
}
```

---

### 1.11 更新订单状态

**接口地址**: `PUT /api/orders/{orderNo}/status`

**接口描述**: 更新订单状态

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| status | Integer | 是 | 订单状态 |

**请求示例**:
```
PUT /api/orders/202603210001/status?status=3
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "状态更新成功",
  "data": null
}
```

---

## 二、支付宝支付接口

### 2.1 发起支付

**接口地址**: `POST /api/orders/alipay/pay/{orderNo}`

**接口描述**: 根据订单号生成支付宝支付页面，返回支付宝支付页面HTML表单

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**响应**: 返回支付宝支付页面HTML表单，自动跳转到支付宝支付页面

---

### 2.2 支付宝异步通知

**接口地址**: `POST /api/orders/alipay/notify`

**接口描述**: 接收支付宝异步通知，处理支付结果（由支付宝服务器调用）

**响应**: 返回 `success` 表示处理成功，`fail` 表示处理失败

---

### 2.3 支付宝同步返回

**接口地址**: `GET /api/orders/alipay/return`

**接口描述**: 处理支付宝同步返回，用户支付后跳转回商户页面

**响应示例**:
```json
{
  "code": 200,
  "msg": "支付成功",
  "data": null
}
```

---

### 2.4 查询支付状态

**接口地址**: `GET /api/orders/alipay/status/{orderNo}`

**接口描述**: 查询指定订单的支付状态

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": true
}
```

---

## 三、支付宝当面付接口

### 3.1 当面付条码支付

**接口地址**: `POST /api/orders/alipay/f2f/pay/{orderNo}`

**接口描述**: 通过用户付款码完成当面付支付

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| orderNo | String | 是 | 订单号 |

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| authCode | String | 是 | 用户付款码 |

**请求示例**:
```
POST /api/orders/alipay/f2f/pay/202603210001?authCode=28763443825664194
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "支付处理成功，请等待最终结果确认",
  "data": null
}
```

**响应码说明**:

| 响应码 | 说明 |
|--------|------|
| 10000 | 支付成功 |
| 10003 | 等待用户付款 |
| 20000 | 支付处理异常 |
| 40004 | 支付失败 |

---

## 四、订单统计接口

### 4.1 获取订单总收入

**接口地址**: `GET /stats/revenue`

**接口描述**: 获取指定时间范围内的订单总收入

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| merchantId | Long | 是 | 商家ID |
| startTime | DateTime | 是 | 开始时间 |
| endTime | DateTime | 是 | 结束时间 |

**请求示例**:
```
GET /stats/revenue?merchantId=2&startTime=2026-03-01T00:00:00&endTime=2026-03-21T23:59:59
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 15000.00
}
```

---

### 4.2 获取订单数量

**接口地址**: `GET /stats/count`

**接口描述**: 获取指定时间范围内的订单数量

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| merchantId | Long | 是 | 商家ID |
| startTime | DateTime | 是 | 开始时间 |
| endTime | DateTime | 是 | 结束时间 |

**请求示例**:
```
GET /stats/count?merchantId=2&startTime=2026-03-01T00:00:00&endTime=2026-03-21T23:59:59
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 150
}
```

---

### 4.3 根据状态获取订单数量

**接口地址**: `GET /stats/count-by-status`

**接口描述**: 根据状态获取订单数量

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| merchantId | Long | 是 | 商家ID |
| status | Integer | 是 | 订单状态 |

**请求示例**:
```
GET /stats/count-by-status?merchantId=2&status=5
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 120
}
```

---

### 4.4 获取热销菜品排行

**接口地址**: `GET /stats/dish-ranking`

**接口描述**: 获取热销菜品排行

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| merchantId | Long | 是 | 商家ID |
| limit | Integer | 是 | 返回记录数 |

**请求示例**:
```
GET /stats/dish-ranking?merchantId=2&limit=10
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "dishId": 101,
      "dishName": "宫保鸡丁",
      "totalSales": 350
    },
    {
      "dishId": 102,
      "dishName": "鱼香肉丝",
      "totalSales": 280
    },
    {
      "dishId": 103,
      "dishName": "麻婆豆腐",
      "totalSales": 220
    }
  ]
}
```

---

### 4.5 获取近7日收入数据

**接口地址**: `GET /stats/daily-revenue`

**接口描述**: 获取近7日收入数据

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| merchantId | Long | 是 | 商家ID |

**请求示例**:
```
GET /stats/daily-revenue?merchantId=2
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "date": "2026-03-15",
      "revenue": 1200.00
    },
    {
      "date": "2026-03-16",
      "revenue": 1500.00
    },
    {
      "date": "2026-03-17",
      "revenue": 1800.00
    },
    {
      "date": "2026-03-18",
      "revenue": 1350.00
    },
    {
      "date": "2026-03-19",
      "revenue": 2100.00
    },
    {
      "date": "2026-03-20",
      "revenue": 1900.00
    },
    {
      "date": "2026-03-21",
      "revenue": 1650.00
    }
  ]
}
```

---

### 4.6 获取近7日订单数据

**接口地址**: `GET /stats/daily-orders`

**接口描述**: 获取近7日订单数据

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| merchantId | Long | 是 | 商家ID |

**请求示例**:
```
GET /stats/daily-orders?merchantId=2
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "date": "2026-03-15",
      "count": 12
    },
    {
      "date": "2026-03-16",
      "count": 15
    },
    {
      "date": "2026-03-17",
      "count": 18
    },
    {
      "date": "2026-03-18",
      "count": 13
    },
    {
      "date": "2026-03-19",
      "count": 21
    },
    {
      "date": "2026-03-20",
      "count": 19
    },
    {
      "date": "2026-03-21",
      "count": 16
    }
  ]
}
```

---

## 五、数据模型

### 5.1 Order 订单实体

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 订单ID |
| orderNo | String | 订单号 |
| userId | Long | 用户ID |
| merchantId | Long | 商家ID |
| merchantName | String | 商家名称 |
| totalAmount | BigDecimal | 订单总金额 |
| deliveryFee | BigDecimal | 配送费 |
| discountAmount | BigDecimal | 优惠金额/包装费 |
| actualAmount | BigDecimal | 实付金额 |
| status | Integer | 订单状态 |
| paymentStatus | Integer | 支付状态 |
| paymentMethod | String | 支付方式 |
| alipayTradeNo | String | 支付宝交易号 |
| deliveryAddress | String | 配送地址 |
| deliveryPhone | String | 收货电话 |
| deliveryName | String | 收货人姓名 |
| remark | String | 备注 |
| estimatedDeliveryTime | DateTime | 预计送达时间 |
| actualDeliveryTime | DateTime | 实际送达时间 |
| cancelReason | String | 取消原因 |

### 5.2 OrderItem 订单项实体

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 订单项ID |
| orderId | String | 订单ID |
| dishId | Long | 菜品ID |
| dishName | String | 菜品名称 |
| dishImage | String | 菜品图片 |
| price | BigDecimal | 单价 |
| quantity | Integer | 数量 |
| subtotal | BigDecimal | 小计 |

---

## 六、错误码说明

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 500 | 操作失败 |

---

## 七、订单状态流转图

```
待付款(1) ──支付成功──> 待接单(2) ──商家接单──> 已接单(3) ──开始配送──> 配送中(4) ──确认收货──> 已完成(5)
    │                    │
    │                    └──商家拒绝──> 已取消(6)
    │
    └──用户取消──> 已取消(6)
```

---

**文档版本**: v1.0  
**更新日期**: 2026-03-21
