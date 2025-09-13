package com.cmq.interceptor;

import com.cmq.dto.TokenUserInfo;
import com.cmq.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT拦截器
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {
    
    private final JwtUtils jwtUtils;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取Authorization header
        String authHeader = request.getHeader(jwtUtils.getHeaderName());
        
        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith(jwtUtils.getTokenPrefix())) {

            log.warn("请求缺少有效的JWT Token: {}", request.getRequestURI());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未授权访问，请先登录\",\"data\":null}");
            return false;
        }
        
        try {
            // 验证token（JWT签名 + Redis存在性）
            if (!jwtUtils.validateTokenWithRedis(authHeader)) {

                log.warn("JWT Token验证失败: {}", request.getRequestURI());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\",\"data\":null}");
                return false;
            }
            
            // 从Redis中获取用户信息
            TokenUserInfo userInfo = jwtUtils.getUserInfoFromRedis(authHeader);
            if (userInfo == null) {
                log.warn("Redis中未找到用户信息: {}", request.getRequestURI());
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\",\"data\":null}");
                return false;
            }
            
            // 自动续期token
            boolean renewed = jwtUtils.refreshTokenExpire(authHeader);
            if (renewed) {
                log.debug("Token自动续期成功，用户ID: {}", userInfo.getUserId());
            }
            
            // 检查是否需要刷新token，并在response中添加header
            boolean needRefresh = jwtUtils.needRefreshToken(authHeader);
            if (needRefresh) {
                response.setHeader("X-Token-Need-Refresh", "true");
                log.debug("Token需要刷新，用户ID: {}", userInfo.getUserId());
            }
            
            // 设置用户信息到request属性中
            request.setAttribute("userId", userInfo.getUserId());
            request.setAttribute("username", userInfo.getUsername());
            request.setAttribute("role", userInfo.getRole());
            
            log.debug("JWT验证成功，用户ID: {}, 用户名: {}, 角色: {}", 
                     userInfo.getUserId(), userInfo.getUsername(), userInfo.getRole());
            return true;
            
        } catch (Exception e) {
            log.error("JWT Token处理异常: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token验证异常\",\"data\":null}");
            return false;
        }
    }
}