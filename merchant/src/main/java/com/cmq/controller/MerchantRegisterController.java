package com.cmq.controller;

import com.cmq.dto.MerchantRegisterDTO;
import com.cmq.entity.Merchant;
import com.cmq.service.MerchantRegisterService;
import com.cmq.vo.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商家注册控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-09
 */
@RestController
@RequestMapping("/api/merchant-register")
@RequiredArgsConstructor
public class MerchantRegisterController {
    
    private final MerchantRegisterService merchantRegisterService;
    
    /**
     * 商家注册
     */
    @PostMapping
    public R<Merchant> registerMerchant(@Valid @RequestBody MerchantRegisterDTO registerDTO) {
        Merchant merchant = merchantRegisterService.registerMerchant(registerDTO);
        return R.success("商家注册成功", merchant);
    }
    
    /**
     * 验证用户信息是否可用
     */
    @GetMapping("/validate")
    public R<Boolean> validateUserInfo(@RequestParam(required = false) String username,
                                     @RequestParam(required = false) String phone,
                                     @RequestParam(required = false) String email) {
        try {
            boolean isValid = merchantRegisterService.validateUserInfo(username, phone, email);
            return R.success("信息可用", isValid);
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }
}