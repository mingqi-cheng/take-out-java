package com.cmq.vo;

import com.cmq.entity.OrderItem;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情VO
 *
 * @author cmq
 * @CreateTime: 2025-09-14
 */
@Data
public class OrderDetailVO {
    
    /**
     * 订单ID
     */
    private Long id;
    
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
    private BigDecimal deliveryFee;
    
    /**
     * 优惠金额
     */
    private BigDecimal discountAmount;
    
    /**
     * 实付金额
     */
    private BigDecimal actualAmount;
    
    /**
     * 订单状态
     */
    private Integer status;
    
    /**
     * 支付状态
     */
    private Integer paymentStatus;
    
    /**
     * 支付方式
     */
    private String paymentMethod;
    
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
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 订单项列表
     */
    private List<OrderItem> orderItems;
}