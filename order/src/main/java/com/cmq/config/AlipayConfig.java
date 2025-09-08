package com.cmq.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 支付宝配置类
 * 
 * 注意：支付宝要求使用PKCS#8格式的私钥，而不是传统的PKCS#1格式
 * 私钥格式应为：
 * -----BEGIN PRIVATE KEY-----
 * (私钥内容)
 * -----END PRIVATE KEY-----
 * 
 * 支付宝公钥格式应为：
 * -----BEGIN PUBLIC KEY-----
 * (公钥内容)
 * -----END PUBLIC KEY-----
 */
@Data
@Component
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {
    /**
     * 应用ID
     */
    private String appId;

    /**
     * 商户私钥 (PKCS#8格式)
     */
    private String merchantPrivateKey;

    /**
     * 支付宝公钥
     */
    private String alipayPublicKey;

    /**
     * 签名类型
     */
    private String signType = "RSA2";

    /**
     * 字符编码格式
     */
    private String charset = "UTF-8";

    /**
     * 支付宝网关地址
     */
    private String gatewayUrl = "https://openapi.alipaydev.com/gateway.do";

    /**
     * 异步通知地址
     */
    private String notifyUrl;

    /**
     * 同步返回地址
     */
    private String returnUrl;
    
    /**
     * 获取商户私钥
     * 
     * @return 商户私钥
     */
    public String getMerchantPrivateKey() {
        return merchantPrivateKey;
    }
    
    /**
     * 获取支付宝公钥
     * 
     * @return 支付宝公钥
     */
    public String getAlipayPublicKey() {
        return alipayPublicKey;
    }
}