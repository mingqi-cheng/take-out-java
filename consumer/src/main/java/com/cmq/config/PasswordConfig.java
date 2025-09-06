package com.cmq.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码加密配置类
 *
 * @author cmq
 * @CreateTime: 2025-09-06
 */
@Configuration
public class PasswordConfig {
    
    /**
     * 密码加密器Bean
     * 使用BCrypt算法进行密码加密，每次加密都会产生不同的结果
     * 
     * @return PasswordEncoder实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}