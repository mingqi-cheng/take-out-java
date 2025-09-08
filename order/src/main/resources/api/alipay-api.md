# 支付宝支付API文档

## 1. 概述

支付宝支付服务提供基于支付宝沙箱环境的支付功能，包括：
1. PC网站支付（页面跳转支付）
2. 当面付（条码支付）

## 2. 基础信息

- **服务名称**: order-service
- **基础路径**: `/api/orders/alipay`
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

## 3. API接口列表

### 3.1 发起PC网站支付

**接口地址**: `POST /api/orders/alipay/pay/{orderNo}`

**请求参数**:
- 路径参数: `orderNo` (订单号)

**响应说明**:
- 成功: 返回支付宝支付页面HTML表单，直接渲染到浏览器
- 失败: 返回错误信息文本

**请求示例**:
```bash
curl -X POST http://localhost:8083/api/orders/alipay/pay/ORD20250908001
```

**响应示例**:
```html
<form name="punchout_form" method="post" action="https://openapi.alipaydev.com/gateway.do">
  <input type="hidden" name="biz_content" value="...">
  <input type="hidden" name="app_id" value="...">
  <!-- 更多隐藏字段 -->
  <input type="submit" value="立即支付" style="display:none" >
</form>
<script>document.forms[0].submit();</script>
```

### 3.2 支付宝异步通知

**接口地址**: `POST /api/orders/alipay/notify`

**请求参数**:
- 支付宝异步通知参数（通过POST表单传递）

**响应说明**:
- 成功: 返回字符串 `success`
- 失败: 返回字符串 `fail`

**请求示例**:
```
POST /api/orders/alipay/notify HTTP/1.1
Host: your-domain.com
Content-Type: application/x-www-form-urlencoded

gmt_create=2025-09-08 10:30:00
charset=UTF-8
gmt_payment=2025-09-08 10:30:05
notify_time=2025-09-08 10:30:10
subject=订单-ORD20250908001
sign=xxxxx
buyer_id=2088xxxxx
body=订单-ORD20250908001
invoice_amount=61.00
version=1.0
notify_id=xxxxx
fund_bill_list=[{"amount":"61.00","fundChannel":"ALIPAYACCOUNT"}]
notify_type=trade_status_sync
out_trade_no=ORD20250908001
total_amount=61.00
trade_status=TRADE_SUCCESS
trade_no=2025090822001234567890
auth_app_id=xxxxx
receipt_amount=61.00
point_amount=0.00
app_id=xxxxx
buyer_pay_amount=61.00
sign_type=RSA2
seller_id=xxxxx
```

**响应示例**:
```
success
```

### 3.3 支付宝同步返回

**接口地址**: `GET /api/orders/alipay/return`

**请求参数**:
- 支付宝同步返回参数（通过GET查询参数传递）

**响应示例**:
```json
{
  "code": 200,
  "msg": "支付成功",
  "data": null
}
```

### 3.4 查询支付状态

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

### 3.5 当面付条码支付

**接口地址**: `POST /api/orders/alipay/f2f/pay/{orderNo}?authCode={authCode}`

**请求参数**:
- 路径参数: `orderNo` (订单号)
- 查询参数: `authCode` (用户付款码)

**响应说明**:
- 成功: 返回支付处理结果
- 失败: 返回错误信息

**请求示例**:
```bash
curl -X POST "http://localhost:8083/api/orders/alipay/f2f/pay/ORD20250908001?authCode=28763443825664394"
```

**响应示例**:
```json
{
  "code": 200,
  "msg": "支付处理成功，请等待最终结果确认",
  "data": null
}
```

## 4. 支付流程说明

### 4.1 PC网站支付流程图

```mermaid
sequenceDiagram
    participant U as 用户
    participant C as 客户端
    participant S as 服务端
    participant A as 支付宝

    U->>C: 点击支付按钮
    C->>S: POST /api/orders/alipay/pay/{orderNo}
    S->>A: 调用支付宝支付接口
    S-->>C: 返回支付页面HTML
    C->>A: 重定向到支付宝支付页面
    U->>A: 完成支付操作
    A->>S: 异步通知支付结果 (POST /api/orders/alipay/notify)
    S->>S: 更新订单状态
    A-->>U: 同步返回支付结果 (GET /api/orders/alipay/return)
```

### 4.2 当面付支付流程图

```mermaid
sequenceDiagram
    participant M as 商家
    participant S as 服务端
    participant A as 支付宝

    M->>M: 扫描用户付款码
    M->>S: POST /api/orders/alipay/f2f/pay/{orderNo}?authCode={authCode}
    S->>A: 调用支付宝当面付接口
    A->>A: 处理支付请求
    A-->>S: 返回支付结果
    S->>S: 根据结果更新订单状态
    S-->>M: 返回处理结果
```

### 4.3 支付状态说明

| 支付宝状态 | 说明 |
|-----------|------|
| WAIT_BUYER_PAY | 交易创建，等待买家付款 |
| TRADE_CLOSED | 未付款交易超时关闭，或支付完成后全额退款 |
| TRADE_SUCCESS | 交易支付成功 |
| TRADE_FINISHED | 交易结束，不可退款 |

## 5. 错误处理

### 5.1 常见错误码

| 错误码 | 说明 |
|-------|------|
| 200 | 操作成功 |
| 500 | 操作失败 |

### 5.2 常见错误场景

1. **订单不存在**
   - 原因: 提供的订单号在系统中找不到
   - 解决方案: 检查订单号是否正确

2. **支付页面生成失败**
   - 原因: 支付宝配置错误或网络问题
   - 解决方案: 检查支付宝配置参数和网络连接

3. **签名验证失败**
   - 原因: 支付宝公钥配置错误
   - 解决方案: 检查支付宝公钥配置

## 6. 配置说明

### 6.1 application.yml配置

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

### 6.2 支付宝沙箱环境配置步骤

1. 登录支付宝开放平台控制台
2. 进入沙箱环境
3. 获取应用ID、商户私钥和支付宝公钥
4. 配置授权回调地址
5. 将配置信息填入application.yml

### 6.3 密钥格式要求

**重要**: 支付宝要求使用特定格式的密钥：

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

3. **不要使用PKCS#1格式的私钥**:
   ```
   -----BEGIN RSA PRIVATE KEY-----
   (这种格式不被支持)
   -----END RSA PRIVATE KEY-----
   ```

### 6.4 密钥转换方法

如果您的私钥是PKCS#1格式，可以使用以下命令转换为PKCS#8格式:

```bash
# 转换私钥格式
openssl pkcs8 -topk8 -inform PEM -in private_key_pkcs1.pem -outform PEM -nocrypt -out private_key_pkcs8.pem
```

### 6.5 SDK版本要求

当前系统使用支付宝SDK版本为 **4.35.79.ALL**，该版本对PKCS#8格式的私钥有更好的支持。

如果遇到签名异常问题，请检查：
1. 私钥是否为PKCS#8格式
2. 私钥内容是否完整且无多余字符
3. 私钥是否正确配置在application.yml中

## 7. 当面付特殊说明

### 7.1 用户付款码设计预留
由于业务发展需要，支付宝可能会在后续业务中对用户付款码做升级处理：
- 付款码将由原来的 28 开头扩充到 25-30 开头
- 长度由原来的 16-18 位扩充到 16-24 位

建议商家和服务商做好设计预留工作，不要对付款码的码段和长度做严格限制。

### 7.2 当面付返佣
当面付涉及返佣时，必须传入 `sys_service_provider_id` 参数。

### 7.3 付款码支付特点
- 付款码支付不存在同步跳转，支付后只会触发异步通知
- 付款码使用一次即失效，即使支付失败也需刷新

### 7.4 重要出参说明

| 参数名 | 说明 |
|-------|------|
| 10000 | 请求成功，但需根据查询接口或异步通知确认最终交易状态 |
| 40004 | 支付失败，建议记录交易结果并在客户端显示错误信息 |
| 10003 | 等待用户付款，建议发起轮询流程 |
| 20000 | 未知异常，建议调用查询接口确认支付结果 |

## 8. 注意事项

1. **内网穿透**: 支付宝异步通知需要公网可访问的地址，本地开发时需要使用内网穿透工具（如ngrok）
2. **签名验证**: 必须正确配置支付宝公钥，否则无法通过签名验证
3. **订单状态**: 支付成功后系统会自动更新订单状态为"待接单"
4. **幂等性**: 异步通知可能重复发送，需要保证处理的幂等性
5. **日志记录**: 建议详细记录支付过程中的关键信息，便于问题排查
6. **安全防护**: 支付相关接口应做好安全防护，防止恶意调用
7. **密钥安全**: 密钥信息不应硬编码在代码中，应通过配置文件或环境变量管理