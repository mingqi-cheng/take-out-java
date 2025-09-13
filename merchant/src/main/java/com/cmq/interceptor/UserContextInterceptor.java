package com.cmq.interceptor;

import com.cmq.context.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 用户信息提取拦截器
 * 从Gateway传递的Header中提取用户信息并设置到UserContext
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
@Slf4j
@Component
public class UserContextInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从Header中获取用户信息
        String userIdStr = request.getHeader(UserContext.USER_ID_HEADER);
        String username = request.getHeader(UserContext.USER_NAME_HEADER);
        String roleStr = request.getHeader(UserContext.USER_ROLE_HEADER);
        
        // 设置用户信息到上下文
        if (StringUtils.hasText(userIdStr)) {
            try {
                UserContext.setUserId(Long.valueOf(userIdStr));
            } catch (NumberFormatException e) {
                log.warn("用户ID格式错误: {}", userIdStr);
            }
        }
        
        if (StringUtils.hasText(username)) {
            UserContext.setUsername(username);
        }
        
        if (StringUtils.hasText(roleStr)) {
            try {
                UserContext.setRole(Integer.valueOf(roleStr));
            } catch (NumberFormatException e) {
                log.warn("用户角色格式错误: {}", roleStr);
            }
        }
        
        log.debug("用户上下文设置完成 - UserId: {}, Username: {}, Role: {}", 
                 UserContext.getUserId(), UserContext.getUsername(), UserContext.getRole());
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清除线程本地存储，避免内存泄漏
        UserContext.clear();
        log.debug("用户上下文已清理");
    }
}