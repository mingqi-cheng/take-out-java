package com.cmq.controller;

import com.cmq.dto.UserLoginDTO;
import com.cmq.dto.UserLoginResponseDTO;
import com.cmq.dto.UserRegisterDTO;
import com.cmq.dto.UserUpdateDTO;
import com.cmq.entity.User;
import com.cmq.service.UserService;
import com.cmq.utils.JwtUtils;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户管理控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final JwtUtils jwtUtils;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public R<User> register(@Valid @RequestBody UserRegisterDTO registerDTO) {
        User user = userService.register(registerDTO);
        return R.success("注册成功", user);
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public R<UserLoginResponseDTO> login(@Valid @RequestBody UserLoginDTO loginDTO) {
        User user = userService.login(loginDTO);
        
        // 生成Access Token和Refresh Token并存储到Redis（支持单设备登录）
        Map<String, String> tokens = jwtUtils.generateTokensWithRedis(user.getId(), user.getUsername(), user.getRole(), true);
        
        // 计算Access Token过期时间（30分钟）
        Long accessTokenExpiresAt = System.currentTimeMillis() + (30 * 60 * 1000L);
        
        // 构建响应对象
        UserLoginResponseDTO response = new UserLoginResponseDTO();
        response.setToken(tokens.get("accessToken"));
        response.setTokenType("Bearer");
        response.setExpiresAt(accessTokenExpiresAt);
        response.setRefreshToken(tokens.get("refreshToken"));
        response.setUserInfo(UserLoginResponseDTO.fromUser(user));
        
        return R.success("登录成功", response);
    }
    
    /**
     * 用户注销
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        String authHeader = request.getHeader(jwtUtils.getHeaderName());
        if (authHeader != null && authHeader.startsWith(jwtUtils.getTokenPrefix())) {
            jwtUtils.logoutToken(authHeader);
        }
        return R.success("注销成功");
    }
    
    /**
     * 获取用户信息
     */
    @GetMapping("/{id}")
    public R<Map<String, Object>> getUser(@PathVariable Long id) {
        User user = userService.getUserById(id);
        
        // 将User转换为Map
        Map<String, Object> userMap = new HashMap<>();
        if (user != null) {
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("phone", user.getPhone());
            userMap.put("email", user.getEmail());
            userMap.put("nickname", user.getNickname());

            userMap.put("gender", user.getGender());
            userMap.put("status", user.getStatus());
            userMap.put("role", user.getRole());
            userMap.put("createdAt", user.getCreatedAt());
            userMap.put("updatedAt", user.getUpdatedAt());
            userMap.put("lastLoginAt", user.getLastLoginAt());
        }
        
        return R.success(userMap);
    }
    
    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public R<User> updateUser(@PathVariable Long id,
                             @Valid @RequestBody UserUpdateDTO updateDTO) {
        User user = userService.updateUser(id, updateDTO);
        return R.success("信息更新成功", user);
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/{id}/password")
    public R<String> changePassword(@PathVariable Long id,
                                 @RequestParam String oldPassword,
                                 @RequestParam String newPassword) {
        userService.changePassword(id, oldPassword, newPassword);
        return R.success("密码修改成功");
    }
    
    /**
     * 更新用户状态
     */
    @PatchMapping("/{id}/status")
    public R<String> updateUserStatus(@PathVariable Long id,
                                   @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return R.success("状态更新成功");
    }
    
    /**
     * 检查用户名是否存在
     */
    @GetMapping("/check/username")
    public R<Boolean> checkUsername(@RequestParam String username) {
        boolean exists = userService.existsByUsername(username);
        return R.success(exists);
    }
    
    /**
     * 检查手机号是否存在
     */
    @GetMapping("/check/phone")
    public R<Boolean> checkPhone(@RequestParam String phone) {
        boolean exists = userService.existsByPhone(phone);
        return R.success(exists);
    }
    
    /**
     * 检查邮箱是否存在
     */
    @GetMapping("/check/email")
    public R<Boolean> checkEmail(@RequestParam String email) {
        boolean exists = userService.existsByEmail(email);
        return R.success(exists);
    }
    
    /**
     * 分页查询用户列表（admin专用）
     * Feign客户端调用路径：/api/users
     */
    @GetMapping
    public R<PageResult<User>> getUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return userService.getUsers(username, phone, status, pageNum, pageSize);
    }
    
    /**
     * 获取用户统计数据（admin专用）
     * Feign客户端调用路径：/api/users/admin/statistics
     */
    @GetMapping("/admin/statistics")
    public R<Map<String, Object>> getUserStatistics() {
        return userService.getUserStatistics();
    }
}