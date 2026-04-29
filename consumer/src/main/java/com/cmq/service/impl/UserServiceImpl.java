package com.cmq.service.impl;

import com.cmq.constants.StatusConstants;
import com.cmq.dto.UserLoginDTO;
import com.cmq.dto.UserRegisterDTO;
import com.cmq.dto.UserUpdateDTO;
import com.cmq.entity.User;
import com.cmq.exception.BusinessException;
import com.cmq.mapper.UserMapper;
import com.cmq.service.UserService;
import com.cmq.utils.PasswordUtils;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserMapper userMapper;
    
    @Override
    @Transactional
    public User register(UserRegisterDTO registerDTO) {
        // 检查用户名是否已存在
        if (userMapper.existsByUsername(registerDTO.getUsername()) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查手机号是否已存在
        if (StringUtils.hasText(registerDTO.getPhone()) && 
            userMapper.existsByPhone(registerDTO.getPhone()) > 0) {
            throw new BusinessException("手机号已被注册");
        }
        
        // 检查邮箱是否已存在
        if (StringUtils.hasText(registerDTO.getEmail()) && 
            userMapper.existsByEmail(registerDTO.getEmail()) > 0) {
            throw new BusinessException("邮箱已被注册");
        }
        
        User user = new User();
        BeanUtils.copyProperties(registerDTO, user);
        
        // 密码加密
        user.setPassword(PasswordUtils.encode(registerDTO.getPassword()));
        
        // 设置默认角色和状态（如果未指定角色，则默认为顾客）
        if (registerDTO.getRole() == null) {
            user.setRole(StatusConstants.ROLE_CUSTOMER);
        }
        user.setStatus(StatusConstants.ENABLED);
        
        if (!StringUtils.hasText(user.getNickname())) {
            user.setNickname(user.getUsername());
        }
        
        userMapper.insert(user);
        return user;
    }
    
    @Override
    public User login(UserLoginDTO loginDTO) {
        User user = userMapper.findByUsernameOrPhone(loginDTO.getAccount());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 密码验证（使用BCrypt加密算法）
        if (!PasswordUtils.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        
        if (user.getStatus() == StatusConstants.DISABLED) {
            throw new BusinessException("账号已被禁用");
        }
        
        // 更新最后登录时间
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);
        
        return user;
    }
    
    @Override
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }
    
    @Override
    @Transactional
    public User updateUser(Long id, UserUpdateDTO updateDTO) {
        User user = getUserById(id);
        
        // 检查手机号是否已被其他用户使用
        if (StringUtils.hasText(updateDTO.getPhone()) && 
            !updateDTO.getPhone().equals(user.getPhone()) &&
            userMapper.existsByPhone(updateDTO.getPhone()) > 0) {
            throw new BusinessException("手机号已被其他用户使用");
        }
        
        // 检查邮箱是否已被其他用户使用
        if (StringUtils.hasText(updateDTO.getEmail()) && 
            !updateDTO.getEmail().equals(user.getEmail()) &&
            userMapper.existsByEmail(updateDTO.getEmail()) > 0) {
            throw new BusinessException("邮箱已被其他用户使用");
        }
        
        BeanUtils.copyProperties(updateDTO, user, "id", "username", "password", "role", "status", "createdAt");
        
        userMapper.updateById(user);
        return user;
    }
    
    @Override
    @Transactional
    public void changePassword(Long id, String oldPassword, String newPassword) {
        User user = getUserById(id);
        
        // 验证原密码（使用BCrypt加密算法）
        if (!PasswordUtils.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        
        // 加密新密码
        user.setPassword(PasswordUtils.encode(newPassword));
        userMapper.updateById(user);
    }
    
    @Override
    @Transactional
    public void updateUserStatus(Long id, Integer status) {
        User user = getUserById(id);
        user.setStatus(status);
        userMapper.updateById(user);
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return userMapper.existsByUsername(username) > 0;
    }
    
    @Override
    public boolean existsByPhone(String phone) {
        return userMapper.existsByPhone(phone) > 0;
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return userMapper.existsByEmail(email) > 0;
    }
    
    @Override
    public R<PageResult<User>> getUsers(String username, String phone, Integer status, Integer pageNum, Integer pageSize) {
        // 使用MyBatis-Plus的分页查询
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> page = 
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        
        if (StringUtils.hasText(username)) {
            queryWrapper.like("username", username);
        }
        if (StringUtils.hasText(phone)) {
            queryWrapper.like("phone", phone);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("created_at");
        
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<User> resultPage = userMapper.selectPage(page, queryWrapper);
        
        PageResult<User> pageResult = new PageResult<>();
        pageResult.setTotal(resultPage.getTotal());
        pageResult.setRecords(resultPage.getRecords());
        pageResult.setPage((int) resultPage.getCurrent());
        pageResult.setSize((int) resultPage.getSize());
        
        return R.success(pageResult);
    }
    
    @Override
    public R<Map<String, Object>> getUserStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取用户总数
        long totalUsers = userMapper.selectCount(null);
        statistics.put("totalUsers", totalUsers);
        
        // 获取正常状态用户数
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User> enabledQuery = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        enabledQuery.eq("status", StatusConstants.ENABLED);
        long enabledUsers = userMapper.selectCount(enabledQuery);
        statistics.put("enabledUsers", enabledUsers);
        
        // 获取禁用状态用户数
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User> disabledQuery = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        disabledQuery.eq("status", StatusConstants.DISABLED);
        long disabledUsers = userMapper.selectCount(disabledQuery);
        statistics.put("disabledUsers", disabledUsers);
        
        return R.success(statistics);
    }
}