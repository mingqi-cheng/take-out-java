# 订单模块API文档

## 1. 基础信息

**文档版本**: v1.0  
**更新时间**: 2025-09-09  
**服务名称**: 订单服务 (order-service)  
**基础路径**: `/api/orders`  
**通信协议**: HTTP/HTTPS  
**数据格式**: JSON  

## 2. 数据结构说明

### 2.1 Order 订单实体

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |
| orderNo | String | 是 | 订单号 |
| userId | Long | 是 | 用户ID |
| merchantId | Long | 是 | 商家ID |
| merchantName | String | 是 | 商家名称 |
| totalAmount | BigDecimal | 是 | 订单总金额 |
| deliveryFee | BigDecimal | 是 | 配送费 |
| discountAmount | BigDecimal | 是 | 优惠金额 |
| actualAmount | BigDecimal | 是 | 实付金额 |
| status | Integer | 是 | 订单状态: 1-待付款 2-待接单 3-已接单 4-配送中 5-已完成 6-已取消 |
| paymentStatus | Integer | 是 | 支付状态: 0-未支付 1-已支付 2-已退款 |
| paymentMethod | String | 否 | 支付方式: ALIPAY-支付宝 WECHAT-微信 BALANCE-余额 |
| alipayTradeNo | String | 否 | 支付宝交易号 |
| deliveryAddress | String | 是 | 配送地址 |
| deliveryPhone | String | 是 | 收货电话 |
| deliveryName | String | 是 | 收货人姓名 |
| username | String | 否 | 用户名（下单用户的真实姓名） |
| remark | String | 否 | 备注 |
| estimatedDeliveryTime | LocalDateTime | 否 | 预计送达时间 |
| actualDeliveryTime | LocalDateTime | 否 | 实际送达时间 |
| cancelReason | String | 否 | 取消原因 |
| createdAt | LocalDateTime | 是 | 创建时间 |
| updatedAt | LocalDateTime | 是 | 更新时间 |

### 2.2 OrderItem 订单项实体

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单项ID |
| orderId | Long | 是 | 订单ID |
| dishId | Long | 是 | 菜品ID |
| dishName | String | 是 | 菜品名称 |
| dishImage | String | 否 | 菜品图片URL |
| price | BigDecimal | 是 | 单价 |
| quantity | Integer | 是 | 数量 |
| subtotal | BigDecimal | 是 | 小计金额 |
| createdAt | LocalDateTime | 是 | 创建时间 |
| updatedAt | LocalDateTime | 是 | 更新时间 |

### 2.3 CreateOrderDTO 创建订单DTO

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| userId | Long | 是 | 用户ID |
| merchantId | Long | 是 | 商家ID |
| items | List<OrderItemDTO> | 是 | 订单项列表 |
| totalAmount | BigDecimal | 是 | 订单总金额 |
| deliveryFee | BigDecimal | 是 | 配送费 |
| packagingFee | BigDecimal | 是 | 包装费 |
| merchantName | String | 是 | 商家名称 |
| deliveryAddress | String | 是 | 配送地址 |
| deliveryPhone | String | 是 | 收货电话 |
| deliveryName | String | 是 | 收货人姓名 |
| username | String | 否 | 用户名（下单用户的真实姓名） |
| remark | String | 否 | 备注 |

### 2.4 OrderItemDTO 订单项DTO

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| dishId | Long | 是 | 菜品ID |
| name | String | 是 | 菜品名称 |
| price | BigDecimal | 是 | 菜品价格 |
| quantity | Integer | 是 | 数量 |

### 2.5 OrderQueryDTO 订单查询DTO

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| userId | Long | 否 | 用户ID |
| merchantId | Long | 否 | 商家ID |
| status | Integer | 否 | 订单状态 |
| paymentStatus | Integer | 否 | 支付状态 |
| orderNo | String | 否 | 订单号 |
| startTime | LocalDateTime | 否 | 开始时间 |
| endTime | LocalDateTime | 否 | 结束时间 |
| page | Integer | 是 | 页码，默认1 |
| size | Integer | 是 | 每页大小，默认10 |

### 2.6 PageResult 分页结果

| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| records | List<T> | 数据列表 |
| total | Long | 总记录数 |
| page | Integer | 当前页码 |
| size | Integer | 每页大小 |
| pages | Long | 总页数 |

### 2.7 R 统一返回结果

| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| code | Integer | 状态码：200成功，500失败 |
| msg | String | 消息提示 |
| data | T | 响应数据 |

## 3. API接口列表

### 3.1 创建订单

**接口地址**: `POST /api/orders`  
**接口描述**: 创建新的订单  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| createOrderDTO | CreateOrderDTO | 是 | 创建订单DTO |

**请求示例**:
```json
{
  "userId": 1,
  "merchantId": 1,
  "totalAmount": 68.50,
  "deliveryFee": 5.00,
  "packagingFee": 1.50,
  "remark": "不要辣，放门口",
  "merchantName": "张记小炒",
  "deliveryAddress": "湖南省长沙市天心区五一广场123号",
  "deliveryPhone": "13800138001",
  "deliveryName": "张三",
  "username": "张三",
  "items": [
    {
      "dishId": 1,
      "name": "红烧肉",
      "price": 45.00,
      "quantity": 1
    },
    {
      "dishId": 2,
      "name": "青菜",
      "price": 12.00,
      "quantity": 2
    }
  ]
}
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "订单创建成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20250909000001",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "张记小炒",
    "totalAmount": 68.50,
    "deliveryFee": 5.00,
    "discountAmount": 1.50,
    "actualAmount": 68.50,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "湖南省长沙市天心区五一广场123号",
    "deliveryPhone": "13800138001",
    "deliveryName": "张三",
    "username": "张三",
    "remark": "不要辣，放门口",
    "createdAt": "2025-09-09T10:00:00",
    "updatedAt": "2025-09-09T10:00:00"
  }
}
```

### 3.2 根据ID获取订单

**接口地址**: `GET /api/orders/{id}`  
**接口描述**: 根据订单ID获取订单详情  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20250909000001",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "张记小炒",
    "totalAmount": 68.50,
    "deliveryFee": 5.00,
    "discountAmount": 1.50,
    "actualAmount": 68.50,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "湖南省长沙市天心区五一广场123号",
    "deliveryPhone": "13800138001",
    "deliveryName": "张三",
    "username": "张三",
    "remark": "不要辣，放门口",
    "createdAt": "2025-09-09T10:00:00",
    "updatedAt": "2025-09-09T10:00:00"
  }
}
```

### 3.3 根据订单号获取订单

**接口地址**: `GET /api/orders/orderNo/{orderNo}`  
**接口描述**: 根据订单号获取订单详情  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| orderNo | String | 是 | 订单号 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "orderNo": "ORD20250909000001",
    "userId": 1,
    "merchantId": 1,
    "merchantName": "张记小炒",
    "totalAmount": 68.50,
    "deliveryFee": 5.00,
    "discountAmount": 1.50,
    "actualAmount": 68.50,
    "status": 1,
    "paymentStatus": 0,
    "deliveryAddress": "湖南省长沙市天心区五一广场123号",
    "deliveryPhone": "13800138001",
    "deliveryName": "张三",
    "username": "张三",
    "remark": "不要辣，放门口",
    "createdAt": "2025-09-09T10:00:00",
    "updatedAt": "2025-09-09T10:00:00"
  }
}
```

### 3.4 分页查询订单

**接口地址**: `GET /api/orders`  
**接口描述**: 分页查询订单列表  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| userId | Long | 否 | 用户ID |
| merchantId | Long | 否 | 商家ID |
| status | Integer | 否 | 订单状态 |
| paymentStatus | Integer | 否 | 支付状态 |
| orderNo | String | 否 | 订单号 |
| startTime | String | 否 | 开始时间 (格式: 2025-09-09T10:00:00) |
| endTime | String | 否 | 结束时间 (格式: 2025-09-09T10:00:00) |
| page | Integer | 是 | 页码，默认1 |
| size | Integer | 是 | 每页大小，默认10 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "orderNo": "ORD20250909000001",
        "userId": 1,
        "merchantId": 1,
        "merchantName": "张记小炒",
        "totalAmount": 68.50,
        "deliveryFee": 5.00,
        "discountAmount": 1.50,
        "actualAmount": 68.50,
        "status": 1,
        "paymentStatus": 0,
        "deliveryAddress": "湖南省长沙市天心区五一广场123号",
        "deliveryPhone": "13800138001",
        "deliveryName": "张三",
        "username": "张三",
        "remark": "不要辣，放门口",
        "createdAt": "2025-09-09T10:00:00",
        "updatedAt": "2025-09-09T10:00:00"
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
**接口描述**: 更新订单支付状态  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |
| paymentMethod | String | 是 | 支付方式: ALIPAY-支付宝 WECHAT-微信 BALANCE-余额 |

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
**接口描述**: 商家接单  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |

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
**接口描述**: 商家拒绝订单  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |
| reason | String | 是 | 拒绝原因 |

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
**接口描述**: 订单开始配送  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |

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
**接口描述**: 订单完成  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |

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
**接口描述**: 取消订单  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |
| reason | String | 是 | 取消原因 |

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
**接口描述**: 更新订单状态  

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| id | Long | 是 | 订单ID |
| status | Integer | 是 | 订单状态: 1-待付款 2-待接单 3-已接单 4-配送中 5-已完成 6-已取消 |

**响应示例**:
```json
{
  "code": 200,
  "msg": "状态更新成功",
  "data": null
}
```

## 4. 附加信息

### 4.1 订单状态说明

| 状态码 | 状态名称 | 说明 |
| :--- | :--- | :--- |
| 1 | 待付款 | 订单已创建，等待用户支付 |
| 2 | 待接单 | 用户已支付，等待商家接单 |
| 3 | 已接单 | 商家已接单，准备制作 |
| 4 | 配送中 | 商品已制作完成，正在配送 |
| 5 | 已完成 | 订单已完成 |
| 6 | 已取消 | 订单已取消 |

### 4.2 支付状态说明

| 状态码 | 状态名称 | 说明 |
| :--- | :--- | :--- |
| 0 | 未支付 | 订单尚未支付 |
| 1 | 已支付 | 订单已支付 |
| 2 | 已退款 | 订单已退款 |

### 4.3 错误码说明

| 错误码 | 说明 |
| :--- | :--- |
| 200 | 操作成功 |
| 500 | 操作失败 |

### 4.4 注意事项

1. 所有接口请求都需要携带有效的JWT Token进行身份验证
2. 时间格式统一使用ISO 8601标准格式，如：2025-09-09T10:00:00
3. 金额单位为元，保留两位小数
4. 订单创建时配送信息从前端传递，不再通过调用其他服务获取
5. 订单状态变更需遵循业务流程，不能随意跳转状态