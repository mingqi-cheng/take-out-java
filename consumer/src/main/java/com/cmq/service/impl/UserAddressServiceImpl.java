package com.cmq.service.impl;

import com.cmq.dto.UserAddressDTO;
import com.cmq.entity.UserAddress;
import com.cmq.exception.BusinessException;
import com.cmq.mapper.UserAddressMapper;
import com.cmq.service.UserAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户地址服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAddressServiceImpl implements UserAddressService {
    
    private final UserAddressMapper addressMapper;
    
    @Override
    @Transactional
    public UserAddress createAddress(UserAddressDTO addressDTO) {
        // 检查用户地址数量限制（最多20个地址）
        long count = addressMapper.countByUserId(addressDTO.getUserId());
        if (count >= 20) {
            throw new BusinessException("地址数量已达上限，最多支持20个地址");
        }
        
        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(addressDTO, address);
        
        // 如果设置为默认地址，先清除其他默认地址
        if (Boolean.TRUE.equals(addressDTO.getIsDefault())) {
            addressMapper.clearDefaultAddress(addressDTO.getUserId());
        } else {
            // 如果是第一个地址，自动设为默认地址
            if (count == 0) {
                address.setIsDefault(true);
            }
        }
        
        addressMapper.insert(address);
        return address;
    }
    
    @Override
    @Transactional
    public UserAddress updateAddress(Long id, UserAddressDTO addressDTO) {
        UserAddress address = getAddressById(id);
        
        // 检查地址是否属于当前用户
        if (!address.getUserId().equals(addressDTO.getUserId())) {
            throw new BusinessException("无权限修改此地址");
        }
        
        BeanUtils.copyProperties(addressDTO, address, "id", "createdAt", "userId");
        
        // 如果设置为默认地址，先清除其他默认地址
        if (Boolean.TRUE.equals(addressDTO.getIsDefault())) {
            addressMapper.clearDefaultAddress(addressDTO.getUserId());
        }
        
        addressMapper.updateById(address);
        return address;
    }
    
    @Override
    public UserAddress getAddressById(Long id) {
        UserAddress address = addressMapper.selectById(id);
        if (address == null) {
            throw new BusinessException("地址不存在");
        }
        return address;
    }
    
    @Override
    public List<UserAddress> getAddressesByUserId(Long userId) {
        return addressMapper.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
    }
    
    @Override
    public UserAddress getDefaultAddress(Long userId) {
        UserAddress address = addressMapper.findByUserIdAndIsDefaultTrue(userId);
        if (address == null) {
            throw new BusinessException("未设置默认地址");
        }
        return address;
    }
    
    @Override
    @Transactional
    public void setDefaultAddress(Long addressId, Long userId) {
        UserAddress address = getAddressById(addressId);
        
        // 检查地址是否属于当前用户
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作此地址");
        }
        
        // 清除其他默认地址标记
        addressMapper.clearDefaultAddress(userId);
        
        // 设置新的默认地址
        address.setIsDefault(true);
        addressMapper.updateById(address);
    }
    
    @Override
    @Transactional
    public void deleteAddress(Long id, Long userId) {
        UserAddress address = getAddressById(id);
        
        // 检查地址是否属于当前用户
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除此地址");
        }
        
        boolean isDefault = Boolean.TRUE.equals(address.getIsDefault());
        
        // 删除地址
        addressMapper.deleteById(id);
        
        // 如果删除的是默认地址，自动设置第一个地址为默认
        if (isDefault) {
            List<UserAddress> remainingAddresses = getAddressesByUserId(userId);
            if (!remainingAddresses.isEmpty()) {
                UserAddress firstAddress = remainingAddresses.get(0);
                firstAddress.setIsDefault(true);
                addressMapper.updateById(firstAddress);
            }
        }
    }
}