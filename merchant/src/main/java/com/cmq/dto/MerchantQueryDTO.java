package com.cmq.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商家查询条件DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class MerchantQueryDTO extends com.cmq.dto.PageQuery {
    
    private String name; // 商家名称关键词
    
    private BigDecimal latitude; // 用户位置纬度
    
    private BigDecimal longitude; // 用户位置经度
    
    private Integer status; // 营业状态
}