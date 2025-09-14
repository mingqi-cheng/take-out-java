package com.cmq.controller;

import com.cmq.dto.FrontendTokenRefreshResponseDTO;
import com.cmq.dto.TokenRefreshResponseDTO;
import com.cmq.utils.JwtUtils;
import com.cmq.vo.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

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
     * 刷新Access Token
     * 使用Refresh Token生成新的Access Token并返回
     */
    @PostMapping("/refresh")
    public R<FrontendTokenRefreshResponseDTO> refreshAccessToken(HttpServletRequest request) {
        String authHeader = request.getHeader(jwtUtils.getHeaderName());
        
        if (authHeader == null || !authHeader.startsWith(jwtUtils.getTokenPrefix())) {
            return R.error(401, "未提供有效的Refresh Token");
        }
        
        try {
            FrontendTokenRefreshResponseDTO response = jwtUtils.refreshAccessToken(authHeader);
            
            if (response == null) {
                return R.error(401, "Refresh Token无效或已过期");
            }
            
            log.info("Access Token刷新成功");
            return R.success("操作成功", response);
        } catch (Exception e) {
            log.error("刷新Access Token失败: {}", e.getMessage(), e);
            return R.error(500, "刷新Access Token失败");
        }
    }
    
    /**
     * 验证Refresh Token
     */
    @PostMapping("/validate-refresh")
    public R<Boolean> validateRefreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        
        if (refreshToken == null) {
            return R.error(400, "未提供Refresh Token");
        }
        
        try {
            boolean isValid = jwtUtils.validateRefreshToken(refreshToken);
            return R.success("验证成功", isValid);
        } catch (Exception e) {
            log.error("验证Refresh Token失败: {}", e.getMessage(), e);
            return R.error(500, "验证Refresh Token失败");
        }
    }
}