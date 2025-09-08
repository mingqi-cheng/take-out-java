package com.cmq.service;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.cmq.config.AlipayConfig;
import com.cmq.entity.Order;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝支付服务
 * 
 * 提供支付宝沙箱环境下的支付功能，包括支付页面生成、异步通知处理、同步返回处理和支付状态查询
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AlipayService {
    
    private final AlipayConfig alipayConfig;
    private final OrderService orderService;
    
    /**
     * 生成支付页面表单
     * 
     * @param order 订单信息
     * @return 支付页面表单HTML
     * @throws AlipayApiException 支付宝API异常
     */
    public String generatePayPage(Order order) throws AlipayApiException {
        log.info("开始生成支付宝支付页面，订单号: {}", order.getOrderNo());
        
        try {
            // 获取格式化后的密钥
            String formattedPrivateKey = alipayConfig.getFormattedMerchantPrivateKey();
            String formattedPublicKey = alipayConfig.getFormattedAlipayPublicKey();
            
            log.debug("支付宝配置信息 - AppId: {}, GatewayUrl: {}, SignType: {}", 
                     alipayConfig.getAppId(), alipayConfig.getGatewayUrl(), alipayConfig.getSignType());
            log.debug("私钥长度: {}, 公钥长度: {}", 
                     formattedPrivateKey != null ? formattedPrivateKey.length() : 0,
                     formattedPublicKey != null ? formattedPublicKey.length() : 0);
            
            // 验证密钥格式
            if (!formattedPrivateKey.startsWith("-----BEGIN PRIVATE KEY-----") || 
                !formattedPrivateKey.endsWith("-----END PRIVATE KEY-----")) {
                log.error("商户私钥格式不正确，订单号: {}", order.getOrderNo());
                throw new AlipayApiException("商户私钥格式不正确，请检查是否为PKCS#8格式");
            }
            
            if (!formattedPublicKey.startsWith("-----BEGIN PUBLIC KEY-----") || 
                !formattedPublicKey.endsWith("-----END PUBLIC KEY-----")) {
                log.error("支付宝公钥格式不正确，订单号: {}", order.getOrderNo());
                throw new AlipayApiException("支付宝公钥格式不正确");
            }
            
            // 创建AlipayClient
            AlipayClient alipayClient = new DefaultAlipayClient(
                    alipayConfig.getGatewayUrl(),
                    alipayConfig.getAppId(),
                    formattedPrivateKey, // 使用格式化后的私钥
                    "json",
                    alipayConfig.getCharset(),
                    formattedPublicKey, // 使用格式化后的公钥
                    alipayConfig.getSignType());
            
            // 创建API对应的request
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setReturnUrl(alipayConfig.getReturnUrl());
            request.setNotifyUrl(alipayConfig.getNotifyUrl());
            
            // 填充业务参数
            Map<String, String> bizContent = new HashMap<>();
            bizContent.put("out_trade_no", order.getOrderNo());
            bizContent.put("total_amount", order.getTotalAmount().toString());
            bizContent.put("subject", "订单-" + order.getOrderNo());
            bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
            
            request.setBizContent(com.alibaba.fastjson.JSON.toJSONString(bizContent));
            
            log.info("调用支付宝支付接口，订单号: {}, 金额: {}", order.getOrderNo(), order.getTotalAmount());
            
            // 执行API调用
            AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
            
            if (response.isSuccess()) {
                log.info("生成支付页面成功，订单号: {}", order.getOrderNo());
                return response.getBody();
            } else {
                log.error("生成支付页面失败，订单号: {}, 错误码: {}, 错误信息: {}", 
                         order.getOrderNo(), response.getCode(), response.getMsg());
                throw new AlipayApiException("生成支付页面失败: " + response.getMsg());
            }
        } catch (AlipayApiException e) {
            log.error("支付宝API调用异常，订单号: {}", order.getOrderNo(), e);
            throw e;
        } catch (Exception e) {
            log.error("生成支付页面时发生未知异常，订单号: {}", order.getOrderNo(), e);
            throw new AlipayApiException("生成支付页面时发生异常: " + e.getMessage());
        }
    }
    
    /**
     * 处理支付宝异步通知
     * 
     * @param request HttpServletRequest
     * @return 处理结果
     */
    public String handleNotify(HttpServletRequest request) {
        try {
            log.info("收到支付宝异步通知");
            
            // 获取支付宝POST过来反馈信息
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }
            
            log.info("支付宝异步通知参数: {}", params);
            
            // 验证签名
            boolean verifyResult = AlipaySignature.rsaCheckV1(params,
                    alipayConfig.getFormattedAlipayPublicKey(), // 使用格式化后的公钥
                    alipayConfig.getCharset(),
                    alipayConfig.getSignType());
            
            if (!verifyResult) {
                log.warn("支付宝异步通知签名验证失败");
                return "fail";
            }
            
            // 商户订单号
            String outTradeNo = params.get("out_trade_no");
            // 支付宝交易号
            String tradeNo = params.get("trade_no");
            // 交易状态
            String tradeStatus = params.get("trade_status");
            
            log.info("支付宝异步通知解析结果 - 订单号: {}, 支付宝交易号: {}, 交易状态: {}", 
                     outTradeNo, tradeNo, tradeStatus);
            
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 处理支付成功的逻辑
                Order order = orderService.getOrderByOrderNo(outTradeNo);
                if (order != null) {
                    // 更新订单状态为已支付
                    orderService.payOrderByAlipay(order.getId(), tradeNo);
                    log.info("订单支付成功，订单号: {}, 支付宝交易号: {}", outTradeNo, tradeNo);
                } else {
                    log.warn("订单不存在，订单号: {}", outTradeNo);
                }
            }
            
            return "success";
        } catch (Exception e) {
            log.error("处理支付宝异步通知失败", e);
            return "fail";
        }
    }
    
    /**
     * 处理支付宝同步返回
     * 
     * @param request HttpServletRequest
     * @return 处理结果
     */
    public boolean handleReturn(HttpServletRequest request) {
        try {
            log.info("收到支付宝同步返回");
            
            // 获取支付宝GET过来反馈信息
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }
            
            log.info("支付宝同步返回参数: {}", params);
            
            // 验证签名
            boolean verifyResult = AlipaySignature.rsaCheckV1(params,
                    alipayConfig.getFormattedAlipayPublicKey(), // 使用格式化后的公钥
                    alipayConfig.getCharset(),
                    alipayConfig.getSignType());
            
            if (!verifyResult) {
                log.warn("支付宝同步返回签名验证失败");
                return false;
            }
            
            // 商户订单号
            String outTradeNo = params.get("out_trade_no");
            // 支付宝交易号
            String tradeNo = params.get("trade_no");
            // 交易状态
            String tradeStatus = params.get("trade_status");
            
            log.info("支付宝同步返回解析结果 - 订单号: {}, 支付宝交易号: {}, 交易状态: {}", 
                     outTradeNo, tradeNo, tradeStatus);
            
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                log.info("订单支付成功，订单号: {}, 支付宝交易号: {}", outTradeNo, tradeNo);
                return true;
            }
            
            return false;
        } catch (Exception e) {
            log.error("处理支付宝同步返回失败", e);
            return false;
        }
    }
    
    /**
     * 查询订单支付状态
     * 
     * @param orderNo 订单号
     * @return 支付状态
     * @throws AlipayApiException 支付宝API异常
     */
    public boolean queryPayStatus(String orderNo) throws AlipayApiException {
        log.info("开始查询订单支付状态，订单号: {}", orderNo);
        
        try {
            // 获取格式化后的密钥
            String formattedPrivateKey = alipayConfig.getFormattedMerchantPrivateKey();
            String formattedPublicKey = alipayConfig.getFormattedAlipayPublicKey();
            
            // 创建AlipayClient
            AlipayClient alipayClient = new DefaultAlipayClient(
                    alipayConfig.getGatewayUrl(),
                    alipayConfig.getAppId(),
                    formattedPrivateKey, // 使用格式化后的私钥
                    "json",
                    alipayConfig.getCharset(),
                    formattedPublicKey, // 使用格式化后的公钥
                    alipayConfig.getSignType());
            
            // 创建API对应的request
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            
            // 填充业务参数
            Map<String, String> bizContent = new HashMap<>();
            bizContent.put("out_trade_no", orderNo);
            
            request.setBizContent(com.alibaba.fastjson.JSON.toJSONString(bizContent));
            
            log.info("调用支付宝查询接口，订单号: {}", orderNo);
            
            // 执行API调用
            AlipayTradeQueryResponse response = alipayClient.execute(request);
            
            if (response.isSuccess()) {
                String tradeStatus = response.getTradeStatus();
                log.info("查询订单支付状态成功，订单号: {}, 状态: {}", orderNo, tradeStatus);
                return "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
            } else {
                log.error("查询订单支付状态失败，订单号: {}, 错误码: {}, 错误信息: {}", 
                         orderNo, response.getCode(), response.getMsg());
                throw new AlipayApiException("查询订单支付状态失败: " + response.getMsg());
            }
        } catch (AlipayApiException e) {
            log.error("支付宝API调用异常，订单号: {}", orderNo, e);
            throw e;
        } catch (Exception e) {
            log.error("查询支付状态时发生未知异常，订单号: {}", orderNo, e);
            throw new AlipayApiException("查询支付状态时发生异常: " + e.getMessage());
        }
    }
    
    /**
     * 关闭订单
     * 
     * @param orderNo 订单号
     * @throws AlipayApiException 支付宝API异常
     */
    public void closeOrder(String orderNo) throws AlipayApiException {
        log.info("关闭订单，订单号: {}", orderNo);
        // TODO: 实现关闭订单逻辑（支付宝SDK中没有直接关闭订单的接口，通常通过取消支付来实现）
    }
}