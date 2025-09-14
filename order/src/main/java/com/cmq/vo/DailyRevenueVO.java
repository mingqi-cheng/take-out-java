package com.cmq.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 每日收入数据VO
 *
 * @author cmq
 * @CreateTime: 2025-09-13
 */
@Data
public class DailyRevenueVO {
    /**
     * 日期
     */
    private LocalDate date;
    
    /**
     * 收入金额
     */
    private BigDecimal revenue;
}