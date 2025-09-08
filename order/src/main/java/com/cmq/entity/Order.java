package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cmq.constants.StatusConstants;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("orders")
public class Order extends com.cmq.entity.BaseEntity {
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 商家ID
     */
    private Long merchantId;
    
    /**
     * 商家名称
     */
    private String merchantName;
    
    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;
    
    /**
     * 配送费
     */
    private BigDecimal deliveryFee = BigDecimal.ZERO;
    
    /**
     * 优惠金额
     */
    private BigDecimal discountAmount = BigDecimal.ZERO;
    
    /**
     * 实付金额
     */
    private BigDecimal actualAmount;
    
    /**
     * 订单状态: 1-待付款 2-待接单 3-已接单 4-配送中 5-已完成 6-已取消
     */
    private Integer status = StatusConstants.ORDER_PENDING_PAYMENT;
    
    /**
     * 支付状态: 0-未支付 1-已支付 2-已退款
     */
    private Integer paymentStatus = StatusConstants.PAYMENT_UNPAID;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
    /**
     * 支付宝交易号
     */
    private String alipayTradeNo;
    
    /**
     * 配送地址
     */
    private String deliveryAddress;
    
    /**
     * 收货电话
     */
    private String deliveryPhone;
    
    /**
     * 收货人姓名
     */
    private String deliveryName;
    
    /**
     * 用户名（下单用户的真实姓名）
     */
    private String username;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 预计送达时间
     */
    private LocalDateTime estimatedDeliveryTime;
    
    /**
     * 实际送达时间
     */
    private LocalDateTime actualDeliveryTime;
    
    /**
     * 取消原因
     */
    private String cancelReason;
}