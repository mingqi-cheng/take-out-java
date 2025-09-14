package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商家实体类（用于更新销量）
 *
 * @author cmq
 * @CreateTime: 2025-09-14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("merchants")
public class Merchant extends com.cmq.entity.BaseEntity {
    
    /**
     * 销量
     */
    private Integer salesCount = 0;
}