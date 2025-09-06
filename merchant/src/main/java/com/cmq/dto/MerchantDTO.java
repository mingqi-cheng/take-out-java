package com.cmq.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商家创建/更新DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class MerchantDTO {
    
    private Long id;
    
    @NotBlank(message = "商家名称不能为空")
    @Size(max = 100, message = "商家名称长度不能超过100个字符")
    private String name;
    
    @Size(max = 1000, message = "商家描述长度不能超过1000个字符")
    private String description;
    
    private String logoUrl;
    
    private String coverUrl;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Size(max = 255, message = "地址长度不能超过255个字符")
    private String address;
    
    @DecimalMin(value = "-90", message = "纬度范围错误")
    @DecimalMax(value = "90", message = "纬度范围错误")
    private BigDecimal latitude;
    
    @DecimalMin(value = "-180", message = "经度范围错误")
    @DecimalMax(value = "180", message = "经度范围错误")
    private BigDecimal longitude;
    
    @Size(max = 100, message = "营业时间长度不能超过100个字符")
    private String businessHours;
    
    @DecimalMin(value = "0", message = "配送费不能为负数")
    private BigDecimal deliveryFee;
    
    @DecimalMin(value = "0", message = "起送金额不能为负数")
    private BigDecimal minOrderAmount;
    
    @Min(value = 0, message = "状态值错误")
    @Max(value = 1, message = "状态值错误")
    private Integer status;
    
    private Long userId;
}