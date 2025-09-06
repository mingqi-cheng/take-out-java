package com.cmq.controller;

import com.cmq.utils.PasswordUtils;
import com.cmq.vo.R;
import lombok.Data;
import org.springframework.web.bind.annotation.*;

/**
 * 密码加密测试控制器（仅用于开发测试）
 *
 * @author cmq
 * @CreateTime: 2025-09-06
 */
@RestController
@RequestMapping("/api/test/password")
public class PasswordTestController {
    
    /**
     * 测试密码加密
     */
    @PostMapping("/encrypt")
    public R<PasswordTestResult> testEncrypt(@RequestBody PasswordTestRequest request) {
        String rawPassword = request.getPassword();
        String encryptedPassword = PasswordUtils.encode(rawPassword);
        
        // 验证加密后的密码
        boolean matches = PasswordUtils.matches(rawPassword, encryptedPassword);
        
        PasswordTestResult result = new PasswordTestResult();
        result.setRawPassword(rawPassword);
        result.setEncryptedPassword(encryptedPassword);
        result.setMatches(matches);
        result.setDescription("密码加密测试结果");
        
        return R.success("密码加密测试完成", result);
    }
    
    /**
     * 测试密码验证
     */
    @PostMapping("/verify")
    public R<Boolean> testVerify(@RequestBody PasswordVerifyRequest request) {
        boolean matches = PasswordUtils.matches(request.getRawPassword(), request.getEncryptedPassword());
        return R.success("密码验证完成", matches);
    }
    
    @Data
    public static class PasswordTestRequest {
        private String password;
    }
    
    @Data
    public static class PasswordVerifyRequest {
        private String rawPassword;
        private String encryptedPassword;
    }
    
    @Data
    public static class PasswordTestResult {
        private String rawPassword;
        private String encryptedPassword;
        private Boolean matches;
        private String description;
    }
}