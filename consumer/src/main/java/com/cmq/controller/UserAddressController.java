package com.cmq.controller;

import com.cmq.dto.UserAddressDTO;
import com.cmq.entity.UserAddress;
import com.cmq.service.UserAddressService;
import com.cmq.vo.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户地址管理控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class UserAddressController {
    
    private final UserAddressService addressService;
    
    /**
     * 创建用户地址
     */
    @PostMapping
    public R<UserAddress> createAddress(@Valid @RequestBody UserAddressDTO addressDTO) {
        UserAddress address = addressService.createAddress(addressDTO);
        return R.success("地址创建成功", address);
    }
    
    /**
     * 更新用户地址
     */
    @PutMapping("/{id}")
    public R<UserAddress> updateAddress(@PathVariable Long id, 
                                      @Valid @RequestBody UserAddressDTO addressDTO) {
        UserAddress address = addressService.updateAddress(id, addressDTO);
        return R.success("地址更新成功", address);
    }
    
    /**
     * 根据ID获取地址
     */
    @GetMapping("/{id}")
    public R<UserAddress> getAddress(@PathVariable Long id) {
        UserAddress address = addressService.getAddressById(id);
        return R.success(address);
    }
    
    /**
     * 根据用户ID获取地址列表
     */
    @GetMapping("/user/{userId}")
    public R<List<UserAddress>> getAddressesByUserId(@PathVariable Long userId) {
        List<UserAddress> addresses = addressService.getAddressesByUserId(userId);
        return R.success(addresses);
    }
    
    /**
     * 获取用户默认地址
     */
    @GetMapping("/user/{userId}/default")
    public R<UserAddress> getDefaultAddress(@PathVariable Long userId) {
        UserAddress address = addressService.getDefaultAddress(userId);
        return R.success(address);
    }
    
    /**
     * 设置默认地址
     */
    @PutMapping("/{id}/default")
    public R<String> setDefaultAddress(@PathVariable Long id, @RequestParam Long userId) {
        addressService.setDefaultAddress(id, userId);
        return R.success("默认地址设置成功");
    }
    
    /**
     * 删除地址
     */
    @DeleteMapping("/{id}")
    public R<String> deleteAddress(@PathVariable Long id, @RequestParam Long userId) {
        addressService.deleteAddress(id, userId);
        return R.success("地址删除成功");
    }
}