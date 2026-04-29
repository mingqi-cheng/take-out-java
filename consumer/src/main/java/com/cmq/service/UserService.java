package com.cmq.service;



import com.cmq.dto.UserLoginDTO;
import com.cmq.dto.UserRegisterDTO;
import com.cmq.dto.UserUpdateDTO;
import com.cmq.entity.User;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;

import java.util.Map;

/**
 * 用户服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
public interface UserService {
    
    /**
     * 用户注册
     */
    User register(UserRegisterDTO registerDTO);
    
    /**
     * 用户登录
     */
    User login(UserLoginDTO loginDTO);
    
    /**
     * 根据ID获取用户信息
     */
    User getUserById(Long id);
    
    /**
     * 更新用户信息
     */
    User updateUser(Long id, UserUpdateDTO updateDTO);
    
    /**
     * 修改密码
     */
    void changePassword(Long id, String oldPassword, String newPassword);
    
    /**
     * 更新用户状态
     */
    void updateUserStatus(Long id, Integer status);
    
    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 检查手机号是否存在
     */
    boolean existsByPhone(String phone);
    
    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 分页查询用户列表（admin专用）
     */
    R<PageResult<User>> getUsers(String username, String phone, Integer status, Integer pageNum, Integer pageSize);
    
    /**
     * 获取用户统计数据（admin专用）
     */
    R<Map<String, Object>> getUserStatistics();
}