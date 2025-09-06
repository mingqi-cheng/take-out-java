package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cmq.constants.StatusConstants;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户实体类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("users")
public class User extends com.cmq.entity.BaseEntity {
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 昵称
     */
    private String nickname;
    
    /**
     * 头像
     */
    private String avatarUrl;
    
    /**
     * 性别: 0-未知 1-男 2-女
     */
    private Integer gender;
    
    /**
     * 生日
     */
    private LocalDate birthday;
    
    /**
     * 角色: 1-顾客 2-商家 3-管理员
     */
    private Integer role = StatusConstants.ROLE_CUSTOMER;
    
    /**
     * 状态: 0-禁用 1-正常
     */
    private Integer status = StatusConstants.ENABLED;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginAt;
}