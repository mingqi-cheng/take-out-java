package com.cmq.config;

import com.cmq.utils.AlipayKeyUtils;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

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
     * 获取格式化后的商户私钥
     * 确保私钥格式正确，去除多余的换行符和空格
     * 
     * @return 格式化后的商户私钥
     */
    public String getFormattedMerchantPrivateKey() {
        if (!StringUtils.hasText(merchantPrivateKey)) {
            return merchantPrivateKey;
        }
        
        // 使用工具类格式化私钥
        String formattedKey = AlipayKeyUtils.formatPrivateKey(merchantPrivateKey);
        
        // 验证格式是否正确
        if (!AlipayKeyUtils.validatePrivateKeyFormat(formattedKey)) {
            throw new RuntimeException("商户私钥格式不正确，请检查是否为PKCS#8格式");
        }
        
        return formattedKey;
    }
    
    /**
     * 获取格式化后的支付宝公钥
     * 确保公钥格式正确，去除多余的换行符和空格
     * 
     * @return 格式化后的支付宝公钥
     */
    public String getFormattedAlipayPublicKey() {
        if (!StringUtils.hasText(alipayPublicKey)) {
            return alipayPublicKey;
        }
        
        // 使用工具类格式化公钥
        String formattedKey = AlipayKeyUtils.formatPublicKey(alipayPublicKey);
        
        // 验证格式是否正确
        if (!AlipayKeyUtils.validatePublicKeyFormat(formattedKey)) {
            throw new RuntimeException("支付宝公钥格式不正确");
        }
        
        return formattedKey;
    }
}