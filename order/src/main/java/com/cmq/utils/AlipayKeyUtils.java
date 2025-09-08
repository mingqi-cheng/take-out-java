package com.cmq.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

/**
 * 支付宝密钥工具类
 * 
 * 用于处理支付宝密钥格式转换和验证
 */
@Slf4j
public class AlipayKeyUtils {
    
    /**
     * 格式化私钥
     * 确保私钥符合PKCS#8格式要求
     * 
     * @param privateKey 原始私钥
     * @return 格式化后的私钥
     */
    public static String formatPrivateKey(String privateKey) {
        if (!StringUtils.hasText(privateKey)) {
            log.warn("私钥为空，无法格式化");
            return privateKey;
        }
        
        try {
            log.debug("开始格式化私钥，原始长度: {}", privateKey.length());
            
            // 去除首尾空格和换行符
            String formattedKey = privateKey.trim();
            
            // 如果已经是标准格式，直接返回
            if (formattedKey.startsWith("-----BEGIN PRIVATE KEY-----") && 
                formattedKey.endsWith("-----END PRIVATE KEY-----")) {
                log.debug("私钥已经是标准格式，无需转换");
                return formattedKey;
            }
            
            // 移除所有换行符和空格
            formattedKey = formattedKey.replaceAll("\\s", "");
            
            // 添加标准格式标识
            StringBuilder sb = new StringBuilder();
            sb.append("-----BEGIN PRIVATE KEY-----\n");
            
            // 每64个字符添加一个换行符
            for (int i = 0; i < formattedKey.length(); i += 64) {
                int end = Math.min(i + 64, formattedKey.length());
                sb.append(formattedKey.substring(i, end)).append("\n");
            }
            
            sb.append("-----END PRIVATE KEY-----");
            
            log.debug("私钥格式化完成，格式化后长度: {}", sb.length());
            return sb.toString();
        } catch (Exception e) {
            log.error("格式化私钥时发生异常", e);
            return privateKey;
        }
    }
    
    /**
     * 格式化公钥
     * 确保公钥符合标准格式要求
     * 
     * @param publicKey 原始公钥
     * @return 格式化后的公钥
     */
    public static String formatPublicKey(String publicKey) {
        if (!StringUtils.hasText(publicKey)) {
            log.warn("公钥为空，无法格式化");
            return publicKey;
        }
        
        try {
            log.debug("开始格式化公钥，原始长度: {}", publicKey.length());
            
            // 去除首尾空格和换行符
            String formattedKey = publicKey.trim();
            
            // 如果已经是标准格式，直接返回
            if (formattedKey.startsWith("-----BEGIN PUBLIC KEY-----") && 
                formattedKey.endsWith("-----END PUBLIC KEY-----")) {
                log.debug("公钥已经是标准格式，无需转换");
                return formattedKey;
            }
            
            // 移除所有换行符和空格
            formattedKey = formattedKey.replaceAll("\\s", "");
            
            // 添加标准格式标识
            StringBuilder sb = new StringBuilder();
            sb.append("-----BEGIN PUBLIC KEY-----\n");
            
            // 每64个字符添加一个换行符
            for (int i = 0; i < formattedKey.length(); i += 64) {
                int end = Math.min(i + 64, formattedKey.length());
                sb.append(formattedKey.substring(i, end)).append("\n");
            }
            
            sb.append("-----END PUBLIC KEY-----");
            
            log.debug("公钥格式化完成，格式化后长度: {}", sb.length());
            return sb.toString();
        } catch (Exception e) {
            log.error("格式化公钥时发生异常", e);
            return publicKey;
        }
    }
    
    /**
     * 验证私钥格式是否正确
     * 
     * @param privateKey 私钥
     * @return 是否正确
     */
    public static boolean validatePrivateKeyFormat(String privateKey) {
        if (!StringUtils.hasText(privateKey)) {
            return false;
        }
        
        boolean isValid = privateKey.trim().startsWith("-----BEGIN PRIVATE KEY-----") && 
               privateKey.trim().endsWith("-----END PRIVATE KEY-----");
        
        log.debug("私钥格式验证结果: {}", isValid);
        return isValid;
    }
    
    /**
     * 验证公钥格式是否正确
     * 
     * @param publicKey 公钥
     * @return 是否正确
     */
    public static boolean validatePublicKeyFormat(String publicKey) {
        if (!StringUtils.hasText(publicKey)) {
            return false;
        }
        
        boolean isValid = publicKey.trim().startsWith("-----BEGIN PUBLIC KEY-----") && 
               publicKey.trim().endsWith("-----END PUBLIC KEY-----");
        
        log.debug("公钥格式验证结果: {}", isValid);
        return isValid;
    }
}