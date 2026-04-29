package com.cmq.controller;

import com.cmq.feign.ConsumerFeignClient;
import com.cmq.feign.MerchantFeignClient;
import com.cmq.feign.OrderFeignClient;
import com.cmq.vo.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统统计控制器
 * 
 * @author cmq
 */
@RestController
@RequestMapping("/api/admin/statistics")
public class StatisticsController {
    
    @Autowired
    private ConsumerFeignClient consumerFeignClient;
    
    @Autowired
    private MerchantFeignClient merchantFeignClient;
    
    @Autowired
    private OrderFeignClient orderFeignClient;
    
    /**
     * 获取系统概览统计
     */
    @GetMapping("/overview")
    public R<Map<String, Object>> getOverview() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取用户统计
        R<Map<String, Object>> userStatsResult = consumerFeignClient.getUserStatistics();
        Map<String, Object> userStats = userStatsResult.getCode() == 200 ? userStatsResult.getData() : new HashMap<>();
        
        // 获取商家统计
        R<Map<String, Object>> merchantStatsResult = merchantFeignClient.getMerchantStatistics();
        Map<String, Object> merchantStats = merchantStatsResult.getCode() == 200 ? merchantStatsResult.getData() : new HashMap<>();
        
        // 获取订单统计
        R<Map<String, Object>> orderStatsResult = orderFeignClient.getOrderStatistics();
        Map<String, Object> orderStats = orderStatsResult.getCode() == 200 ? orderStatsResult.getData() : new HashMap<>();
        
        // 整合数据
        statistics.put("totalUsers", userStats.getOrDefault("totalUsers", 0));
        statistics.put("totalMerchants", merchantStats.getOrDefault("totalMerchants", 0));
        statistics.put("totalOrders", orderStats.getOrDefault("totalOrders", 0));
        statistics.put("totalRevenue", orderStats.getOrDefault("totalRevenue", new BigDecimal("0.00")));
        statistics.put("todayOrders", orderStats.getOrDefault("todayOrders", 0));
        statistics.put("todayRevenue", orderStats.getOrDefault("todayRevenue", new BigDecimal("0.00")));
        
        return R.success(statistics);
    }
    
    /**
     * 获取订单统计
     */
    @GetMapping("/orders")
    public R<Map<String, Object>> getOrderStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        
        // 获取订单统计
        R<Map<String, Object>> orderStatsResult = orderFeignClient.getOrderStatistics();
        Map<String, Object> orderStats = orderStatsResult.getCode() == 200 ? orderStatsResult.getData() : new HashMap<>();
        
        return R.success(orderStats);
    }
    
    /**
     * 获取商家统计
     */
    @GetMapping("/merchants")
    public R<Map<String, Object>> getMerchantStatistics() {
        // 获取商家统计
        R<Map<String, Object>> merchantStatsResult = merchantFeignClient.getMerchantStatistics();
        Map<String, Object> merchantStats = merchantStatsResult.getCode() == 200 ? merchantStatsResult.getData() : new HashMap<>();
        
        return R.success(merchantStats);
    }
    
    /**
     * 获取用户统计
     */
    @GetMapping("/users")
    public R<Map<String, Object>> getUserStatistics() {
        // 获取用户统计
        R<Map<String, Object>> userStatsResult = consumerFeignClient.getUserStatistics();
        Map<String, Object> userStats = userStatsResult.getCode() == 200 ? userStatsResult.getData() : new HashMap<>();
        
        return R.success(userStats);
    }
}
