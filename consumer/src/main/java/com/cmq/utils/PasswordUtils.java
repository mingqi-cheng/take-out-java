package com.cmq.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密工具类
 *
 * @author cmq
 * @CreateTime: 2025-09-06
 */
public class PasswordUtils {
    
    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    
    /**
     * 密码加密
     * 
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    public static String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return passwordEncoder.encode(rawPassword);
    }
    
    /**
     * 验证密码
     * 
     * @param rawPassword 原始密码
     * @param encodedPassword 加密后的密码
     * @return 验证结果
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
    
    /**
     * 生成随机盐值（BCrypt内部自动处理，此方法用于文档说明）
     * BCrypt算法会自动生成随机盐值，每次加密同样的密码都会产生不同的结果
     * 
     * @return BCrypt会自动处理盐值
     */
    public static String generateSalt() {
        // BCrypt内部自动生成盐值，这里仅作说明
        return "BCrypt自动处理盐值";
    }
}