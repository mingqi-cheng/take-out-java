package com.cmq.service.impl;

import com.cmq.feign.OrderServiceClient;
import com.cmq.mapper.DishMapper;
import com.cmq.service.StatsService;
import com.cmq.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 统计服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {
    
    private final DishMapper dishMapper;
    private final OrderServiceClient orderServiceClient;
    
    @Override
    public SalesStatsVO getSalesStats(Long merchantId) {
        SalesStatsVO salesStats = new SalesStatsVO();
        
        try {
            // 获取今日收入
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
            R<BigDecimal> todayRevenueResponse = orderServiceClient.getOrderRevenue(merchantId, todayStart, todayEnd);
            System.out.println(todayRevenueResponse.getData());
            BigDecimal todayRevenue = todayRevenueResponse.getData() != null ? todayRevenueResponse.getData() : BigDecimal.ZERO;
            salesStats.setTodayRevenue(todayRevenue);
            
            // 获取昨日收入
            LocalDateTime yesterdayStart = LocalDate.now().minusDays(1).atStartOfDay();
            LocalDateTime yesterdayEnd = LocalDate.now().minusDays(1).atTime(LocalTime.MAX);
            R<BigDecimal> yesterdayRevenueResponse = orderServiceClient.getOrderRevenue(merchantId, yesterdayStart, yesterdayEnd);
            BigDecimal yesterdayRevenue = yesterdayRevenueResponse.getData() != null ? yesterdayRevenueResponse.getData() : BigDecimal.ZERO;
            salesStats.setYesterdayRevenue(yesterdayRevenue);
            
            // 计算环比增长率
            if (yesterdayRevenue.compareTo(BigDecimal.ZERO) > 0) {
                double growth = ((todayRevenue.doubleValue() - yesterdayRevenue.doubleValue()) / yesterdayRevenue.doubleValue()) * 100;
                salesStats.setGrowth(growth);
            } else if (todayRevenue.compareTo(BigDecimal.ZERO) > 0) {
                salesStats.setGrowth(100.0); // 昨日为0，今日有收入，增长率为100%
            } else {
                salesStats.setGrowth(0.0); // 今日昨日都为0
            }
            
            // 获取本周收入
            LocalDateTime weekStart = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1).atStartOfDay();
            R<BigDecimal> weekRevenueResponse = orderServiceClient.getOrderRevenue(merchantId, weekStart, todayEnd);
            BigDecimal weekRevenue = weekRevenueResponse.getData() != null ? weekRevenueResponse.getData() : BigDecimal.ZERO;
            salesStats.setThisWeekRevenue(weekRevenue);
            
            // 获取本月收入
            LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
            R<BigDecimal> monthRevenueResponse = orderServiceClient.getOrderRevenue(merchantId, monthStart, todayEnd);
            BigDecimal monthRevenue = monthRevenueResponse.getData() != null ? monthRevenueResponse.getData() : BigDecimal.ZERO;
            salesStats.setThisMonthRevenue(monthRevenue);
            
            // 获取近7日收入数据
            R<List<DailyRevenueVO>> dailyRevenueResponse = orderServiceClient.getDailyRevenue(merchantId);
            List<DailyRevenueVO> dailyRevenueList = dailyRevenueResponse.getData() != null ? dailyRevenueResponse.getData() : new ArrayList<>();
            salesStats.setDailyRevenue(dailyRevenueList);
        } catch (Exception e) {
            log.error("获取销售统计数据失败", e);
            // 设置默认值
            salesStats.setTodayRevenue(BigDecimal.ZERO);
            salesStats.setYesterdayRevenue(BigDecimal.ZERO);
            salesStats.setGrowth(0.0);
            salesStats.setThisWeekRevenue(BigDecimal.ZERO);
            salesStats.setThisMonthRevenue(BigDecimal.ZERO);
            salesStats.setDailyRevenue(new ArrayList<>());
        }
        
        return salesStats;
    }
    
    @Override
    public OrderStatsVO getOrderStats(Long merchantId) {
        OrderStatsVO orderStats = new OrderStatsVO();
        
        try {
            // 获取今日订单数
            LocalDateTime todayStart = LocalDate.now().atStartOfDay();
            LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
            R<Integer> todayCountResponse = orderServiceClient.getOrderCount(merchantId, todayStart, todayEnd);
            int todayCount = todayCountResponse.getData() != null ? todayCountResponse.getData() : 0;
            orderStats.setTodayCount(todayCount);
            
            // 获取昨日订单数
            LocalDateTime yesterdayStart = LocalDate.now().minusDays(1).atStartOfDay();
            LocalDateTime yesterdayEnd = LocalDate.now().minusDays(1).atTime(LocalTime.MAX);
            R<Integer> yesterdayCountResponse = orderServiceClient.getOrderCount(merchantId, yesterdayStart, yesterdayEnd);
            int yesterdayCount = yesterdayCountResponse.getData() != null ? yesterdayCountResponse.getData() : 0;
            orderStats.setYesterdayCount(yesterdayCount);
            
            // 获取已完成订单数 (状态为5)
            R<Integer> completedCountResponse = orderServiceClient.getOrderCountByStatus(merchantId, 5);
            int completedCount = completedCountResponse.getData() != null ? completedCountResponse.getData() : 0;
            orderStats.setCompletedCount(completedCount);
            
            // 获取待处理订单数 (状态为2，待接单)
            R<Integer> pendingCountResponse = orderServiceClient.getOrderCountByStatus(merchantId, 2);
            int pendingCount = pendingCountResponse.getData() != null ? pendingCountResponse.getData() : 0;
            orderStats.setPendingCount(pendingCount);
            
            // 获取制作中订单数 (状态为3，已接单)
            R<Integer> preparingCountResponse = orderServiceClient.getOrderCountByStatus(merchantId, 3);
            int preparingCount = preparingCountResponse.getData() != null ? preparingCountResponse.getData() : 0;
            orderStats.setPreparingCount(preparingCount);
            
            // 获取本周订单数
            LocalDateTime weekStart = LocalDate.now().minusDays(LocalDate.now().getDayOfWeek().getValue() - 1).atStartOfDay();
            R<Integer> weekCountResponse = orderServiceClient.getOrderCount(merchantId, weekStart, todayEnd);
            int weekCount = weekCountResponse.getData() != null ? weekCountResponse.getData() : 0;
            orderStats.setThisWeekCount(weekCount);
            
            // 获取本月订单数
            LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
            R<Integer> monthCountResponse = orderServiceClient.getOrderCount(merchantId, monthStart, todayEnd);
            int monthCount = monthCountResponse.getData() != null ? monthCountResponse.getData() : 0;
            orderStats.setThisMonthCount(monthCount);
            
            // 获取近7日订单数据
            R<List<DailyOrdersVO>> dailyOrdersResponse = orderServiceClient.getDailyOrders(merchantId);
            List<DailyOrdersVO> dailyOrdersList = dailyOrdersResponse.getData() != null ? dailyOrdersResponse.getData() : new ArrayList<>();
            orderStats.setDailyOrders(dailyOrdersList);
        } catch (Exception e) {
            log.error("获取订单统计数据失败", e);
            // 设置默认值
            orderStats.setTodayCount(0);
            orderStats.setYesterdayCount(0);
            orderStats.setCompletedCount(0);
            orderStats.setPendingCount(0);
            orderStats.setPreparingCount(0);
            orderStats.setThisWeekCount(0);
            orderStats.setThisMonthCount(0);
            orderStats.setDailyOrders(new ArrayList<>());
        }
        
        return orderStats;
    }
    
    @Override
    public List<DishRankingVO> getDishRanking(Long merchantId) {
        // 直接从dishes表中查询销量最高的前10个菜品
        return dishMapper.selectList(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.cmq.entity.Dish>()
                .eq("merchant_id", merchantId)
                .orderByDesc("sales_count")
                .last("LIMIT 10"))
                .stream()
                .map(this::convertToDishRankingVO)
                .collect(Collectors.toList());
    }
    
    private DishRankingVO convertToDishRankingVO(com.cmq.entity.Dish dish) {
        DishRankingVO dishRanking = new DishRankingVO();
        dishRanking.setId(dish.getId());
        dishRanking.setName(dish.getName());
        dishRanking.setPrice(dish.getPrice());
        dishRanking.setSalesCount(dish.getSalesCount());
        return dishRanking;
    }
}