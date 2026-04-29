package com.cmq.feign;

import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 商家服务 Feign 客户端
 *
 * @author cmq
 */
@FeignClient(name = "merchant-service",path = "/api")
public interface MerchantFeignClient {

    /**
     * 分页查询商家列表
     */
    @GetMapping("/merchants")
    R<PageResult> getMerchants(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "pageNum") Integer pageNum,
            @RequestParam(value = "pageSize") Integer pageSize
    );

    /**
     * 获取商家详情
     */
    @GetMapping("/merchants/{id}")
    R<Map<String, Object>> getMerchantById(@PathVariable("id") Long id);

    /**
     * 更新商家状态
     */
    @PatchMapping("/merchants/{id}/status")
    R<Void> updateMerchantStatus(
            @PathVariable("id") Long id,
            @RequestParam("status") Integer status
    );

    /**
     * 删除商家
     */
    @DeleteMapping("/merchants/{id}")
    R<Void> deleteMerchant(@PathVariable("id") Long id);
    
    /**
     * 获取商家统计数据
     */
    @GetMapping("/merchants/admin/statistics")
    R<Map<String, Object>> getMerchantStatistics();
}