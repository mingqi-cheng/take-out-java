package com.cmq.vo;

import lombok.Data;
import java.util.List;

/**
 * 分页结果封装类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class PageResult<T> {
    
    private List<T> records; // 数据列表
    private Long total;      // 总记录数
    private Integer page;    // 当前页码
    private Integer size;    // 每页大小
    private Long pages;      // 总页数
    
    public PageResult() {}
    
    public PageResult(List<T> records, Long total, Integer page, Integer size) {
        this.records = records;
        this.total = total;
        this.page = page;
        this.size = size;
        this.pages = (total + size - 1) / size; // 向上取整
    }
    
    /**
     * 空结果
     */
    public static <T> PageResult<T> empty(Integer page, Integer size) {
        return new PageResult<>(List.of(), 0L, page, size);
    }
}