package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cmq.entity.DishCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品分类数据访问层
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Mapper
public interface DishCategoryMapper extends BaseMapper<DishCategory> {
    
    /**
     * 根据商家ID查询分类
     */
    @Select("SELECT * FROM dish_categories WHERE merchant_id = #{merchantId} AND status = #{status} ORDER BY sort_order ASC")
    List<DishCategory> findByMerchantIdAndStatusOrderBySortOrderAsc(@Param("merchantId") Long merchantId, @Param("status") Integer status);
    
    /**
     * 根据商家ID查询所有分类
     */
    @Select("SELECT * FROM dish_categories WHERE merchant_id = #{merchantId} ORDER BY sort_order ASC")
    List<DishCategory> findByMerchantIdOrderBySortOrderAsc(@Param("merchantId") Long merchantId);
    
    /**
     * 检查分类名称是否存在
     */
    @Select("SELECT COUNT(*) FROM dish_categories WHERE merchant_id = #{merchantId} AND name = #{name} AND id != #{id}")
    int existsByMerchantIdAndNameAndIdNot(@Param("merchantId") Long merchantId, @Param("name") String name, @Param("id") Long id);
    
    /**
     * 检查分类名称是否存在（新增时）
     */
    @Select("SELECT COUNT(*) FROM dish_categories WHERE merchant_id = #{merchantId} AND name = #{name}")
    int existsByMerchantIdAndName(@Param("merchantId") Long merchantId, @Param("name") String name);
}