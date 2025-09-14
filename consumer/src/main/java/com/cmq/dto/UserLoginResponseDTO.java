package com.cmq.dto;

import com.cmq.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户登录响应DTO
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserLoginResponseDTO {
    
    /**
     * JWT Token
     */
    private String token;
    
    /**
     * Token类型
     */
    private String tokenType = "Bearer";
    
    /**
     * Token过期时间（毫秒时间戳）
     */
    private Long expiresAt;
    
    /**
     * Refresh Token
     */
    private String refreshToken;
    
    /**
     * 用户信息
     */
    private UserInfoDTO userInfo;
    
    /**
     * 用户信息DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfoDTO {
        private Long id;
        private String username;
        private String nickname;
        private String phone;
        private String email;
        private Integer gender;
        private Integer role;
        private Integer status;
    }
    
    /**
     * 从User实体创建UserInfoDTO
     */
    public static UserInfoDTO fromUser(User user) {
        UserInfoDTO userInfo = new UserInfoDTO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setNickname(user.getNickname());
        userInfo.setPhone(user.getPhone());
        userInfo.setEmail(user.getEmail());
        userInfo.setGender(user.getGender());
        userInfo.setRole(user.getRole());
        userInfo.setStatus(user.getStatus());
        return userInfo;
    }
}