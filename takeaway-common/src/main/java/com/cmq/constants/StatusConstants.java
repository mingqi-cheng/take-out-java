package com.cmq.constants;

/**
 * 状态常量
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
public interface StatusConstants {
    
    // 通用状态
    int DISABLED = 0; // 禁用/停业/下架
    int ENABLED = 1;  // 启用/营业/上架
    
    // 订单状态
    int ORDER_PENDING_PAYMENT = 1; // 待付款
    int ORDER_PENDING_ACCEPT = 2;  // 待接单
    int ORDER_ACCEPTED = 3;        // 已接单
    int ORDER_DELIVERING = 4;      // 配送中
    int ORDER_COMPLETED = 5;       // 已完成
    int ORDER_CANCELLED = 6;       // 已取消
    
    // 支付状态
    int PAYMENT_UNPAID = 0;   // 未支付
    int PAYMENT_PAID = 1;     // 已支付
    int PAYMENT_REFUNDED = 2; // 已退款
    
    // 用户角色
    int ROLE_CUSTOMER = 1; // 顾客
    int ROLE_MERCHANT = 2; // 商家
    int ROLE_ADMIN = 3;    // 管理员
    
    // 性别
    int GENDER_UNKNOWN = 0; // 未知
    int GENDER_MALE = 1;    // 男
    int GENDER_FEMALE = 2;  // 女
}