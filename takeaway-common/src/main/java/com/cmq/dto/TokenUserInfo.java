package com.cmq.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Token用户信息DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TokenUserInfo {
    private Long userId;
    private String username;
    private Integer role;
    private Long createTime;
    private Long lastAccessTime;
    
    public TokenUserInfo(Long userId, String username, Integer role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.createTime = System.currentTimeMillis();
        this.lastAccessTime = System.currentTimeMillis();
    }
}