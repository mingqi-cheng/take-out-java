package com.cmq.service;

import com.cmq.dto.UserAddressDTO;
import com.cmq.entity.UserAddress;

import java.util.List;

/**
 * 用户地址服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
public interface UserAddressService {
    
    /**
     * 创建用户地址
     */
    UserAddress createAddress(UserAddressDTO addressDTO);
    
    /**
     * 更新用户地址
     */
    UserAddress updateAddress(Long id, UserAddressDTO addressDTO);
    
    /**
     * 根据ID获取地址
     */
    UserAddress getAddressById(Long id);
    
    /**
     * 根据用户ID获取地址列表
     */
    List<UserAddress> getAddressesByUserId(Long userId);
    
    /**
     * 获取用户默认地址
     */
    UserAddress getDefaultAddress(Long userId);
    
    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long addressId, Long userId);
    
    /**
     * 删除地址
     */
    void deleteAddress(Long id, Long userId);
}