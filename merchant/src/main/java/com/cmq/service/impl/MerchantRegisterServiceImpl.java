package com.cmq.service.impl;

import com.cmq.constants.StatusConstants;
import com.cmq.dto.MerchantRegisterDTO;
import com.cmq.entity.Merchant;
import com.cmq.entity.User;
import com.cmq.exception.BusinessException;
import com.cmq.mapper.MerchantMapper;
import com.cmq.mapper.UserMapper;
import com.cmq.service.MerchantRegisterService;
import com.cmq.utils.PasswordUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 商家注册服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-09
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantRegisterServiceImpl implements MerchantRegisterService {
    
    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    
    @Override
    @Transactional
    public Merchant registerMerchant(MerchantRegisterDTO registerDTO) {
        // 验证用户信息是否可用
        if (!validateUserInfo(registerDTO.getUsername(), registerDTO.getPhone(), registerDTO.getEmail())) {
            throw new BusinessException("用户信息已被占用");
        }
        
        try {
            // 1. 创建用户账户
            User user = new User();
            user.setUsername(registerDTO.getUsername());
            user.setPassword(PasswordUtils.encode(registerDTO.getPassword()));
            user.setPhone(registerDTO.getPhone());
            user.setEmail(registerDTO.getEmail());
            user.setNickname(registerDTO.getNickname() != null && !registerDTO.getNickname().isEmpty() 
                ? registerDTO.getNickname() : registerDTO.getUsername());
            user.setRole(StatusConstants.ROLE_MERCHANT); // 设置为商家角色
            user.setStatus(StatusConstants.ENABLED); // 默认启用状态
            userMapper.insert(user);
            Long userId = user.getId(); // 插入后获取自增ID

            // 2. 创建商家信息
            Merchant merchant = new Merchant();
            merchant.setId(userId);
            merchant.setUserId(userId);
            merchant.setName(registerDTO.getMerchantName());
            merchant.setDescription(registerDTO.getMerchantDescription());
            merchant.setPhone(registerDTO.getMerchantPhone());
            merchant.setAddress(registerDTO.getMerchantAddress());
            merchant.setBusinessHours(registerDTO.getBusinessHours());
            merchant.setDeliveryFee(registerDTO.getDeliveryFee() != null 
                ? registerDTO.getDeliveryFee() : java.math.BigDecimal.ZERO);
            merchant.setMinOrderAmount(registerDTO.getMinOrderAmount() != null 
                ? registerDTO.getMinOrderAmount() : java.math.BigDecimal.ZERO);
            merchant.setStatus(StatusConstants.ENABLED); // 默认营业状态
            
            merchantMapper.insert(merchant);
            
            log.info("商家注册成功，用户ID: {}, 商家ID: {}, 商家名称: {}", 
                user.getId(), merchant.getId(), merchant.getName());
            
            return merchant;
            
        } catch (Exception e) {
            log.error("商家注册失败: {}", e.getMessage(), e);
            throw new BusinessException("注册失败，请稍后重试");
        }
    }
    
    @Override
    public boolean validateUserInfo(String username, String phone, String email) {
        // 检查用户名是否已存在
        if (StringUtils.hasText(username) && userMapper.existsByUsername(username) > 0) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查手机号是否已存在
        if (StringUtils.hasText(phone) && userMapper.existsByPhone(phone) > 0) {
            throw new BusinessException("手机号已被注册");
        }
        
        // 检查邮箱是否已存在
        if (StringUtils.hasText(email) && userMapper.existsByEmail(email) > 0) {
            throw new BusinessException("邮箱已被注册");
        }
        
        return true;
    }
}