package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 菜品数据访问层
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Mapper
public interface DishMapper extends BaseMapper<Dish> {
    
    /**
     * 增加菜品销量
     */
    @Update("UPDATE dishes SET sales_count = COALESCE(sales_count, 0) + #{salesCount} WHERE id = #{id}")
    void increaseSalesCount(@Param("id") Long id, @Param("salesCount") Integer salesCount);
    
    /**
     * 根据商家ID查询菜品
     */
    @Select("SELECT * FROM dishes WHERE merchant_id = #{merchantId} AND status = #{status}")
    IPage<Dish> findByMerchantIdAndStatus(Page<Dish> page, @Param("merchantId") Long merchantId, @Param("status") Integer status);
    
    /**
     * 根据分类ID查询菜品
     */
    @Select("SELECT * FROM dishes WHERE category_id = #{categoryId} AND status = #{status} ORDER BY sort_order ASC, id DESC")
    List<Dish> findByCategoryIdAndStatusOrderBySortOrderAscIdDesc(@Param("categoryId") Long categoryId, @Param("status") Integer status);
    
    /**
     * 根据商家ID和分类ID查询菜品
     */
    @Select("SELECT * FROM dishes WHERE merchant_id = #{merchantId} AND category_id = #{categoryId} AND status = #{status}")
    IPage<Dish> findByMerchantIdAndCategoryIdAndStatus(Page<Dish> page, @Param("merchantId") Long merchantId, @Param("categoryId") Long categoryId, @Param("status") Integer status);
    
    /**
     * 搜索菜品
     */
    @Select({"<script>",
            "SELECT * FROM dishes ",
            "WHERE merchant_id = #{merchantId} ",
            "AND status = 1 ",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND name LIKE CONCAT('%', #{keyword}, '%') ",
            "</if>",
            "ORDER BY sort_order ASC, id DESC",
            "</script>"})
    IPage<Dish> searchDishes(Page<Dish> page, @Param("merchantId") Long merchantId, @Param("keyword") String keyword);
    
    /**
     * 查询推荐菜品
     */
    @Select("SELECT * FROM dishes WHERE merchant_id = #{merchantId} AND is_recommended = #{isRecommended} AND status = #{status} ORDER BY sort_order ASC, id DESC")
    List<Dish> findByMerchantIdAndIsRecommendedAndStatusOrderBySortOrderAscIdDesc(@Param("merchantId") Long merchantId, @Param("isRecommended") Boolean isRecommended, @Param("status") Integer status);
    
    /**
     * 统计商家菜品数量
     */
    @Select("SELECT COUNT(*) FROM dishes WHERE merchant_id = #{merchantId} AND status = #{status}")
    long countByMerchantIdAndStatus(@Param("merchantId") Long merchantId, @Param("status") Integer status);
}