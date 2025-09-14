package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cmq.constants.StatusConstants;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商家实体类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("merchants")
public class Merchant extends com.cmq.entity.BaseEntity {
    /**
     * 商家ID
     */
    private Long UserId;
    /**
     * 商家名称
     */
    private String name;
    
    /**
     * 商家描述
     */
    private String description;
    
    /**
     * 商家logo
     */
    private String logoUrl;
    
    /**
     * 封面图片
     */
    private String coverUrl;
    
    /**
     * 联系电话
     */
    private String phone;
    
    /**
     * 商家地址
     */
    private String address;
    
    /**
     * 纬度
     */
    private BigDecimal latitude;
    
    /**
     * 经度
     */
    private BigDecimal longitude;
    
    /**
     * 营业时间
     */
    private String businessHours;
    
    /**
     * 配送费
     */
    private BigDecimal deliveryFee = BigDecimal.ZERO;
    
    /**
     * 起送金额
     */
    private BigDecimal minOrderAmount = BigDecimal.ZERO;
    
    /**
     * 评分
     */
    private BigDecimal rating = BigDecimal.ZERO;
    
    /**
     * 状态: 0-停业 1-营业
     */
    private Integer status = StatusConstants.ENABLED;
    
    /**
     * 关联用户ID
     */
    private Long userId;
    /**
     * 销量
     */
    private Integer salesVolume = 0;
}