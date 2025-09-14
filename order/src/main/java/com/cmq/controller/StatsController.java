package com.cmq.controller;

import com.cmq.mapper.OrderMapper;
import com.cmq.mapper.OrderItemMapper;
import com.cmq.vo.R;
import com.cmq.vo.DailyRevenueVO;
import com.cmq.vo.DailyOrdersVO;
import com.cmq.dto.DishRankingDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 订单统计控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {
    
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    
    /**
     * 获取指定时间范围内的订单总收入
     *
     * @param merchantId 商家ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单总收入
     */
    @GetMapping("/revenue")
    public R<BigDecimal> getOrderRevenue(@RequestParam("merchantId") Long merchantId,
                                         @RequestParam("startTime") LocalDateTime startTime,
                                         @RequestParam("endTime") LocalDateTime endTime) {
        // 查询指定时间范围内的已完成订单总额
        List<com.cmq.entity.Order> orders = orderMapper.findOrdersByTimeRange(
                startTime, endTime, merchantId, 5); // 状态为5表示已完成

        System.err.println(startTime+"----------"+endTime+"---------"+merchantId);
        if (orders == null || orders.isEmpty()) {
            return R.success(BigDecimal.ZERO);
        }
        
        BigDecimal totalRevenue = orders.stream()
                .map(com.cmq.entity.Order::getActualAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        return R.success(totalRevenue);
    }
    
    /**
     * 获取指定时间范围内的订单数量
     *
     * @param merchantId 商家ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    @GetMapping("/count")
    public R<Integer> getOrderCount(@RequestParam("merchantId") Long merchantId,
                                    @RequestParam("startTime") LocalDateTime startTime,
                                    @RequestParam("endTime") LocalDateTime endTime) {
        List<com.cmq.entity.Order> orders = orderMapper.findOrdersByTimeRange(
                startTime, endTime, merchantId, null); // 不限制状态
        
        // 如果没有找到订单，返回0
        if (orders == null) {
            return R.success(0);
        }
        
        return R.success(orders.size());
    }
    
    /**
     * 根据状态获取订单数量
     *
     * @param merchantId 商家ID
     * @param status 订单状态
     * @return 订单数量
     */
    @GetMapping("/count-by-status")
    public R<Integer> getOrderCountByStatus(@RequestParam("merchantId") Long merchantId,
                                            @RequestParam("status") Integer status) {
        List<com.cmq.entity.Order> orders = orderMapper.findOrdersByTimeRange(
                LocalDateTime.now().minusYears(1), // 一年内的订单
                LocalDateTime.now(),
                merchantId,
                status);
        
        // 如果没有找到订单，返回0
        if (orders == null) {
            return R.success(0);
        }
        
        return R.success(orders.size());
    }
    
    /**
     * 获取热销菜品排行
     *
     * @param merchantId 商家ID
     * @param limit 返回记录数
     * @return 菜品排行列表
     */
    @GetMapping("/dish-ranking")
    public R<List<DishRankingDTO>> getDishRanking(@RequestParam("merchantId") Long merchantId,
                                                  @RequestParam("limit") Integer limit) {
        // 使用现有的findHotDishes方法获取热销菜品
        List<DishRankingDTO> hotDishes = orderItemMapper.findHotDishes(merchantId);
        System.out.println(hotDishes.size());
        // 如果没有找到热销菜品，返回空列表
        if (hotDishes == null || hotDishes.isEmpty()) {
            return R.success(new ArrayList<>());
        }
        
        // 限制返回记录数
        int endIndex = Math.min(hotDishes.size(), limit);
        List<DishRankingDTO> limitedHotDishes = hotDishes.subList(0, endIndex);
        
        return R.success(limitedHotDishes);
    }
    
    /**
     * 获取近7日收入数据
     *
     * @param merchantId 商家ID
     * @return 近7日收入数据
     */
    @GetMapping("/daily-revenue")
    public R<List<DailyRevenueVO>> getDailyRevenue(@RequestParam("merchantId") Long merchantId) {
        List<DailyRevenueVO> dailyRevenueList = new ArrayList<>();
        
        // 获取近7日的数据
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);
            
            // 查询指定日期的已完成订单总额
            List<com.cmq.entity.Order> orders = orderMapper.findOrdersByTimeRange(
                    start, end, merchantId, 5); // 状态为5表示已完成
            
            BigDecimal revenue = BigDecimal.ZERO;
            if (orders != null && !orders.isEmpty()) {
                revenue = orders.stream()
                        .map(com.cmq.entity.Order::getActualAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            
            DailyRevenueVO dailyRevenue = new DailyRevenueVO();
            dailyRevenue.setDate(date);
            dailyRevenue.setRevenue(revenue);
            dailyRevenueList.add(dailyRevenue);
        }
        
        return R.success(dailyRevenueList);
    }
    
    /**
     * 获取近7日订单数据
     *
     * @param merchantId 商家ID
     * @return 近7日订单数据
     */
    @GetMapping("/daily-orders")
    public R<List<DailyOrdersVO>> getDailyOrders(@RequestParam("merchantId") Long merchantId) {
        List<DailyOrdersVO> dailyOrdersList = new ArrayList<>();
        
        // 获取近7日的数据
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(LocalTime.MAX);
            
            // 查询指定日期的订单数量
            List<com.cmq.entity.Order> orders = orderMapper.findOrdersByTimeRange(
                    start, end, merchantId, null); // 不限制状态
            
            int count = 0;
            if (orders != null) {
                count = orders.size();
            }
            
            DailyOrdersVO dailyOrders = new DailyOrdersVO();
            dailyOrders.setDate(date);
            dailyOrders.setCount(count);
            dailyOrdersList.add(dailyOrders);
        }
        
        return R.success(dailyOrdersList);
    }
}