package com.cmq.utils;

import com.cmq.config.JwtProperties;
import com.cmq.dto.FrontendTokenRefreshResponseDTO;
import com.cmq.dto.TokenRefreshResponseDTO;
import com.cmq.dto.TokenUserInfo;
import com.cmq.service.RedisTokenManager;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
@Slf4j
@Component
public class JwtUtils {
    
    @Autowired
    private RedisTokenManager redisTokenManager;
    
    @Autowired
    private JwtProperties jwtProperties;
    
    // 添加RefreshToken过期时间常量（7天）
    private static final long REFRESH_TOKEN_EXPIRATION = 7 * 24 * 60 * 60 * 1000L; // 7天
    
    /**
     * 获取签名密钥
     */
    private SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes());
    }
    
    /**
     * 获取过期时间
     */
    private long getExpiration() {
        return jwtProperties.getExpiration();
    }
    
    /**
     * 生成JWT Token
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @return JWT Token
     */
    public String generateToken(Long userId, String username, Integer role) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + getExpiration());
        
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSignKey())
                .compact();
    }
    
    /**
     * 生成JWT Token（带额外声明）
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @param claims 额外声明
     * @return JWT Token
     */
    public String generateToken(Long userId, String username, Integer role, Map<String, Object> claims) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + getExpiration());
        
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .addClaims(claims)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSignKey())
                .compact();
    }
    
    /**
     * 解析JWT Token
     * 
     * @param token JWT Token
     * @return Claims
     */
    public Claims parseToken(String token) {
        try {
            // 移除Bearer前缀
            if (token.startsWith(jwtProperties.getTokenPrefix())) {
                token = token.substring(jwtProperties.getTokenPrefix().length());
            }
            
            return Jwts.parser()
                    .verifyWith(getSignKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            log.error("JWT Token解析失败: {}", e.getMessage());
            throw new RuntimeException("JWT Token解析失败", e);
        }
    }
    
    /**
     * 验证JWT Token是否有效
     * 
     * @param token JWT Token
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            log.warn("JWT Token验证失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 从Token中获取用户ID
     * 
     * @param token JWT Token
     * @return 用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return Long.valueOf(claims.getSubject());
    }
    
    /**
     * 从Token中获取用户名
     * 
     * @param token JWT Token
     * @return 用户名
     */
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }
    
    /**
     * 从Token中获取用户角色
     * 
     * @param token JWT Token
     * @return 用户角色
     */
    public Integer getRole(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", Integer.class);
    }
    
    /**
     * 检查Token是否过期
     * 
     * @param token JWT Token
     * @return 是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
    
    /**
     * 生成JWT Token并存储到Redis
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @param singleDevice 是否单设备登录
     * @return JWT Token
     */
    public String generateTokenWithRedis(Long userId, String username, Integer role, boolean singleDevice) {
        String token = generateToken(userId, username, role);
        redisTokenManager.storeAccessToken(token, userId, username, role, singleDevice);
        return token;
    }
    
    /**
     * 验证Token（JWT签名 + Redis存在性验证）
     * 
     * @param token JWT Token
     * @return 是否有效
     */
    public boolean validateTokenWithRedis(String token) {
        try {
            log.debug("开始验证token: {}", token);
            // 移除Bearer前缀（如果存在）
            String cleanToken = token;
            if (token.startsWith(jwtProperties.getTokenPrefix())) {
                cleanToken = token.substring(jwtProperties.getTokenPrefix().length());
                log.debug("移除Bearer前缀后的token: {}", cleanToken);
            }
            
            // 首先验证JWT签名
            log.debug("开始验证JWT签名");
            if (!validateToken(cleanToken)) {
                log.warn("JWT签名验证失败");
                return false;
            }
            log.debug("JWT签名验证成功");
            
            // 然后验证Redis中是否存在
            log.debug("开始验证Redis中token存在性");
            boolean exists = redisTokenManager.tokenExists(cleanToken);
            log.debug("Redis中token存在性验证结果: {}", exists);
            return exists;
            
        } catch (Exception e) {
            log.warn("Token验证失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 从Redis中获取用户信息
     * 
     * @param token JWT Token
     * @return 用户信息
     */
    public TokenUserInfo getUserInfoFromRedis(String token) {
        // 移除Bearer前缀（如果存在）
        String cleanToken = token;
        if (token.startsWith(jwtProperties.getTokenPrefix())) {
            cleanToken = token.substring(jwtProperties.getTokenPrefix().length());
        }
        return redisTokenManager.validateAndGetUserInfo(cleanToken);
    }
    
    /**
     * 刷新Token过期时间
     * 
     * @param token JWT Token
     * @return 是否刷新成功
     */
    public boolean refreshTokenExpire(String token) {
        // 移除Bearer前缀（如果存在）
        String cleanToken = token;
        if (token.startsWith(jwtProperties.getTokenPrefix())) {
            cleanToken = token.substring(jwtProperties.getTokenPrefix().length());
        }
        return redisTokenManager.refreshToken(cleanToken);
    }
    
    /**
     * 检查Token是否需要刷新
     * 当剩余时间小于15分钟时，需要刷新
     * 
     * @param token JWT Token
     * @return 是否需要刷新
     */
    public boolean needRefreshToken(String token) {
        // 移除Bearer前缀（如果存在）
        String cleanToken = token;
        if (token.startsWith(jwtProperties.getTokenPrefix())) {
            cleanToken = token.substring(jwtProperties.getTokenPrefix().length());
        }
        
        // 获取token剩余过期时间
        long ttl = redisTokenManager.getTokenTTL(cleanToken);
        
        // 如果剩余时间小于15分钟，需要刷新
        return ttl > 0 && ttl < 15 * 60;
    }
    
    /**
     * 刷新Token并返回新的Token信息
     * 
     * @param oldToken 旧的JWT Token
     * @return 新的Token信息
     */
    public TokenRefreshResponseDTO refreshToken(String oldToken) {
        // 移除Bearer前缀（如果存在）
        String cleanToken = oldToken;
        if (oldToken.startsWith(jwtProperties.getTokenPrefix())) {
            cleanToken = oldToken.substring(jwtProperties.getTokenPrefix().length());
        }
        
        // 从Redis中获取用户信息
        TokenUserInfo userInfo = redisTokenManager.validateAndGetUserInfo(cleanToken);
        if (userInfo == null) {
            return null;
        }
        
        // 生成新的Token
        String newToken = generateToken(userInfo.getUserId(), userInfo.getUsername(), userInfo.getRole());
        
        // 删除旧Token
        redisTokenManager.removeAccessToken(cleanToken);
        
        // 存储新Token到Redis
        redisTokenManager.storeAccessToken(newToken, userInfo.getUserId(), userInfo.getUsername(), userInfo.getRole(), true);
        
        // 构建响应对象
        TokenRefreshResponseDTO response = new TokenRefreshResponseDTO();
        response.setToken(newToken);
        response.setTokenType(jwtProperties.getTokenPrefix().trim());
        response.setExpiresAt(System.currentTimeMillis() + jwtProperties.getExpiration());
        response.setNeedRefresh(false);
        
        return response;
    }
    
    /**
     * 注销Token（从 Redis 中删除）
     * 
     * @param token JWT Token
     */
    public void logoutToken(String token) {
        // 移除Bearer前缀（如果存在）
        String cleanToken = token;
        if (token.startsWith(jwtProperties.getTokenPrefix())) {
            cleanToken = token.substring(jwtProperties.getTokenPrefix().length());
        }
        redisTokenManager.removeAccessToken(cleanToken);
    }
    
    /**
     * 获取Token过期时间
     * 
     * @param token JWT Token
     * @return 过期时间
     */
    public Date getExpiration(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration();
    }
    
    // 公共常量访问方法
    public String getTokenPrefix() {
        return jwtProperties.getTokenPrefix();
    }
    
    public String getHeaderName() {
        return jwtProperties.getHeaderName();
    }
    
    /**
     * 生成Refresh Token
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @return Refresh Token
     */
    public String generateRefreshToken(Long userId, String username, Integer role) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + REFRESH_TOKEN_EXPIRATION);
        
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("role", role)
                .claim("tokenType", "refresh")
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSignKey())
                .compact();
    }
    
    /**
     * 生成Access Token和Refresh Token并存储到Redis
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @param singleDevice 是否单设备登录
     * @return 包含Access Token和Refresh Token的Map
     */
    public Map<String, String> generateTokensWithRedis(Long userId, String username, Integer role, boolean singleDevice) {
        // 生成Access Token
        String accessToken = generateToken(userId, username, role);
        
        // 生成Refresh Token
        String refreshToken = generateRefreshToken(userId, username, role);
        
        // 存储Token到Redis
        redisTokenManager.storeAccessToken(accessToken, userId, username, role, singleDevice);
        redisTokenManager.storeRefreshToken(refreshToken, userId, username, role);
        
        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", refreshToken);
        
        return tokens;
    }
    
    /**
     * 验证Refresh Token是否有效
     * 
     * @param refreshToken Refresh Token
     * @return 是否有效
     */
    public boolean validateRefreshToken(String refreshToken) {
        try {
            log.debug("开始验证refresh token: {}", refreshToken);
            // 移除Bearer前缀（如果存在）
            String cleanToken = refreshToken;
            if (refreshToken.startsWith(jwtProperties.getTokenPrefix())) {
                cleanToken = refreshToken.substring(jwtProperties.getTokenPrefix().length());
                log.debug("移除Bearer前缀后的refresh token: {}", cleanToken);
            }
            
            // 首先验证JWT签名
            log.debug("开始验证Refresh Token签名");
            if (!validateToken(cleanToken)) {
                log.warn("Refresh Token签名验证失败");
                return false;
            }
            
            // 检查tokenType是否为refresh
            Claims claims = parseToken(cleanToken);
            String tokenType = claims.get("tokenType", String.class);
            if (!"refresh".equals(tokenType)) {
                log.warn("Token类型不匹配，期望: refresh, 实际: {}", tokenType);
                return false;
            }
            
            // 然后验证Redis中是否存在
            log.debug("开始验证Redis中refresh token存在性");
            boolean exists = redisTokenManager.refreshTokenExists(cleanToken);
            log.debug("Redis中refresh token存在性验证结果: {}", exists);
            return exists;
            
        } catch (Exception e) {
            log.warn("Refresh Token验证失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 使用Refresh Token刷新Access Token
     * 
     * @param refreshToken Refresh Token
     * @return 新的Access Token信息
     */
    public FrontendTokenRefreshResponseDTO refreshAccessToken(String refreshToken) {
        try {
            // 移除Bearer前缀（如果存在）
            String cleanToken = refreshToken;
            if (refreshToken.startsWith(jwtProperties.getTokenPrefix())) {
                cleanToken = refreshToken.substring(jwtProperties.getTokenPrefix().length());
            }
            
            // 验证Refresh Token
            if (!validateRefreshToken(cleanToken)) {
                log.warn("Refresh Token验证失败");
                return null;
            }
            
            // 从Redis中获取用户信息
            TokenUserInfo userInfo = redisTokenManager.getRefreshTokenUserInfo(cleanToken);
            if (userInfo == null) {
                log.warn("Redis中未找到Refresh Token对应的用户信息");
                return null;
            }
            
            // 生成新的Access Token
            String newAccessToken = generateToken(userInfo.getUserId(), userInfo.getUsername(), userInfo.getRole());
            
            // 删除旧的Access Token（如果存在）
            redisTokenManager.removeAccessTokenByUserId(userInfo.getUserId());
            
            // 存储新的Access Token到Redis
            redisTokenManager.storeAccessToken(newAccessToken, userInfo.getUserId(), userInfo.getUsername(), userInfo.getRole(), true);
            
            // 构建响应对象
            FrontendTokenRefreshResponseDTO response = new FrontendTokenRefreshResponseDTO();
            response.setToken(newAccessToken);
            response.setExpires(System.currentTimeMillis() + jwtProperties.getExpiration());
            
            log.info("Access Token刷新成功，用户ID: {}", userInfo.getUserId());
            return response;
            
        } catch (Exception e) {
            log.error("刷新Access Token失败: {}", e.getMessage(), e);
            return null;
        }
    }
}