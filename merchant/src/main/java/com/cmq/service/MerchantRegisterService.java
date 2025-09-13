package com.cmq.service;

import com.cmq.dto.MerchantRegisterDTO;
import com.cmq.entity.Merchant;


/**
 * 商家注册服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-09
 */
public interface MerchantRegisterService {
    
    /**
     * 商家注册
     * 
     * @param registerDTO 商家注册信息
     * @return 注册成功的商家信息
     */
    Merchant registerMerchant(MerchantRegisterDTO registerDTO);
    
    /**
     * 验证用户信息是否可用（用户名、手机号、邮箱）
     * 
     * @param username 用户名
     * @param phone 手机号
     * @param email 邮箱
     * @return 是否可用
     */
    boolean validateUserInfo(String username, String phone, String email);
}