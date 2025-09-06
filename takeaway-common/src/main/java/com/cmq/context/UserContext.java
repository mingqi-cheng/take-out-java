package com.cmq.context;

/**
 * 用户上下文工具类
 * 用于在微服务中获取当前登录用户信息
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
public class UserContext {
    
    // Header名称常量
    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_NAME_HEADER = "X-User-Name";
    public static final String USER_ROLE_HEADER = "X-User-Role";
    
    // ThreadLocal存储用户信息
    private static final ThreadLocal<Long> userIdHolder = new ThreadLocal<>();
    private static final ThreadLocal<String> usernameHolder = new ThreadLocal<>();
    private static final ThreadLocal<Integer> roleHolder = new ThreadLocal<>();
    
    /**
     * 设置用户ID
     */
    public static void setUserId(Long userId) {
        userIdHolder.set(userId);
    }
    
    /**
     * 获取用户ID
     */
    public static Long getUserId() {
        return userIdHolder.get();
    }
    
    /**
     * 设置用户名
     */
    public static void setUsername(String username) {
        usernameHolder.set(username);
    }
    
    /**
     * 获取用户名
     */
    public static String getUsername() {
        return usernameHolder.get();
    }
    
    /**
     * 设置用户角色
     */
    public static void setRole(Integer role) {
        roleHolder.set(role);
    }
    
    /**
     * 获取用户角色
     */
    public static Integer getRole() {
        return roleHolder.get();
    }
    
    /**
     * 清除当前线程的用户信息
     */
    public static void clear() {
        userIdHolder.remove();
        usernameHolder.remove();
        roleHolder.remove();
    }
    
    /**
     * 检查是否已登录
     */
    public static boolean isAuthenticated() {
        return getUserId() != null;
    }
    
    /**
     * 检查当前用户是否是管理员
     */
    public static boolean isAdmin() {
        Integer role = getRole();
        return role != null && role == 3; // 3代表管理员角色
    }
    
    /**
     * 检查当前用户是否是商家
     */
    public static boolean isMerchant() {
        Integer role = getRole();
        return role != null && role == 2; // 2代表商家角色
    }
    
    /**
     * 检查当前用户是否是顾客
     */
    public static boolean isCustomer() {
        Integer role = getRole();
        return role != null && role == 1; // 1代表顾客角色
    }
}