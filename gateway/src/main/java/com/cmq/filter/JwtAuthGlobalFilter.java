package com.cmq.filter;

import com.cmq.dto.TokenUserInfo;
import com.cmq.utils.JwtUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT验证全局过滤器
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {
    
    private final JwtUtils jwtUtils;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 不需要验证的路径
    private final String[] excludePaths = {
        "/api/users/register",
        "/api/users/login", 
        "/api/users/check/**",
        "/api/token/refresh",     // Token刷新
        "/api/token/validate-refresh", // Refresh Token验证
        "/api/test/**",
        "/api/merchant-register",
        "/api/merchants/active",
        "/api/merchants",
        "/api/dishes",
        "/api/dishes/**",
        "/actuator/**",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/api/health"
    };
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        
        log.debug("Gateway JWT过滤器处理请求: {}", path);
        
        // 检查是否是需要跳过验证的路径
        if (shouldSkipAuth(path)) {
            log.debug("跳过JWT验证的路径: {}", path);
            return chain.filter(exchange);
        }

        // 获取Authorization header
        String authHeader = request.getHeaders().getFirst(jwtUtils.getHeaderName());
        log.debug("请求路径: {}, Authorization Header: {}", path, authHeader);
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(jwtUtils.getTokenPrefix())) {
            log.warn("请求缺少有效的JWT Token: {}", path);
            return handleAuthError(exchange, "未授权访问，请先登录");
        }
        
        try {
            // 验证token（JWT签名 + Redis存在性）
            if (!jwtUtils.validateTokenWithRedis(authHeader)) {
                log.warn("JWT Token验证失败: {}", path);
                return handleAuthError(exchange, "Token无效或已过期");
            }
            
            // 从Redis中获取用户信息
            TokenUserInfo userInfo = jwtUtils.getUserInfoFromRedis(authHeader);
            if (userInfo == null) {
                log.warn("Redis中未找到用户信息: {}", path);
                return handleAuthError(exchange, "Token无效或已过期");
            }
            
            // 自动续期token
            boolean renewed = jwtUtils.refreshTokenExpire(authHeader);
            if (renewed) {
                log.debug("Token自动续期成功，用户ID: {}", userInfo.getUserId());
            }
            
            // 构建新的请求，添加用户信息到header中
            ServerHttpRequest modifiedRequest = request.mutate()
                    .header("X-User-Id", String.valueOf(userInfo.getUserId()))
                    .header("X-User-Name", userInfo.getUsername())
                    .header("X-User-Role", String.valueOf(userInfo.getRole()))
                    .build();
            
            log.debug("JWT验证成功，用户ID: {}, 用户名: {}, 角色: {}", 
                     userInfo.getUserId(), userInfo.getUsername(), userInfo.getRole());
            
            return chain.filter(exchange.mutate().request(modifiedRequest).build());
            
        } catch (Exception e) {
            log.error("JWT Token处理异常: {}", e.getMessage());
            return handleAuthError(exchange, "Token验证异常");
        }
    }
    
    /**
     * 检查路径是否需要跳过认证
     */
    private boolean shouldSkipAuth(String path) {
        log.debug("检查路径是否需要跳过认证: {}", path);
        for (String excludePath : excludePaths) {
            boolean match = pathMatcher.match(excludePath, path);
            log.debug("路径匹配检查: {} <-> {} = {}", excludePath, path, match);
            if (match) {
                return true;
            }
        }
        log.debug("路径需要认证: {}", path);
        return false;
    }
    
    /**
     * 处理认证错误
     */
    private Mono<Void> handleAuthError(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        
        // 构建错误响应
        Map<String, Object> result = new HashMap<>();
        result.put("code", 401);
        result.put("message", message);
        result.put("data", null);
        
        try {
            String body = objectMapper.writeValueAsString(result);
            DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        } catch (JsonProcessingException e) {
            log.error("构建错误响应失败", e);
            DataBuffer buffer = response.bufferFactory().wrap("{\"code\":401,\"message\":\"认证失败\",\"data\":null}".getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        }
    }
    
    @Override
    public int getOrder() {
        // 设置为最高优先级，确保在其他过滤器之前执行
        return Ordered.HIGHEST_PRECEDENCE;
    }
}