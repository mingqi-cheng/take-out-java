# 外卖服务系统

## 项目概述

外卖服务系统是一个基于微服务架构的外卖平台，包含用户、商家、订单、支付等核心功能模块。

## 技术栈

- **后端框架**: Spring Boot 3.1.5, Spring Cloud 2022.0.4
- **服务注册与发现**: Nacos
- **数据库**: MySQL 8.0, MyBatis-Plus
- **缓存**: Redis
- **消息队列**: RocketMQ
- **支付**: 支付宝沙箱支付
- **API文档**: Swagger/OpenAPI
- **安全**: JWT + Redis Token管理

## 模块说明

- **gateway**: 网关服务，负责路由转发和统一认证
- **consumer**: 消费者服务，处理用户相关功能
- **merchant**: 商家服务，处理商家和菜品相关功能
- **order**: 订单服务，处理订单全生命周期管理
- **takeaway-common**: 公共模块，包含通用工具类和实体类

## 快速开始

### 环境要求

- JDK 17
- MySQL 8.0
- Redis
- Nacos
- RocketMQ

### 启动步骤

1. 启动Nacos服务注册中心
2. 启动Redis
3. 启动RocketMQ
4. 创建MySQL数据库并执行数据库脚本
5. 修改各服务的application.yml配置文件
6. 依次启动gateway、consumer、merchant、order服务

## 支付宝支付配置

### 密钥格式要求

支付宝支付要求使用特定格式的密钥：

1. **商户私钥必须使用PKCS#8格式**:
   ```
   -----BEGIN PRIVATE KEY-----
   (私钥内容，每行64个字符)
   -----END PRIVATE KEY-----
   ```

2. **支付宝公钥格式**:
   ```
   -----BEGIN PUBLIC KEY-----
   (公钥内容，每行64个字符)
   -----END PUBLIC KEY-----
   ```

### 密钥转换方法

如果您的私钥是PKCS#1格式，可以使用以下命令转换为PKCS#8格式:

```bash
# 转换私钥格式
openssl pkcs8 -topk8 -inform PEM -in private_key_pkcs1.pem -outform PEM -nocrypt -out private_key_pkcs8.pem
```

### application.yml配置示例

```yaml
# 支付宝配置
alipay:
  # 沙箱环境配置
  app-id: your_app_id                    # 应用ID
  merchant-private-key: |                # 商户私钥 (PKCS#8格式)
    -----BEGIN PRIVATE KEY-----
    MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQC7...
    ...
    -----END PRIVATE KEY-----
  alipay-public-key: |                   # 支付宝公钥
    -----BEGIN PUBLIC KEY-----
    MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA0u...
    ...
    -----END PUBLIC KEY-----
  sign-type: RSA2                        # 签名类型
  charset: UTF-8                         # 字符编码
  gateway-url: https://openapi.alipaydev.com/gateway.do  # 网关地址
  notify-url: http://localhost:8083/api/orders/alipay/notify  # 异步通知地址
  return-url: http://localhost:8083/api/orders/alipay/return  # 同步返回地址
```

### 支付宝沙箱环境配置步骤

1. 登录支付宝开放平台控制台
2. 进入沙箱环境
3. 获取应用ID、商户私钥和支付宝公钥
4. 配置授权回调地址
5. 将配置信息填入application.yml

## 支付宝支付测试

### 创建测试订单

1. 使用API创建一个测试订单:
   ```bash
   curl -X POST http://localhost:8083/api/orders \
     -H "Content-Type: application/json" \
     -d '{
       "userId": 1,
       "addressId": 1,
       "merchantId": 1,
       "items": [
         {
           "dishId": 1,
           "name": "测试菜品",
           "price": 10.00,
           "quantity": 1
         }
       ],
       "totalAmount": 10.00,
       "deliveryFee": 5.00,
       "packagingFee": 2.00,
       "remark": "测试订单"
     }'
   ```

2. 获取返回的订单号，例如: `ORD20250908001`

### 发起支付测试

1. 使用订单号发起支付:
   ```bash
   curl -X POST http://localhost:8083/api/orders/alipay/pay/ORD20250908001
   ```

2. 如果配置正确，将返回支付宝支付页面的HTML表单

### 测试异步通知

支付宝异步通知需要公网可访问的地址。本地测试时可以使用内网穿透工具如ngrok:
```bash
# 使用ngrok将本地服务暴露到公网
ngrok http 8083
```

然后将ngrok生成的公网地址配置到支付宝沙箱环境的回调地址中。

## API文档

- [外卖服务系统API文档](外卖服务系统API文档.md)
- [订单服务API文档](order/src/main/resources/api/order-api.md)
- [支付宝支付API文档](order/src/main/resources/api/alipay-api.md)

## 注意事项

1. **内网穿透**: 支付宝异步通知需要公网可访问的地址，本地开发时需要使用内网穿透工具（如ngrok）
2. **签名验证**: 必须正确配置支付宝公钥，否则无法通过签名验证
3. **订单状态**: 支付成功后系统会自动更新订单状态为"待接单"
4. **幂等性**: 异步通知可能重复发送，需要保证处理的幂等性
5. **日志记录**: 建议详细记录支付过程中的关键信息，便于问题排查
6. **安全防护**: 支付相关接口应做好安全防护，防止恶意调用