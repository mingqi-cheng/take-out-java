package com.cmq.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 用户地址DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class UserAddressDTO {
    
    private Long id;
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 50, message = "收货人姓名长度不能超过50个字符")
    private String name;
    
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Size(max = 50, message = "省份长度不能超过50个字符")
    private String province;
    
    @Size(max = 50, message = "城市长度不能超过50个字符")
    private String city;
    
    @Size(max = 50, message = "区县长度不能超过50个字符")
    private String district;
    
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 255, message = "详细地址长度不能超过255个字符")
    private String detail;
    
    @DecimalMin(value = "-90", message = "纬度范围错误")
    @DecimalMax(value = "90", message = "纬度范围错误")
    private BigDecimal latitude;
    
    @DecimalMin(value = "-180", message = "经度范围错误")
    @DecimalMax(value = "180", message = "经度范围错误")
    private BigDecimal longitude;
    
    private Boolean isDefault = false;
    
    @Size(max = 20, message = "地址标签长度不能超过20个字符")
    private String tag;
}