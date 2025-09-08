# 创建商家用户示例

## 1. 使用API创建商家用户

### 请求URL
```
POST /api/merchants/users/register
```

### 请求头
```
Content-Type: application/json
```

### 请求体
```json
{
  "username": "merchant_example",
  "password": "123456",
  "phone": "13800138666",
  "email": "merchant@example.com",
  "nickname": "示例商家"
}
```

### 响应示例
```json
{
  "code": 200,
  "msg": "商家注册成功",
  "data": {
    "id": 10,
    "username": "merchant_example",
    "password": "$2a$10$rOz9ON5g9kFCsW054a6C5.lBxDH.2w7OkHjWZ55a8G5zF5.0d4F8O",
    "phone": "13800138666",
    "email": "merchant@example.com",
    "nickname": "示例商家",
    "avatarUrl": null,
    "gender": null,
    "birthday": null,
    "role": 2,
    "status": 1,
    "lastLoginAt": null,
    "createdAt": "2025-09-08T15:30:00",
    "updatedAt": "2025-09-08T15:30:00"
  }
}
```

## 2. 使用SQL直接创建商家用户

```sql
-- 创建商家用户
INSERT INTO `users` (`username`, `password`, `phone`, `email`, `nickname`, `role`, `status`) VALUES
('merchant_sql', '$2a$10$rOz9ON5g9kFCsW054a6C5.lBxDH.2w7OkHjWZ55a8G5zF5.0d4F8O', '13800138777', 'merchant_sql@example.com', 'SQL商家', 2, 1);

-- 创建对应的商家信息
INSERT INTO `merchants` (`user_id`, `name`, `description`, `phone`, `address`, `latitude`, `longitude`, `business_hours`, `delivery_fee`, `min_order_amount`, `avg_delivery_time`, `rating`, `sales_volume`, `status`) VALUES
(LAST_INSERT_ID(), 'SQL测试商家', '这是一个通过SQL创建的测试商家', '13800138777', 'SQL测试地址', 28.1234567, 112.9876543, '09:00-22:00', 5.00, 20.00, 30, 4.50, 0, 1);
```

## 3. 使用Java代码创建商家用户

```java
@Autowired
private MerchantUserCreator merchantUserCreator;

// 创建测试商家用户
User merchantUser = merchantUserCreator.createTestMerchantUser();
System.out.println("创建的商家用户: " + merchantUser.getUsername());
```

## 说明

1. 商家用户的role字段值为2，表示商家角色
2. 商家用户创建后，还需要在merchants表中创建对应的商家信息
3. 密码使用BCrypt加密存储
4. 用户名、手机号和邮箱需要唯一性验证