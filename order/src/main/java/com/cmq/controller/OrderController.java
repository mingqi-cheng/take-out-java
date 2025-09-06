package com.cmq.controller;

import com.cmq.dto.CreateOrderDTO;
import com.cmq.dto.OrderQueryDTO;
import com.cmq.entity.Order;
import com.cmq.service.OrderService;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单管理控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * 创建订单
     */
    @PostMapping
    public R<Order> createOrder(@Valid @RequestBody CreateOrderDTO createOrderDTO) {
        Order order = orderService.createOrder(createOrderDTO);
        return R.success("订单创建成功", order);
    }
    
    /**
     * 根据ID获取订单
     */
    @GetMapping("/{id}")
    public R<Order> getOrder(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return R.success(order);
    }
    
    /**
     * 根据订单号获取订单
     */
    @GetMapping("/orderNo/{orderNo}")
    public R<Order> getOrderByOrderNo(@PathVariable String orderNo) {
        Order order = orderService.getOrderByOrderNo(orderNo);
        return R.success(order);
    }
    
    /**
     * 分页查询订单
     */
    @GetMapping
    public R<PageResult<Order>> getOrders(@Valid OrderQueryDTO queryDTO) {
        PageResult<Order> result = orderService.getOrders(queryDTO);
        return R.success(result);
    }
    
    /**
     * 支付订单
     */
    @PutMapping("/{id}/pay")
    public R<String> payOrder(@PathVariable Long id, @RequestParam String paymentMethod) {
        orderService.payOrder(id, paymentMethod);
        return R.success("支付成功");
    }
    
    /**
     * 接单
     */
    @PutMapping("/{id}/accept")
    public R<String> acceptOrder(@PathVariable Long id) {
        orderService.acceptOrder(id);
        return R.success("接单成功");
    }
    
    /**
     * 拒绝订单
     */
    @PutMapping("/{id}/reject")
    public R<String> rejectOrder(@PathVariable Long id, @RequestParam String reason) {
        orderService.rejectOrder(id, reason);
        return R.success("拒绝订单成功");
    }
    
    /**
     * 开始配送
     */
    @PutMapping("/{id}/deliver")
    public R<String> startDelivery(@PathVariable Long id) {
        orderService.startDelivery(id);
        return R.success("开始配送");
    }
    
    /**
     * 完成订单
     */
    @PutMapping("/{id}/complete")
    public R<String> completeOrder(@PathVariable Long id) {
        orderService.completeOrder(id);
        return R.success("订单完成");
    }
    
    /**
     * 取消订单
     */
    @PutMapping("/{id}/cancel")
    public R<String> cancelOrder(@PathVariable Long id, @RequestParam String reason) {
        orderService.cancelOrder(id, reason);
        return R.success("订单取消成功");
    }
    
    /**
     * 更新订单状态
     */
    @PutMapping("/{id}/status")
    public R<String> updateOrderStatus(@PathVariable Long id, @RequestParam Integer status) {
        orderService.updateOrderStatus(id, status);
        return R.success("状态更新成功");
    }
}