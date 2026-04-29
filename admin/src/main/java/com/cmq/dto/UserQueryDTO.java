package com.cmq.dto;

import lombok.Data;

/**
 * 用户查询DTO
 * 
 * @author cmq
 */
@Data
public class UserQueryDTO {
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 用户状态: 0-禁用 1-正常
     */
    private Integer status;
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
