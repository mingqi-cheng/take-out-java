package com.cmq.controller;

import com.cmq.feign.MerchantFeignClient;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 商家管理控制器
 * 
 * @author cmq
 */
@RestController
@RequestMapping("/api/admin/merchants")
public class MerchantController {
    
    @Autowired
    private MerchantFeignClient merchantFeignClient;
    
    /**
     * 分页查询商家列表
     */
    @GetMapping
    public R<PageResult> getMerchants(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        R<PageResult> merchants = merchantFeignClient.getMerchants(name, status, pageNum, pageSize);

        return merchants;
    }
    
    /**
     * 获取商家详情
     */
    @GetMapping("/{id}")
    public R<Map<String, Object>> getMerchantById(@PathVariable Long id) {
        return merchantFeignClient.getMerchantById(id);
    }
    
    /**
     * 更新商家状态（审核）
     */
    @PatchMapping("/{id}/status")
    public R<Void> updateMerchantStatus(
            @PathVariable Long id, 
            @RequestParam Integer status) {
        return merchantFeignClient.updateMerchantStatus(id, status);
    }
    
    /**
     * 删除商家
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteMerchant(@PathVariable Long id) {
        return merchantFeignClient.deleteMerchant(id);
    }
}
