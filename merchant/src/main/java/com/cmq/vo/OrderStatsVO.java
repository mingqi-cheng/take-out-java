package com.cmq.vo;

import lombok.Data;
import java.util.List;

/**
 * 订单统计数据VO
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
public class OrderStatsVO {
    /**
     * 今日订单数
     */
    private Integer todayCount;
    
    /**
     * 昨日订单数
     */
    private Integer yesterdayCount;
    
    /**
     * 已完成订单数
     */
    private Integer completedCount;
    
    /**
     * 待处理订单数(待接单)
     */
    private Integer pendingCount;
    
    /**
     * 制作中订单数(已接单)
     */
    private Integer preparingCount;
    
    /**
     * 本周订单数
     */
    private Integer thisWeekCount;
    
    /**
     * 本月订单数
     */
    private Integer thisMonthCount;
    
    /**
     * 近7日订单数据
     */
    private List<DailyOrdersVO> dailyOrders;
}