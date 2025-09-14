package com.cmq.service.scheduled;

import com.cmq.constants.StatusConstants;
import com.cmq.entity.Order;
import com.cmq.mapper.OrderMapper;
import com.cmq.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单定时任务服务
 * 处理超时未支付订单自动取消
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderScheduledService {
    
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    
    /**
     * 每分钟检查一次超时未支付订单并自动取消
     * 超时时间设置为30分钟
     */
    @Scheduled(cron = "0 * * * * ?")
    @Transactional
    public void cancelTimeoutOrders() {
        log.info("开始检查超时未支付订单...");
        
        // 查询30分钟前创建的待支付订单
        LocalDateTime timeout = LocalDateTime.now().minusMinutes(30);
        List<Order> timeoutOrders = orderMapper.findTimeoutPendingPaymentOrders(
                StatusConstants.ORDER_PENDING_PAYMENT, 
                StatusConstants.PAYMENT_UNPAID, 
                timeout);
        
        if (timeoutOrders.isEmpty()) {
            log.info("没有发现超时未支付的订单");
            return;
        }
        
        log.info("发现 {} 个超时未支付订单，开始自动取消...", timeoutOrders.size());
        
        for (Order order : timeoutOrders) {
            try {
                // 调用订单服务取消订单
                orderService.cancelOrderByOrderNo(order.getOrderNo(), "超时未支付自动取消");
                log.info("订单 {} 已自动取消", order.getOrderNo());
            } catch (Exception e) {
                log.error("自动取消订单 {} 失败: {}", order.getOrderNo(), e.getMessage(), e);
            }
        }
        
        log.info("超时未支付订单检查完成");
    }
}