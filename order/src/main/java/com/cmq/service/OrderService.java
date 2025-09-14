package com.cmq.service;

import com.cmq.dto.CreateOrderDTO;
import com.cmq.dto.OrderQueryDTO;
import com.cmq.entity.Order;
import com.cmq.vo.OrderDetailVO;
import com.cmq.vo.PageResult;

/**
 * 订单服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
public interface OrderService {
    
    /**
     * 创建订单
     */
    Order createOrder(CreateOrderDTO createOrderDTO);
    
    /**
     * 根据订单号获取订单
     */
    Order getOrderByOrderNo(String orderNo);
    
    /**
     * 根据订单号获取订单详情
     */
    OrderDetailVO getOrderDetailByOrderNo(String orderNo);
    
    /**
     * 分页查询订单
     */
    PageResult<Order> getOrders(OrderQueryDTO queryDTO);
    
    /**
     * 根据订单号支付订单
     */
    void payOrderByOrderNo(String orderNo, String paymentMethod);
    
    /**
     * 根据订单号支付宝支付订单
     */
    void payOrderByAlipayByOrderNo(String orderNo, String alipayTradeNo);
    
    /**
     * 根据订单号接单
     */
    void acceptOrderByOrderNo(String orderNo);
    
    /**
     * 根据订单号拒绝订单
     */
    void rejectOrderByOrderNo(String orderNo, String reason);
    
    /**
     * 根据订单号开始配送
     */
    void startDeliveryByOrderNo(String orderNo);
    
    /**
     * 根据订单号完成订单
     */
    void completeOrderByOrderNo(String orderNo);
    
    /**
     * 根据订单号取消订单
     */
    void cancelOrderByOrderNo(String orderNo, String reason);
    
    /**
     * 根据订单号更新订单状态
     */
    void updateOrderStatusByOrderNo(String orderNo, Integer status);
}