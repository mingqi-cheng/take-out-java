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
import com.cmq.service.OrderService;
import com.cmq.vo.PageResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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
    
    @Override
    @Transactional
    public Order createOrder(CreateOrderDTO createOrderDTO) {
        // 生成订单号
        String orderNo = generateOrderNo();
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(createOrderDTO.getUserId());
        order.setMerchantId(createOrderDTO.getMerchantId());
        order.setStatus(StatusConstants.ORDER_PENDING_PAYMENT);
        order.setPaymentStatus(StatusConstants.PAYMENT_UNPAID);
        order.setRemark(createOrderDTO.getRemark());
        
        // TODO: 计算订单金额、设置商家名称、配送地址等
        // 这里先设置默认值
        order.setTotalAmount(BigDecimal.valueOf(100.00));
        order.setDeliveryFee(BigDecimal.valueOf(5.00));
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setActualAmount(order.getTotalAmount().add(order.getDeliveryFee()));
        order.setMerchantName("默认商家");
        order.setDeliveryAddress("默认地址");
        order.setDeliveryPhone("13800138000");
        order.setDeliveryName("默认收货人");
        
        orderMapper.insert(order);
        
        // 创建订单项
        for (CreateOrderDTO.OrderItemDTO itemDTO : createOrderDTO.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setDishId(itemDTO.getDishId());
            orderItem.setQuantity(itemDTO.getQuantity());
            // TODO: 设置菜品信息和价格
            orderItem.setDishName("默认菜品");
            orderItem.setPrice(BigDecimal.valueOf(20.00));
            orderItem.setSubtotal(orderItem.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
            
            orderItemMapper.insert(orderItem);
        }
        
        return order;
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
}