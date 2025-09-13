package com.cmq.dto;

import lombok.Data;

/**
 * Token刷新响应DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
public class TokenRefreshResponseDTO {
    /**
     * 新的JWT Token
     */
    private String token;
    
    /**
     * Token类型
     */
    private String tokenType = "Bearer";
    
    /**
     * 过期时间（时间戳）
     */
    private Long expiresAt;
    
    /**
     * 是否需要刷新token
     */
    private Boolean needRefresh = false;
}