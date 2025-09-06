package com.cmq.dto;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 分页查询参数
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class PageQuery {
    
    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码最小为1")
    private Integer page = 1;
    
    @NotNull(message = "每页大小不能为空")
    @Min(value = 1, message = "每页大小最小为1")
    private Integer size = 10;
    
    /**
     * 计算偏移量
     */
    public long getOffset() {
        return (long) (page - 1) * size;
    }
}