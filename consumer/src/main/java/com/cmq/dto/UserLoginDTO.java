package com.cmq.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class UserLoginDTO {

    @NotBlank(message = "账号不能为空")
    private String account; // 用户名或手机号

    @NotBlank(message = "密码不能为空")
    private String password;
}