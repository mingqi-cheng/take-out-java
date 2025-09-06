package com.cmq.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * 用户信息更新DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class UserUpdateDTO {
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;
    
    private String avatarUrl;
    
    @Min(value = 0, message = "性别值错误")
    @Max(value = 2, message = "性别值错误")
    private Integer gender;
    
    @Past(message = "生日不能是未来日期")
    private LocalDate birthday;
}