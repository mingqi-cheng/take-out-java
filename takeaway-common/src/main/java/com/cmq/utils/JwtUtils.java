package com.cmq.utils;

import com.cmq.service.RedisTokenManager;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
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
    
    // JWT密钥（实际项目中应该配置在配置文件中）
    private static final String SECRET = "mySecretKeyForTakeawayServiceSystemJwtTokenGenerationAndValidation2025";
    
    // Token过期时间（7天）
    private static final long EXPIRATION = 7 * 24 * 60 * 60 * 1000L;
    
    // Token前缀
    public static final String TOKEN_PREFIX = "Bearer ";
    
    // Header名称
    public static final String HEADER_NAME = "Authorization";
    
    /**
     * 获取签名密钥
     */
    private static SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }
    
    /**
     * 生成JWT Token
     * 
     * @param userId 用户ID
     * @param username 用户名
     * @param role 用户角色
     * @return JWT Token
     */
    public static String generateToken(Long userId, String username, Integer role) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION);
        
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
    public static String generateToken(Long userId, String username, Integer role, Map<String, Object> claims) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + EXPIRATION);
        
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
    public static Claims parseToken(String token) {
        try {
            // 移除Bearer前缀
            if (token.startsWith(TOKEN_PREFIX)) {
                token = token.substring(TOKEN_PREFIX.length());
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
    public static boolean validateToken(String token) {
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
    public static Long getUserId(String token) {
        Claims claims = parseToken(token);
        return Long.valueOf(claims.getSubject());
    }
    
    /**
     * 从Token中获取用户名
     * 
     * @param token JWT Token
     * @return 用户名
     */
    public static String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }
    
    /**
     * 从Token中获取用户角色
     * 
     * @param token JWT Token
     * @return 用户角色
     */
    public static Integer getRole(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", Integer.class);
    }
    
    /**
     * 检查Token是否过期
     * 
     * @param token JWT Token
     * @return 是否过期
     */
    public static boolean isTokenExpired(String token) {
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
        redisTokenManager.storeToken(token, userId, username, role, singleDevice);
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
            // 移除Bearer前缀（如果存在）
            String cleanToken = token;
            if (token.startsWith(TOKEN_PREFIX)) {
                cleanToken = token.substring(TOKEN_PREFIX.length());
            }
            
            // 首先验证JWT签名
            if (!validateToken(cleanToken)) {
                return false;
            }
            
            // 然后验证Redis中是否存在
            return redisTokenManager.tokenExists(cleanToken);
            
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
    public RedisTokenManager.TokenUserInfo getUserInfoFromRedis(String token) {
        // 移除Bearer前缀（如果存在）
        String cleanToken = token;
        if (token.startsWith(TOKEN_PREFIX)) {
            cleanToken = token.substring(TOKEN_PREFIX.length());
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
        if (token.startsWith(TOKEN_PREFIX)) {
            cleanToken = token.substring(TOKEN_PREFIX.length());
        }
        return redisTokenManager.refreshToken(cleanToken);
    }
    
    /**
     * 注销Token（从 Redis 中删除）
     * 
     * @param token JWT Token
     */
    public void logoutToken(String token) {
        // 移除Bearer前缀（如果存在）
        String cleanToken = token;
        if (token.startsWith(TOKEN_PREFIX)) {
            cleanToken = token.substring(TOKEN_PREFIX.length());
        }
        redisTokenManager.removeToken(cleanToken);
    }
    
    /**
     * 获取Token过期时间
     * 
     * @param token JWT Token
     * @return 过期时间
     */
    public static Date getExpiration(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration();
    }
}