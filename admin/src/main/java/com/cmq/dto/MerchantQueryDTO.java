package com.cmq.dto;

import lombok.Data;

/**
 * 商家查询DTO
 * 
 * @author cmq
 */
@Data
public class MerchantQueryDTO {
    
    /**
     * 商家名称
     */
    private String name;
    
    /**
     * 商家状态: 0-停业 1-营业 2-审核中 3-审核拒绝
     */
    private Integer status;
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
