package com.cmq.controller;

import com.cmq.dto.MerchantDTO;
import com.cmq.dto.MerchantQueryDTO;
import com.cmq.entity.Merchant;
import com.cmq.service.MerchantService;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家管理控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */

@RestController
@RequestMapping("/api/merchants")
@RequiredArgsConstructor
public class MerchantController {
    
    private final MerchantService merchantService;

    @PostMapping
    public R<Merchant> createMerchant(@Valid @RequestBody MerchantDTO merchantDTO) {
        Merchant merchant = merchantService.createMerchant(merchantDTO);
        return R.success("商家创建成功", merchant);
    }

    @PutMapping("/{id}")
    public R<Merchant> updateMerchant(@PathVariable Long id, 
                                     @Valid @RequestBody MerchantDTO merchantDTO) {
        Merchant merchant = merchantService.updateMerchant(id, merchantDTO);
        return R.success("商家信息更新成功", merchant);
    }
    

    @GetMapping("/{id}")
    public R<java.util.Map<String, Object>> getMerchant(@PathVariable Long id) {
        Merchant merchant = merchantService.getMerchantById(id);
        
        // 将Merchant转换为Map
        java.util.Map<String, Object> merchantMap = new java.util.HashMap<>();
        if (merchant != null) {
            merchantMap.put("id", merchant.getId());
            merchantMap.put("name", merchant.getName());
            merchantMap.put("description", merchant.getDescription());
            merchantMap.put("logoUrl", merchant.getLogoUrl());
            merchantMap.put("coverUrl", merchant.getCoverUrl());
            merchantMap.put("phone", merchant.getPhone());
            merchantMap.put("address", merchant.getAddress());
            merchantMap.put("latitude", merchant.getLatitude());
            merchantMap.put("longitude", merchant.getLongitude());
            merchantMap.put("businessHours", merchant.getBusinessHours());
            merchantMap.put("deliveryFee", merchant.getDeliveryFee());
            merchantMap.put("minOrderAmount", merchant.getMinOrderAmount());
            merchantMap.put("rating", merchant.getRating());
            merchantMap.put("status", merchant.getStatus());
            merchantMap.put("userId", merchant.getUserId());
            merchantMap.put("createdAt", merchant.getCreatedAt());
            merchantMap.put("updatedAt", merchant.getUpdatedAt());
        }
        
        return R.success(merchantMap);
    }
    

    @GetMapping("/user/{userId}")
    public R<Merchant> getMerchantByUserId(@PathVariable Long userId) {
        Merchant merchant = merchantService.getMerchantByUserId(userId);
        return R.success(merchant);
    }
    

    @GetMapping
    public R<PageResult<Merchant>> getMerchants(@Valid MerchantQueryDTO queryDTO) {
        PageResult<Merchant> result = merchantService.getMerchants(queryDTO);
        return R.success(result);
    }
    

    @GetMapping("/active")
    public R<List<Merchant>> getActiveMerchants() {

        List<Merchant> merchants = merchantService.getActiveMerchants();
        return R.success(merchants);
    }
    

    @PatchMapping("/{id}/status")
    public R<String> updateMerchantStatus(@PathVariable Long id,
                                       @RequestParam Integer status) {
        merchantService.updateMerchantStatus(id, status);
        return R.success("状态更新成功");
    }

    @DeleteMapping("/{id}")
    public R<String> deleteMerchant(@PathVariable Long id) {
        merchantService.deleteMerchant(id);
        return R.success("商家删除成功");
    }
    
    /**
     * 获取商家统计数据（admin专用）
     */
    /**
     * 删除商家（管理员）
     */
    @GetMapping("/admin/delete")
    public R<String> deleteMerchantForAdmin(@RequestParam Long id) {
        merchantService.deleteMerchant(id);
        return R.success("删除成功");
    }

    /**
     * 获取商家统计数据（管理员）
     */
    @GetMapping("/admin/statistics")
    public R<java.util.Map<String, Object>> getMerchantStatistics() {
        java.util.Map<String, Object> statistics = merchantService.getMerchantStatistics();
        return R.success(statistics);
    }
}