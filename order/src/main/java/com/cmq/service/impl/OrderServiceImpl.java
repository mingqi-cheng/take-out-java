package com.cmq.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.constants.StatusConstants;
import com.cmq.dto.CreateOrderDTO;
import com.cmq.dto.OrderQueryDTO;
import com.cmq.entity.Order;
import com.cmq.entity.OrderItem;
import com.cmq.exception.BusinessException;
import com.cmq.mapper.OrderItemMapper;
import com.cmq.mapper.OrderMapper;
import com.cmq.mq.InventoryMessageProducer;
import com.cmq.service.OrderService;
import com.cmq.vo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 订单服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final RestTemplate restTemplate; // 用于调用其他服务
    private final InventoryMessageProducer inventoryMessageProducer; // RocketMQ消息生产者
    
    @Override
    @Transactional
    public Order createOrder(CreateOrderDTO createOrderDTO) {
        // 生成订单号
        String orderNo = generateOrderNo();
        
        // 准备库存扣减数据
        Map<Long, Integer> dishQuantities = new HashMap<>();
        for (CreateOrderDTO.OrderItemDTO itemDTO : createOrderDTO.getItems()) {
            dishQuantities.put(itemDTO.getDishId(), itemDTO.getQuantity());
        }
        
        // 发送扣减库存消息
        inventoryMessageProducer.sendDeductInventoryMessage(dishQuantities);
        
        try {
            // 创建订单
            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setUserId(createOrderDTO.getUserId());
            order.setMerchantId(createOrderDTO.getMerchantId());
            order.setStatus(StatusConstants.ORDER_PENDING_PAYMENT);
            order.setPaymentStatus(StatusConstants.PAYMENT_UNPAID);
            order.setRemark(createOrderDTO.getRemark());
            
            // 设置订单金额信息
            order.setTotalAmount(createOrderDTO.getTotalAmount());
            order.setDeliveryFee(createOrderDTO.getDeliveryFee());
            // 将包装费存储在discountAmount字段中
            order.setDiscountAmount(createOrderDTO.getPackagingFee());
            order.setActualAmount(createOrderDTO.getTotalAmount());
            
            // 设置配送信息（使用前端传递的真实数据）
            order.setMerchantName(createOrderDTO.getMerchantName());
            order.setDeliveryAddress(createOrderDTO.getDeliveryAddress());
            order.setDeliveryPhone(createOrderDTO.getDeliveryPhone());
            order.setDeliveryName(createOrderDTO.getDeliveryName());
            order.setUsername(createOrderDTO.getUsername());
            
            orderMapper.insert(order);
            
            // 创建订单项
            for (CreateOrderDTO.OrderItemDTO itemDTO : createOrderDTO.getItems()) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(order.getId());
                orderItem.setDishId(itemDTO.getDishId());
                orderItem.setDishName(itemDTO.getName());
                orderItem.setPrice(itemDTO.getPrice());
                orderItem.setQuantity(itemDTO.getQuantity());
                orderItem.setSubtotal(itemDTO.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
                
                orderItemMapper.insert(orderItem);
            }
            
            return order;
        } catch (Exception e) {
            // 如果创建订单失败，发送恢复库存消息
            inventoryMessageProducer.sendRestoreInventoryMessage(dishQuantities);
            throw e;
        }
    }
    
    @Override
    public Order getOrderById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }
    
    @Override
    public Order getOrderByOrderNo(String orderNo) {
        Order order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }
    
    @Override
    public PageResult<Order> getOrders(OrderQueryDTO queryDTO) {
        Page<Order> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        IPage<Order> result;
        if (queryDTO.getUserId() != null && queryDTO.getStatus() != null) {
            result = orderMapper.findByUserIdAndStatusOrderByCreatedAtDesc(page, queryDTO.getUserId(), queryDTO.getStatus());
        } else if (queryDTO.getUserId() != null) {
            result = orderMapper.findByUserIdOrderByCreatedAtDesc(page, queryDTO.getUserId());
        } else if (queryDTO.getMerchantId() != null && queryDTO.getStatus() != null) {
            result = orderMapper.findByMerchantIdAndStatusOrderByCreatedAtDesc(page, queryDTO.getMerchantId(), queryDTO.getStatus());
        } else if (queryDTO.getMerchantId() != null) {
            result = orderMapper.findByMerchantIdOrderByCreatedAtDesc(page, queryDTO.getMerchantId());
        } else {
            // 查询所有订单
            result = orderMapper.selectPage(page, null);
        }
        
        return new PageResult<>(
                result.getRecords(),
                result.getTotal(),
                queryDTO.getPage(),
                queryDTO.getSize());
    }
    
    @Override
    @Transactional
    public void payOrder(Long orderId, String paymentMethod) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != StatusConstants.ORDER_PENDING_PAYMENT) {
            throw new BusinessException("订单状态错误，无法支付");
        }
        
        order.setStatus(StatusConstants.ORDER_PENDING_ACCEPT);
        order.setPaymentStatus(StatusConstants.PAYMENT_PAID);
        order.setPaymentMethod(paymentMethod);
        
        orderMapper.updateById(order);
    }
    
    /**
     * 支付宝支付订单
     */
    @Transactional
    public void payOrderByAlipay(Long orderId, String alipayTradeNo) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != StatusConstants.ORDER_PENDING_PAYMENT) {
            throw new BusinessException("订单状态错误，无法支付");
        }
        
        order.setStatus(StatusConstants.ORDER_PENDING_ACCEPT);
        order.setPaymentStatus(StatusConstants.PAYMENT_PAID);
        order.setPaymentMethod("支付宝");
        order.setAlipayTradeNo(alipayTradeNo);
        
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional
    public void acceptOrder(Long orderId) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != StatusConstants.ORDER_PENDING_ACCEPT) {
            throw new BusinessException("订单状态错误，无法接单");
        }
        
        order.setStatus(StatusConstants.ORDER_ACCEPTED);
        order.setEstimatedDeliveryTime(LocalDateTime.now().plusMinutes(30)); // 预计30分钟送达
        
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional
    public void rejectOrder(Long orderId, String reason) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != StatusConstants.ORDER_PENDING_ACCEPT) {
            throw new BusinessException("订单状态错误，无法拒绝");
        }
        
        order.setStatus(StatusConstants.ORDER_CANCELLED);
        order.setCancelReason(reason);
        
        // 发送恢复库存消息
        restoreInventoryForOrder(orderId);
        
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional
    public void startDelivery(Long orderId) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != StatusConstants.ORDER_ACCEPTED) {
            throw new BusinessException("订单状态错误，无法开始配送");
        }
        
        order.setStatus(StatusConstants.ORDER_DELIVERING);
        
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional
    public void completeOrder(Long orderId) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() != StatusConstants.ORDER_DELIVERING) {
            throw new BusinessException("订单状态错误，无法完成");
        }
        
        order.setStatus(StatusConstants.ORDER_COMPLETED);
        order.setActualDeliveryTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional
    public void cancelOrder(Long orderId, String reason) {
        Order order = getOrderById(orderId);
        
        if (order.getStatus() == StatusConstants.ORDER_COMPLETED || 
            order.getStatus() == StatusConstants.ORDER_CANCELLED) {
            throw new BusinessException("订单状态错误，无法取消");
        }
        
        order.setStatus(StatusConstants.ORDER_CANCELLED);
        order.setCancelReason(reason);
        
        // 发送恢复库存消息
        restoreInventoryForOrder(orderId);
        
        orderMapper.updateById(order);
    }
    
    @Override
    @Transactional
    public void updateOrderStatus(Long orderId, Integer status) {
        Order order = getOrderById(orderId);
        order.setStatus(status);
        orderMapper.updateById(order);
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * 为订单恢复库存
     */
    private void restoreInventoryForOrder(Long orderId) {
        // 查询订单项
        List<OrderItem> orderItems = orderItemMapper.findByOrderId(orderId);
        
        // 准备库存恢复数据
        Map<Long, Integer> dishQuantities = new HashMap<>();
        for (OrderItem item : orderItems) {
            dishQuantities.put(item.getDishId(), item.getQuantity());
        }
        
        // 发送恢复库存消息
        inventoryMessageProducer.sendRestoreInventoryMessage(dishQuantities);
    }
}