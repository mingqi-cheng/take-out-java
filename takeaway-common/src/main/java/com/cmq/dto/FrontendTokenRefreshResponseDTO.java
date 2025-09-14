package com.cmq.dto;

import lombok.Data;

/**
 * 前端Token刷新响应DTO
 * 用于匹配前端无感刷新Token的响应格式要求
 *
 * @author cmq
 * @CreateTime: 2025-09-13
 */
@Data
public class FrontendTokenRefreshResponseDTO {
    /**
     * 新的JWT Token
     */
    private String token;
    
    /**
     * 过期时间（时间戳）
     */
    private Long expires;
}