package com.cmq.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 销售统计数据VO
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
public class SalesStatsVO {
    /**
     * 今日收入(元)
     */
    private BigDecimal todayRevenue;
    
    /**
     * 昨日收入(元)
     */
    private BigDecimal yesterdayRevenue;
    
    /**
     * 环比增长率(%)
     */
    private Double growth;
    
    /**
     * 本周收入(元)
     */
    private BigDecimal thisWeekRevenue;
    
    /**
     * 本月收入(元)
     */
    private BigDecimal thisMonthRevenue;
    
    /**
     * 近7日收入数据
     */
    private List<DailyRevenueVO> dailyRevenue;
}