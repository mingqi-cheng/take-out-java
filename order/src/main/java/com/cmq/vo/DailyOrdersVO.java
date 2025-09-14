package com.cmq.vo;

import lombok.Data;
import java.time.LocalDate;

/**
 * 每日订单数据VO
 *
 * @author cmq
 * @CreateTime: 2025-09-13
 */
@Data
public class DailyOrdersVO {
    /**
     * 日期
     */
    private LocalDate date;
    
    /**
     * 订单数量
     */
    private Integer count;
}