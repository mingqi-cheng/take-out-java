package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cmq.entity.OrderItem;
import com.cmq.dto.DishRankingDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单详情数据访问层
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
    
    /**
     * 根据订单ID查询订单详情
     */
    @Select("SELECT * FROM order_items WHERE order_id = #{orderId}")
    List<OrderItem> findByOrderId(@Param("orderId") String orderId);
    
    /**
     * 根据菜品ID查询订单详情
     */
    @Select("SELECT * FROM order_items WHERE dish_id = #{dishId}")
    List<OrderItem> findByDishId(@Param("dishId") Long dishId);
    
    /**
     * 统计菜品销量
     */
    @Select("SELECT COALESCE(SUM(quantity), 0) FROM order_items WHERE dish_id = #{dishId}")
    Long getTotalSalesByDishId(@Param("dishId") Long dishId);
    
    /**
     * 查询热销菜品
     */
    @Select("SELECT oi.dish_id as dishId, oi.dish_name as dishName, SUM(oi.quantity) as totalSales " +
            "FROM order_items oi " +
            "JOIN orders o ON oi.order_id = o.id " +
            "WHERE o.merchant_id = #{merchantId} AND o.status >= 3 " +
            "GROUP BY oi.dish_id, oi.dish_name " +
            "ORDER BY totalSales DESC")
    List<DishRankingDTO> findHotDishes(@Param("merchantId") Long merchantId);
}