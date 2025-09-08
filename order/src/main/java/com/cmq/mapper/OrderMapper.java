package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单数据访问层
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    /**
     * 根据订单号查找订单
     */
    @Select("SELECT * FROM orders WHERE order_no = #{orderNo}")
    Order findByOrderNo(@Param("orderNo") String orderNo);
    
    /**
     * 根据用户ID分页查询订单
     */
    @Select("SELECT * FROM orders WHERE user_id = #{userId} ORDER BY created_at DESC")
    IPage<Order> findByUserIdOrderByCreatedAtDesc(Page<Order> page, @Param("userId") Long userId);
    
    /**
     * 根据商家ID分页查询订单
     */
    @Select("SELECT * FROM orders WHERE merchant_id = #{merchantId} ORDER BY created_at DESC")
    IPage<Order> findByMerchantIdOrderByCreatedAtDesc(Page<Order> page, @Param("merchantId") Long merchantId);
    
    /**
     * 根据用户ID和状态查询订单
     */
    @Select("SELECT * FROM orders WHERE user_id = #{userId} AND status = #{status} ORDER BY created_at DESC")
    IPage<Order> findByUserIdAndStatusOrderByCreatedAtDesc(Page<Order> page, @Param("userId") Long userId, @Param("status") Integer status);
    
    /**
     * 根据商家ID和状态查询订单
     */
    @Select("SELECT * FROM orders WHERE merchant_id = #{merchantId} AND status = #{status} ORDER BY created_at DESC")
    IPage<Order> findByMerchantIdAndStatusOrderByCreatedAtDesc(Page<Order> page, @Param("merchantId") Long merchantId, @Param("status") Integer status);
    
    /**
     * 统计用户订单数量
     */
    @Select("SELECT COUNT(*) FROM orders WHERE user_id = #{userId}")
    long countByUserId(@Param("userId") Long userId);
    
    /**
     * 统计商家订单数量
     */
    @Select("SELECT COUNT(*) FROM orders WHERE merchant_id = #{merchantId}")
    long countByMerchantId(@Param("merchantId") Long merchantId);
    
    /**
     * 查询指定时间范围内的订单
     */
    @Select({"<script>",
            "SELECT * FROM orders ",
            "WHERE created_at BETWEEN #{startTime} AND #{endTime} ",
            "<if test='merchantId != null'>",
            "AND merchant_id = #{merchantId} ",
            "</if>",
            "<if test='status != null'>",
            "AND status = #{status} ",
            "</if>",
            "</script>"})
    List<Order> findOrdersByTimeRange(@Param("startTime") LocalDateTime startTime,
                                     @Param("endTime") LocalDateTime endTime,
                                     @Param("merchantId") Long merchantId,
                                     @Param("status") Integer status);
    
    /**
     * 查询超时未支付的订单
     */
    @Select("SELECT * FROM orders WHERE status = 1 AND created_at < #{timeoutTime}")
    List<Order> findTimeoutOrders(@Param("timeoutTime") LocalDateTime timeoutTime);
    
    /**
     * 查询超时未支付的订单（根据状态和支付状态）
     */
    @Select("SELECT * FROM orders WHERE status = #{status} AND payment_status = #{paymentStatus} AND created_at < #{timeoutTime}")
    List<Order> findTimeoutPendingPaymentOrders(@Param("status") Integer status, 
                                               @Param("paymentStatus") Integer paymentStatus,
                                               @Param("timeoutTime") LocalDateTime timeoutTime);
}