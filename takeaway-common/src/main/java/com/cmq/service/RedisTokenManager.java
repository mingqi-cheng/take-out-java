package com.cmq.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Redis Token管理器
 * 负责JWT token在Redis中的存储、验证和自动续期
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisTokenManager {
    
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    
    // Token在Redis中的key前缀
    private static final String TOKEN_PREFIX = "token:";
    
    // 用户token映射key前缀（用于单设备登录时踢掉其他设备）
    private static final String USER_TOKEN_PREFIX = "user_token:";
    
    // 默认token过期时间（7天）
    private static final long DEFAULT_EXPIRE_SECONDS = 7 * 24 * 60 * 60;
    
    // 自动续期时间（2小时）
    private static final long RENEWAL_SECONDS = 2 * 60 * 60;
    
    /**
     * Token用户信息
     */
    public static class TokenUserInfo {
        private Long userId;
        private String username;
        private Integer role;
        private Long createTime;
        private Long lastAccessTime;
        
        public TokenUserInfo() {}
        
        public TokenUserInfo(Long userId, String username, Integer role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
            this.createTime = System.currentTimeMillis();
            this.lastAccessTime = System.currentTimeMillis();
        }
        
        // Getters and Setters
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        
        public Integer getRole() { return role; }
        public void setRole(Integer role) { this.role = role; }
        
        public Long getCreateTime() { return createTime; }
        public void setCreateTime(Long createTime) { this.createTime = createTime; }
        
        public Long getLastAccessTime() { return lastAccessTime; }
        public void setLastAccessTime(Long lastAccessTime) { this.lastAccessTime = lastAccessTime; }
    }
    
    /**
     * 存储token到Redis
     * 
     * @param token JWT token
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @param singleDevice 是否单设备登录（踢掉其他设备）
     */
    public void storeToken(String token, Long userId, String username, Integer role, boolean singleDevice) {
        try {
            // 如果是单设备登录，先删除用户的其他token
            if (singleDevice) {
                removeUserOtherTokens(userId, token);
            }
            
            TokenUserInfo userInfo = new TokenUserInfo(userId, username, role);
            String userInfoJson = objectMapper.writeValueAsString(userInfo);
            
            String tokenKey = TOKEN_PREFIX + token;
            String userTokenKey = USER_TOKEN_PREFIX + userId;
            
            // 存储token信息
            redisTemplate.opsForValue().set(tokenKey, userInfoJson, DEFAULT_EXPIRE_SECONDS, TimeUnit.SECONDS);
            
            // 记录用户当前token（用于单设备登录）
            redisTemplate.opsForValue().set(userTokenKey, token, DEFAULT_EXPIRE_SECONDS, TimeUnit.SECONDS);
            
            log.info("Token存储成功，用户ID: {}, Token: {}...", userId, token.substring(0, Math.min(20, token.length())));
            
        } catch (JsonProcessingException e) {
            log.error("Token存储失败，序列化用户信息异常: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 验证token并获取用户信息
     * 
     * @param token JWT token
     * @return 用户信息，如果token无效返回null
     */
    public TokenUserInfo validateAndGetUserInfo(String token) {
        try {
            String tokenKey = TOKEN_PREFIX + token;
            String userInfoJson = redisTemplate.opsForValue().get(tokenKey);
            
            if (userInfoJson == null) {
                log.debug("Token不存在或已过期: {}...", token.substring(0, Math.min(20, token.length())));
                return null;
            }
            
            TokenUserInfo userInfo = objectMapper.readValue(userInfoJson, TokenUserInfo.class);
            log.debug("Token验证成功，用户ID: {}", userInfo.getUserId());
            
            return userInfo;
            
        } catch (JsonProcessingException e) {
            log.error("Token验证失败，反序列化用户信息异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 刷新token的过期时间
     * 
     * @param token JWT token
     * @return 是否刷新成功
     */
    public boolean refreshToken(String token) {
        try {
            String tokenKey = TOKEN_PREFIX + token;
            
            // 检查token是否存在
            String userInfoJson = redisTemplate.opsForValue().get(tokenKey);
            if (userInfoJson == null) {
                return false;
            }
            
            // 更新最后访问时间
            TokenUserInfo userInfo = objectMapper.readValue(userInfoJson, TokenUserInfo.class);
            userInfo.setLastAccessTime(System.currentTimeMillis());
            String updatedUserInfoJson = objectMapper.writeValueAsString(userInfo);
            
            // 续期token
            redisTemplate.opsForValue().set(tokenKey, updatedUserInfoJson, RENEWAL_SECONDS, TimeUnit.SECONDS);
            
            // 同时续期用户token映射
            String userTokenKey = USER_TOKEN_PREFIX + userInfo.getUserId();
            redisTemplate.opsForValue().set(userTokenKey, token, RENEWAL_SECONDS, TimeUnit.SECONDS);
            
            log.debug("Token续期成功，用户ID: {}", userInfo.getUserId());
            return true;
            
        } catch (JsonProcessingException e) {
            log.error("Token续期失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 删除token（注销）
     * 
     * @param token JWT token
     */
    public void removeToken(String token) {
        try {
            String tokenKey = TOKEN_PREFIX + token;
            
            // 先获取用户信息，用于删除用户token映射
            String userInfoJson = redisTemplate.opsForValue().get(tokenKey);
            if (userInfoJson != null) {
                TokenUserInfo userInfo = objectMapper.readValue(userInfoJson, TokenUserInfo.class);
                String userTokenKey = USER_TOKEN_PREFIX + userInfo.getUserId();
                
                // 只有当前token匹配时才删除用户token映射
                String currentUserToken = redisTemplate.opsForValue().get(userTokenKey);
                if (token.equals(currentUserToken)) {
                    redisTemplate.delete(userTokenKey);
                }
            }
            
            // 删除token
            redisTemplate.delete(tokenKey);
            log.info("Token删除成功: {}...", token.substring(0, Math.min(20, token.length())));
            
        } catch (JsonProcessingException e) {
            log.error("Token删除失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 删除用户的其他token（单设备登录时使用）
     * 
     * @param userId 用户ID
     * @param currentToken 当前token，不会被删除
     */
    private void removeUserOtherTokens(Long userId, String currentToken) {
        String userTokenKey = USER_TOKEN_PREFIX + userId;
        String existingToken = redisTemplate.opsForValue().get(userTokenKey);
        
        if (existingToken != null && !existingToken.equals(currentToken)) {
            String existingTokenKey = TOKEN_PREFIX + existingToken;
            redisTemplate.delete(existingTokenKey);
            log.info("删除用户{}的其他设备token", userId);
        }
    }
    
    /**
     * 获取token剩余过期时间
     * 
     * @param token JWT token
     * @return 剩余秒数，-1表示token不存在
     */
    public long getTokenTTL(String token) {
        String tokenKey = TOKEN_PREFIX + token;
        return redisTemplate.getExpire(tokenKey, TimeUnit.SECONDS);
    }
    
    /**
     * 检查token是否存在
     * 
     * @param token JWT token
     * @return 是否存在
     */
    public boolean tokenExists(String token) {
        String tokenKey = TOKEN_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(tokenKey));
    }
}