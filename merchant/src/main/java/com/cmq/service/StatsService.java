package com.cmq.service;

import com.cmq.vo.SalesStatsVO;
import com.cmq.vo.OrderStatsVO;
import com.cmq.vo.DishRankingVO;

import java.util.List;

/**
 * 统计服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
public interface StatsService {
    
    /**
     * 获取销售统计数据
     *
     * @param merchantId 商家ID
     * @return 销售统计数据
     */
    SalesStatsVO getSalesStats(Long merchantId);
    
    /**
     * 获取订单统计数据
     *
     * @param merchantId 商家ID
     * @return 订单统计数据
     */
    OrderStatsVO getOrderStats(Long merchantId);
    
    /**
     * 获取菜品销售排行
     *
     * @param merchantId 商家ID
     * @return 菜品销售排行
     */
    List<DishRankingVO> getDishRanking(Long merchantId);
}