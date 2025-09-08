package com.cmq.service;

import com.cmq.dto.CreateOrderDTO;
import com.cmq.dto.OrderQueryDTO;
import com.cmq.entity.Order;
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
     * 根据ID获取订单
     */
    Order getOrderById(Long id);
    
    /**
     * 根据订单号获取订单
     */
    Order getOrderByOrderNo(String orderNo);
    
    /**
     * 分页查询订单
     */
    PageResult<Order> getOrders(OrderQueryDTO queryDTO);
    
    /**
     * 支付订单
     */
    void payOrder(Long orderId, String paymentMethod);
    
    /**
     * 支付宝支付订单
     */
    void payOrderByAlipay(Long orderId, String alipayTradeNo);
    
    /**
     * 接单
     */
    void acceptOrder(Long orderId);
    
    /**
     * 拒绝订单
     */
    void rejectOrder(Long orderId, String reason);
    
    /**
     * 开始配送
     */
    void startDelivery(Long orderId);
    
    /**
     * 完成订单
     */
    void completeOrder(Long orderId);
    
    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, String reason);
    
    /**
     * 更新订单状态
     */
    void updateOrderStatus(Long orderId, Integer status);
}