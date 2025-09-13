package com.cmq.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 商家注册DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-09
 */
@Data
public class MerchantRegisterDTO {
    
    // 用户信息
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]{3,50}$", message = "用户名只能包含字母、数字和下划线")
    private String username;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;
    
    // 商家信息
    @NotBlank(message = "商家名称不能为空")
    @Size(max = 100, message = "商家名称长度不能超过100个字符")
    private String merchantName;
    
    @Size(max = 1000, message = "商家描述长度不能超过1000个字符")
    private String merchantDescription;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "商家联系电话格式不正确")
    private String merchantPhone;
    
    @Size(max = 255, message = "商家地址长度不能超过255个字符")
    private String merchantAddress;
    
    @Size(max = 100, message = "营业时间长度不能超过100个字符")
    private String businessHours;
    
    @DecimalMin(value = "0", message = "配送费不能为负数")
    private java.math.BigDecimal deliveryFee;
    
    @DecimalMin(value = "0", message = "起送金额不能为负数")
    private java.math.BigDecimal minOrderAmount;
}