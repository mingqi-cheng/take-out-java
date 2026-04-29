package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理员实体类
 * 
 * @author cmq
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("admins")
public class Admin extends BaseEntity {
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 真实姓名
     */
    private String realName;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 头像
     */
    private String avatarUrl;
    
    /**
     * 角色: SUPER_ADMIN-超级管理员 ADMIN-普通管理员
     */
    private String role;
    
    /**
     * 状态: 0-禁用 1-正常
     */
    private Integer status;
}
