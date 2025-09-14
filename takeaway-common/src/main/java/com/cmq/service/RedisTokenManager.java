package com.cmq.service;

import com.cmq.dto.TokenUserInfo;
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
    
    // Access Token在Redis中的key前缀
    private static final String ACCESS_TOKEN_PREFIX = "token:access:";
    
    // Refresh Token在Redis中的key前缀
    private static final String REFRESH_TOKEN_PREFIX = "token:refresh:";
    
    // 用户token映射key前缀（用于单设备登录时踢掉其他设备）
    private static final String USER_TOKEN_PREFIX = "user_token:";
    
    // Access Token默认过期时间（30分钟）
    private static final long ACCESS_TOKEN_EXPIRE_SECONDS = 30 * 60;
    
    // Refresh Token默认过期时间（7天）
    private static final long REFRESH_TOKEN_EXPIRE_SECONDS = 7 * 24 * 60 * 60;
    
    // 自动续期时间（15分钟）
    private static final long RENEWAL_SECONDS = 15 * 60;
    
    /**
     * 存储Access Token到Redis
     * 
     * @param token JWT token
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @param singleDevice 是否单设备登录（踢掉其他设备）
     */
    public void storeAccessToken(String token, Long userId, String username, Integer role, boolean singleDevice) {
        try {
            // 如果是单设备登录，先删除用户的其他token
            if (singleDevice) {
                removeUserOtherTokens(userId, token);
            }
            
            TokenUserInfo userInfo = new TokenUserInfo(userId, username, role);
            String userInfoJson = objectMapper.writeValueAsString(userInfo);
            
            String tokenKey = ACCESS_TOKEN_PREFIX + token;
            String userTokenKey = USER_TOKEN_PREFIX + userId;
            
            // 存储token信息
            redisTemplate.opsForValue().set(tokenKey, userInfoJson, ACCESS_TOKEN_EXPIRE_SECONDS, TimeUnit.SECONDS);
            
            // 记录用户当前token（用于单设备登录）
            redisTemplate.opsForValue().set(userTokenKey, token, ACCESS_TOKEN_EXPIRE_SECONDS, TimeUnit.SECONDS);
            
            log.info("Access Token存储成功，用户ID: {}, Token: {}...", userId, token.substring(0, Math.min(20, token.length())));
            
        } catch (JsonProcessingException e) {
            log.error("Access Token存储失败，序列化用户信息异常: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 存储Refresh Token到Redis
     * 
     * @param token JWT token
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     */
    public void storeRefreshToken(String token, Long userId, String username, Integer role) {
        try {
            TokenUserInfo userInfo = new TokenUserInfo(userId, username, role);
            String userInfoJson = objectMapper.writeValueAsString(userInfo);
            
            String tokenKey = REFRESH_TOKEN_PREFIX + token;
            
            // 存储token信息
            redisTemplate.opsForValue().set(tokenKey, userInfoJson, REFRESH_TOKEN_EXPIRE_SECONDS, TimeUnit.SECONDS);
            
            log.info("Refresh Token存储成功，用户ID: {}, Token: {}...", userId, token.substring(0, Math.min(20, token.length())));
            
        } catch (JsonProcessingException e) {
            log.error("Refresh Token存储失败，序列化用户信息异常: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 验证Access Token并获取用户信息
     * 
     * @param token JWT token
     * @return 用户信息，如果token无效返回null
     */
    public TokenUserInfo validateAndGetUserInfo(String token) {
        try {
            String tokenKey = ACCESS_TOKEN_PREFIX + token;
            String userInfoJson = redisTemplate.opsForValue().get(tokenKey);
            
            if (userInfoJson == null) {
                log.debug("Access Token不存在或已过期: {}...", token.substring(0, Math.min(20, token.length())));
                return null;
            }
            
            TokenUserInfo userInfo = objectMapper.readValue(userInfoJson, TokenUserInfo.class);
            log.debug("Access Token验证成功，用户ID: {}", userInfo.getUserId());
            
            return userInfo;
            
        } catch (JsonProcessingException e) {
            log.error("Access Token验证失败，反序列化用户信息异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 验证Refresh Token并获取用户信息
     * 
     * @param token JWT token
     * @return 用户信息，如果token无效返回null
     */
    public TokenUserInfo getRefreshTokenUserInfo(String token) {
        try {
            String tokenKey = REFRESH_TOKEN_PREFIX + token;
            String userInfoJson = redisTemplate.opsForValue().get(tokenKey);
            
            if (userInfoJson == null) {
                log.debug("Refresh Token不存在或已过期: {}...", token.substring(0, Math.min(20, token.length())));
                return null;
            }
            
            TokenUserInfo userInfo = objectMapper.readValue(userInfoJson, TokenUserInfo.class);
            log.debug("Refresh Token验证成功，用户ID: {}", userInfo.getUserId());
            
            return userInfo;
            
        } catch (JsonProcessingException e) {
            log.error("Refresh Token验证失败，反序列化用户信息异常: {}", e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * 刷新Access Token的过期时间
     * 
     * @param token JWT token
     * @return 是否刷新成功
     */
    public boolean refreshToken(String token) {
        try {
            String tokenKey = ACCESS_TOKEN_PREFIX + token;
            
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
            
            log.debug("Access Token续期成功，用户ID: {}", userInfo.getUserId());
            return true;
            
        } catch (JsonProcessingException e) {
            log.error("Access Token续期失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 删除Access Token（注销）
     * 
     * @param token JWT token
     */
    public void removeAccessToken(String token) {
        try {
            String tokenKey = ACCESS_TOKEN_PREFIX + token;
            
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
            log.info("Access Token删除成功: {}...", token.substring(0, Math.min(20, token.length())));
            
        } catch (JsonProcessingException e) {
            log.error("Access Token删除失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 根据用户ID删除Access Token
     * 
     * @param userId 用户ID
     */
    public void removeAccessTokenByUserId(Long userId) {
        try {
            String userTokenKey = USER_TOKEN_PREFIX + userId;
            String token = redisTemplate.opsForValue().get(userTokenKey);
            
            if (token != null) {
                String tokenKey = ACCESS_TOKEN_PREFIX + token;
                redisTemplate.delete(tokenKey);
                redisTemplate.delete(userTokenKey);
                log.info("用户{}的Access Token删除成功", userId);
            }
            
        } catch (Exception e) {
            log.error("根据用户ID删除Access Token失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 删除Refresh Token
     * 
     * @param token JWT token
     */
    public void removeRefreshToken(String token) {
        try {
            String tokenKey = REFRESH_TOKEN_PREFIX + token;
            redisTemplate.delete(tokenKey);
            log.info("Refresh Token删除成功: {}...", token.substring(0, Math.min(20, token.length())));
        } catch (Exception e) {
            log.error("Refresh Token删除失败: {}", e.getMessage(), e);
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
            String existingTokenKey = ACCESS_TOKEN_PREFIX + existingToken;
            redisTemplate.delete(existingTokenKey);
            log.info("删除用户{}的其他设备token", userId);
        }
    }
    
    /**
     * 获取Access Token剩余过期时间
     * 
     * @param token JWT token
     * @return 剩余秒数，-1表示token不存在
     */
    public long getTokenTTL(String token) {
        String tokenKey = ACCESS_TOKEN_PREFIX + token;
        return redisTemplate.getExpire(tokenKey, TimeUnit.SECONDS);
    }
    
    /**
     * 检查Access Token是否存在
     * 
     * @param token JWT token
     * @return 是否存在
     */
    public boolean tokenExists(String token) {
        String tokenKey = ACCESS_TOKEN_PREFIX + token;
        Boolean exists = redisTemplate.hasKey(tokenKey);
        return Boolean.TRUE.equals(exists);
    }
    
    /**
     * 检查Refresh Token是否存在
     * 
     * @param token JWT token
     * @return 是否存在
     */
    public boolean refreshTokenExists(String token) {
        String tokenKey = REFRESH_TOKEN_PREFIX + token;
        Boolean exists = redisTemplate.hasKey(tokenKey);
        return Boolean.TRUE.equals(exists);
    }
}