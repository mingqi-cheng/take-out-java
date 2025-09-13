package com.cmq.feign;

import com.cmq.vo.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单服务Feign客户端
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@FeignClient(name = "order-service")
public interface OrderServiceClient {
    
    /**
     * 获取指定时间范围内的订单总收入
     *
     * @param merchantId 商家ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单总收入
     */
    @GetMapping("/stats/revenue")
    R<BigDecimal> getOrderRevenue(@RequestParam("merchantId") Long merchantId,
                                  @RequestParam("startTime") LocalDateTime startTime,
                                  @RequestParam("endTime") LocalDateTime endTime);
    
    /**
     * 获取指定时间范围内的订单数量
     *
     * @param merchantId 商家ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    @GetMapping("/stats/count")
    R<Integer> getOrderCount(@RequestParam("merchantId") Long merchantId,
                             @RequestParam("startTime") LocalDateTime startTime,
                             @RequestParam("endTime") LocalDateTime endTime);
    
    /**
     * 根据状态获取订单数量
     *
     * @param merchantId 商家ID
     * @param status 订单状态
     * @return 订单数量
     */
    @GetMapping("/stats/count-by-status")
    R<Integer> getOrderCountByStatus(@RequestParam("merchantId") Long merchantId,
                                     @RequestParam("status") Integer status);
    
    /**
     * 获取热销菜品排行
     *
     * @param merchantId 商家ID
     * @param limit 返回记录数
     * @return 菜品排行列表
     */
    @GetMapping("/stats/dish-ranking")
    R<List<Map<String, Object>>> getDishRanking(@RequestParam("merchantId") Long merchantId,
                                                @RequestParam("limit") Integer limit);
}