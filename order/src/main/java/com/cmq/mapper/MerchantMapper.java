package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cmq.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 商家数据访问层（用于更新销量）
 *
 * @author cmq
 * @CreateTime: 2025-09-14
 */
@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {
    
    /**
     * 增加商家销量
     */
    @Update("UPDATE merchants SET sales_count = COALESCE(sales_count, 0) + #{salesCount} WHERE id = #{id}")
    void increaseSalesCount(@Param("id") Long id, @Param("salesCount") Integer salesCount);
}