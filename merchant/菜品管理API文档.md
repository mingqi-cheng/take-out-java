# 商家菜品管理API文档

## 1. 基础信息

- **服务名称**：商家服务 (merchant-service)
- **基础路径**：`/api`
- **数据格式**：JSON
- **统一响应格式**：[R.java](file:///d:/idea/take-away-service/takeaway-common/src/main/java/com/cmq/vo/R.java)

## 2. 数据结构说明

### 2.1 菜品实体 (Dish)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 菜品ID |
| merchantId | Long | 商家ID |
| categoryId | Long | 分类ID |
| name | String | 菜品名称 |
| description | String | 菜品描述 |
| imageUrl | String | 菜品图片 |
| price | BigDecimal | 价格 |
| originalPrice | BigDecimal | 原价 |
| unit | String | 单位 |
| stock | Integer | 库存，-1表示无限 |
| salesCount | Integer | 销量 |
| rating | BigDecimal | 评分 |
| isRecommended | Boolean | 是否推荐 |
| status | Integer | 状态: 0-下架 1-上架 |
| sortOrder | Integer | 排序 |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 更新时间 |

### 2.2 菜品分类实体 (DishCategory)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 分类ID |
| merchantId | Long | 商家ID |
| name | String | 分类名称 |
| description | String | 分类描述 |
| sortOrder | Integer | 排序 |
| status | Integer | 状态: 0-禁用 1-启用 |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 更新时间 |

## 3. API接口列表

### 3.1 菜品管理接口

#### 1. 创建菜品

- **接口地址**：`POST /api/dishes`
- **请求参数**：DishDTO

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 否 | 菜品ID |
| merchantId | Long | 是 | 商家ID |
| categoryId | Long | 否 | 分类ID |
| name | String | 是 | 菜品名称，最大100字符 |
| description | String | 否 | 菜品描述，最大1000字符 |
| imageUrl | String | 否 | 菜品图片 |
| price | BigDecimal | 是 | 价格，必须大于0 |
| originalPrice | BigDecimal | 否 | 原价，必须大于0 |
| unit | String | 否 | 单位，最大20字符 |
| stock | Integer | 否 | 库存，-1表示无限 |
| isRecommended | Boolean | 否 | 是否推荐 |
| status | Integer | 否 | 状态: 0-下架 1-上架 |
| sortOrder | Integer | 否 | 排序，不能为负数 |

- **请求示例**：
```json
{
  "merchantId": 1,
  "categoryId": 1,
  "name": "宫保鸡丁",
  "description": "经典川菜，酸甜可口",
  "price": 28.00,
  "originalPrice": 32.00,
  "stock": 50,
  "isRecommended": true
}
```

- **响应示例**：
```json
{
  "code": 200,
  "msg": "菜品创建成功",
  "data": {
    "id": 1,
    "merchantId": 1,
    "categoryId": 1,
    "name": "宫保鸡丁",
    "description": "经典川菜，酸甜可口",
    "imageUrl": null,
    "price": 28.00,
    "originalPrice": 32.00,
    "unit": "份",
    "stock": 50,
    "salesCount": 0,
    "rating": 0,
    "isRecommended": true,
    "status": 1,
    "sortOrder": 0,
    "createdAt": "2025-09-12T10:00:00",
    "updatedAt": "2025-09-12T10:00:00"
  }
}
```

#### 2. 更新菜品

- **接口地址**：`PUT /api/dishes/{id}`
- **请求参数**：
  - 路径参数：[id](file://d:\idea\take-away-service\takeaway-common\src\main\java\com\cmq\entity\BaseEntity.java#L19-L20) (菜品ID)
  - Body参数：DishDTO

- **响应示例**：
```json
{
  "code": 200,
  "msg": "菜品更新成功",
  "data": {
    "id": 1,
    "merchantId": 1,
    "categoryId": 1,
    "name": "宫保鸡丁",
    "description": "经典川菜，酸甜可口，今日特价",
    "imageUrl": null,
    "price": 25.00,
    "originalPrice": 32.00,
    "unit": "份",
    "stock": 49,
    "salesCount": 1,
    "rating": 4.8,
    "isRecommended": true,
    "status": 1,
    "sortOrder": 0,
    "createdAt": "2025-09-12T10:00:00",
    "updatedAt": "2025-09-12T11:00:00"
  }
}
```

#### 3. 根据ID获取菜品

- **接口地址**：`GET /api/dishes/{id}`
- **请求参数**：路径参数 [id](file://d:\idea\take-away-service\takeaway-common\src\main\java\com\cmq\entity\BaseEntity.java#L19-L20) (菜品ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "merchantId": 1,
    "categoryId": 1,
    "name": "宫保鸡丁",
    "description": "经典川菜，酸甜可口",
    "imageUrl": null,
    "price": 28.00,
    "originalPrice": 32.00,
    "unit": "份",
    "stock": 50,
    "salesCount": 0,
    "rating": 0,
    "isRecommended": true,
    "status": 1,
    "sortOrder": 0,
    "createdAt": "2025-09-12T10:00:00",
    "updatedAt": "2025-09-12T10:00:00"
  }
}
```

#### 4. 分页查询商家菜品

- **接口地址**：`GET /api/dishes`
- **请求参数**：

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| merchantId | Long | 是 | 商家ID |
| page | Integer | 否 | 页码，默认1 |
| size | Integer | 否 | 每页大小，默认10 |
| categoryId | Long | 否 | 分类ID |
| keyword | String | 否 | 搜索关键词 |

- **响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "records": [
      {
        "id": 1,
        "merchantId": 1,
        "categoryId": 1,
        "name": "宫保鸡丁",
        "description": "经典川菜，酸甜可口",
        "imageUrl": null,
        "price": 28.00,
        "originalPrice": 32.00,
        "unit": "份",
        "stock": 50,
        "salesCount": 0,
        "rating": 0,
        "isRecommended": true,
        "status": 1,
        "sortOrder": 0,
        "createdAt": "2025-09-12T10:00:00",
        "updatedAt": "2025-09-12T10:00:00"
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  }
}
```

#### 5. 根据分类ID查询菜品

- **接口地址**：`GET /api/dishes/category/{categoryId}`
- **请求参数**：路径参数 [categoryId](file://d:\idea\take-away-service\merchant\src\main\java\com\cmq\entity\Dish.java#L28-L28) (分类ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "id": 1,
      "merchantId": 1,
      "categoryId": 1,
      "name": "宫保鸡丁",
      "description": "经典川菜，酸甜可口",
      "imageUrl": null,
      "price": 28.00,
      "originalPrice": 32.00,
      "unit": "份",
      "stock": 50,
      "salesCount": 0,
      "rating": 0,
      "isRecommended": true,
      "status": 1,
      "sortOrder": 0,
      "createdAt": "2025-09-12T10:00:00",
      "updatedAt": "2025-09-12T10:00:00"
    }
  ]
}
```

#### 6. 获取推荐菜品

- **接口地址**：`GET /api/dishes/recommended`
- **请求参数**：查询参数 [merchantId](file://d:\idea\take-away-service\merchant\src\main\java\com\cmq\entity\Dish.java#L23-L23) (商家ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "id": 1,
      "merchantId": 1,
      "categoryId": 1,
      "name": "宫保鸡丁",
      "description": "经典川菜，酸甜可口",
      "imageUrl": null,
      "price": 28.00,
      "originalPrice": 32.00,
      "unit": "份",
      "stock": 50,
      "salesCount": 0,
      "rating": 0,
      "isRecommended": true,
      "status": 1,
      "sortOrder": 0,
      "createdAt": "2025-09-12T10:00:00",
      "updatedAt": "2025-09-12T10:00:00"
    }
  ]
}
```

#### 7. 上架菜品

- **接口地址**：`PUT /api/dishes/{id}/enable`
- **请求参数**：路径参数 [id](file://d:\idea\take-away-service\takeaway-common\src\main\java\com\cmq\entity\BaseEntity.java#L19-L20) (菜品ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "菜品上架成功",
  "data": null
}
```

#### 8. 下架菜品

- **接口地址**：`PUT /api/dishes/{id}/disable`
- **请求参数**：路径参数 [id](file://d:\idea\take-away-service\takeaway-common\src\main\java\com\cmq\entity\BaseEntity.java#L19-L20) (菜品ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "菜品下架成功",
  "data": null
}
```

#### 9. 删除菜品

- **接口地址**：`DELETE /api/dishes/{id}`
- **请求参数**：路径参数 [id](file://d:\idea\take-away-service\takeaway-common\src\main\java\com\cmq\entity\BaseEntity.java#L19-L20) (菜品ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "菜品删除成功",
  "data": null
}
```

#### 10. 统计商家菜品数量

- **接口地址**：`GET /api/dishes/count`
- **请求参数**：查询参数 [merchantId](file://d:\idea\take-away-service\merchant\src\main\java\com\cmq\entity\Dish.java#L23-L23) (商家ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": 15
}
```

### 3.2 菜品分类管理接口

#### 1. 创建分类

- **接口地址**：`POST /api/categories`
- **请求参数**：DishCategoryDTO

| 字段名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 否 | 分类ID |
| merchantId | Long | 是 | 商家ID |
| name | String | 是 | 分类名称，最大50字符 |
| description | String | 否 | 分类描述，最大255字符 |
| sortOrder | Integer | 否 | 排序，不能为负数 |
| status | Integer | 否 | 状态: 0-禁用 1-启用 |

- **请求示例**：
```json
{
  "merchantId": 1,
  "name": "川菜系列",
  "description": "正宗川菜菜品",
  "sortOrder": 1
}
```

- **响应示例**：
```json
{
  "code": 200,
  "msg": "分类创建成功",
  "data": {
    "id": 1,
    "merchantId": 1,
    "name": "川菜系列",
    "description": "正宗川菜菜品",
    "sortOrder": 1,
    "status": 1,
    "createdAt": "2025-09-12T10:00:00",
    "updatedAt": "2025-09-12T10:00:00"
  }
}
```

#### 2. 更新分类

- **接口地址**：`PUT /api/categories/{id}`
- **请求参数**：
  - 路径参数：[id](file://d:\idea\take-away-service\takeaway-common\src\main\java\com\cmq\entity\BaseEntity.java#L19-L20) (分类ID)
  - Body参数：DishCategoryDTO

- **响应示例**：
```json
{
  "code": 200,
  "msg": "分类更新成功",
  "data": {
    "id": 1,
    "merchantId": 1,
    "name": "川菜系列",
    "description": "正宗川菜菜品，热销推荐",
    "sortOrder": 1,
    "status": 1,
    "createdAt": "2025-09-12T10:00:00",
    "updatedAt": "2025-09-12T11:00:00"
  }
}
```

#### 3. 根据ID获取分类

- **接口地址**：`GET /api/categories/{id}`
- **请求参数**：路径参数 [id](file://d:\idea\take-away-service\takeaway-common\src\main\java\com\cmq\entity\BaseEntity.java#L19-L20) (分类ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "id": 1,
    "merchantId": 1,
    "name": "川菜系列",
    "description": "正宗川菜菜品",
    "sortOrder": 1,
    "status": 1,
    "createdAt": "2025-09-12T10:00:00",
    "updatedAt": "2025-09-12T10:00:00"
  }
}
```

#### 4. 根据商家ID查询分类

- **接口地址**：`GET /api/categories/merchant/{merchantId}`
- **请求参数**：路径参数 [merchantId](file://d:\idea\take-away-service\merchant\src\main\java\com\cmq\entity\Dish.java#L23-L23) (商家ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "id": 1,
      "merchantId": 1,
      "name": "川菜系列",
      "description": "正宗川菜菜品",
      "sortOrder": 1,
      "status": 1,
      "createdAt": "2025-09-12T10:00:00",
      "updatedAt": "2025-09-12T10:00:00"
    }
  ]
}
```

#### 5. 根据商家ID查询启用的分类

- **接口地址**：`GET /api/categories/merchant/{merchantId}/active`
- **请求参数**：路径参数 [merchantId](file://d:\idea\take-away-service\merchant\src\main\java\com\cmq\entity\Dish.java#L23-L23) (商家ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": [
    {
      "id": 1,
      "merchantId": 1,
      "name": "川菜系列",
      "description": "正宗川菜菜品",
      "sortOrder": 1,
      "status": 1,
      "createdAt": "2025-09-12T10:00:00",
      "updatedAt": "2025-09-12T10:00:00"
    }
  ]
}
```

#### 6. 删除分类

- **接口地址**：`DELETE /api/categories/{id}`
- **请求参数**：路径参数 [id](file://d:\idea\take-away-service\takeaway-common\src\main\java\com\cmq\entity\BaseEntity.java#L19-L20) (分类ID)

- **响应示例**：
```json
{
  "code": 200,
  "msg": "分类删除成功",
  "data": null
}
```

## 4. 附加信息

### 4.1 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 500 | 操作失败 |

### 4.2 注意事项

1. 所有接口均采用RESTful风格设计
2. 请求和响应数据格式均为JSON
3. 时间字段采用ISO 8601格式
4. 分页查询的页码从1开始
5. 菜品库存为-1时表示无限库存
6. 商家只能管理自己旗下的菜品和分类