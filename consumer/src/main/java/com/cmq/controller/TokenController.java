package com.cmq.controller;

import com.cmq.dto.TokenRefreshResponseDTO;
import com.cmq.utils.JwtUtils;
import com.cmq.vo.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * Token管理控制器
 * 提供Token刷新等操作
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Slf4j
@RestController
@RequestMapping("/api/token")
@RequiredArgsConstructor
public class TokenController {
    
    private final JwtUtils jwtUtils;
    
    /**
     * 检查Token状态
     * 返回是否需要刷新Token
     */
    @GetMapping("/status")
    public R<TokenRefreshResponseDTO> checkTokenStatus(HttpServletRequest request) {
        String authHeader = request.getHeader(jwtUtils.getHeaderName());
        
        if (authHeader == null || !authHeader.startsWith(jwtUtils.getTokenPrefix())) {
            return R.error(401, "未提供有效的Token");
        }
        
        try {
            // 检查Token是否需要刷新
            boolean needRefresh = jwtUtils.needRefreshToken(authHeader);
            
            TokenRefreshResponseDTO response = new TokenRefreshResponseDTO();
            response.setNeedRefresh(needRefresh);
            
            if (needRefresh) {
                // 如果需要刷新，生成新的Token
                response = jwtUtils.refreshToken(authHeader);
                log.info("Token已刷新，用户ID: {}", jwtUtils.getUserInfoFromRedis(authHeader).getUserId());
            }
            
            return R.success(response);
        } catch (Exception e) {
            log.error("检查Token状态失败: {}", e.getMessage(), e);
            return R.error(500, "检查Token状态失败");
        }
    }
    
    /**
     * 刷新Token
     * 生成新的Token并返回
     */
    @PostMapping("/refresh")
    public R<TokenRefreshResponseDTO> refreshToken(HttpServletRequest request) {
        String authHeader = request.getHeader(jwtUtils.getHeaderName());
        
        if (authHeader == null || !authHeader.startsWith(jwtUtils.getTokenPrefix())) {
            return R.error(401, "未提供有效的Token");
        }
        
        try {
            TokenRefreshResponseDTO response = jwtUtils.refreshToken(authHeader);
            
            if (response == null) {
                return R.error(401, "Token无效或已过期");
            }
            
            log.info("Token刷新成功");
            return R.success("Token刷新成功", response);
        } catch (Exception e) {
            log.error("刷新Token失败: {}", e.getMessage(), e);
            return R.error(500, "刷新Token失败");
        }
    }
}