package com.cmq.controller;

import com.cmq.dto.CreateOrderDTO;
import com.cmq.dto.OrderQueryDTO;
import com.cmq.entity.Order;
import com.cmq.service.OrderService;
import com.cmq.vo.OrderDetailVO;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "订单管理", description = "订单全生命周期管理接口")
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * 创建订单
     */
    @PostMapping
    @Operation(summary = "创建订单", description = "创建新的订单")
    @ApiResponse(responseCode = "200", description = "订单创建成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<Order> createOrder(
            @Parameter(description = "创建订单DTO", required = true) 
            @Valid @RequestBody CreateOrderDTO createOrderDTO) {
        Order order = orderService.createOrder(createOrderDTO);
        return R.success("订单创建成功", order);
    }
    
    /**
     * 根据订单号获取订单
     */
    @GetMapping("/orderNo/{orderNo}")
    @Operation(summary = "根据订单号获取订单", description = "根据订单号获取订单详情")
    @ApiResponse(responseCode = "200", description = "获取订单成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<Order> getOrderByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        Order order = orderService.getOrderByOrderNo(orderNo);
        System.out.println(order);
        return R.success(order);
    }
    
    /**
     * 根据订单号获取订单详情
     */
    @GetMapping("/{orderNo}/detail")
    @Operation(summary = "根据订单号获取订单详情", description = "根据订单号获取订单详情（包含菜品信息）")
    @ApiResponse(responseCode = "200", description = "获取订单详情成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<OrderDetailVO> getOrderDetail(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        OrderDetailVO orderDetail = orderService.getOrderDetailByOrderNo(orderNo);
        return R.success(orderDetail);
    }
    
    /**
     * 分页查询订单
     */
    @GetMapping
    @Operation(summary = "分页查询订单", description = "分页查询订单列表")
    @ApiResponse(responseCode = "200", description = "查询订单成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<PageResult<Order>> getOrders(
            @Parameter(description = "订单查询参数") 
            @Valid OrderQueryDTO queryDTO) {
        PageResult<Order> result = orderService.getOrders(queryDTO);
        return R.success(result);
    }
    
    /**
     * 支付订单
     */
    @PutMapping("/{orderNo}/pay")
    @Operation(summary = "支付订单", description = "更新订单支付状态")
    @ApiResponse(responseCode = "200", description = "支付成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> payOrder(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "支付方式", required = true) 
            @RequestParam String paymentMethod) {
        orderService.payOrderByOrderNo(orderNo, paymentMethod);
        return R.success("支付成功");
    }
    
    /**
     * 接单
     */
    @PutMapping("/{orderNo}/accept")
    @Operation(summary = "接单", description = "商家接单")
    @ApiResponse(responseCode = "200", description = "接单成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> acceptOrder(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        orderService.acceptOrderByOrderNo(orderNo);
        return R.success("接单成功");
    }
    
    /**
     * 拒绝订单
     */
    @PutMapping("/{orderNo}/reject")
    @Operation(summary = "拒绝订单", description = "商家拒绝订单")
    @ApiResponse(responseCode = "200", description = "拒绝订单成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> rejectOrder(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "拒绝原因", required = true) 
            @RequestParam String reason) {
        orderService.rejectOrderByOrderNo(orderNo, reason);
        return R.success("拒绝订单成功");
    }
    
    /**
     * 开始配送
     */
    @PutMapping("/{orderNo}/deliver")
    @Operation(summary = "开始配送", description = "订单开始配送")
    @ApiResponse(responseCode = "200", description = "开始配送", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> startDelivery(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        orderService.startDeliveryByOrderNo(orderNo);
        return R.success("开始配送");
    }
    
    /**
     * 完成订单
     */
    @PutMapping("/{orderNo}/complete")
    @Operation(summary = "完成订单", description = "订单完成")
    @ApiResponse(responseCode = "200", description = "订单完成", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> completeOrder(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        orderService.completeOrderByOrderNo(orderNo);
        return R.success("订单完成");
    }
    
    /**
     * 取消订单
     */
    @PutMapping("/{orderNo}/cancel")
    @Operation(summary = "取消订单", description = "取消订单")
    @ApiResponse(responseCode = "200", description = "订单取消成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> cancelOrder(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "取消原因", required = true) 
            @RequestParam String reason) {
        orderService.cancelOrderByOrderNo(orderNo, reason);
        return R.success("订单取消成功");
    }
    
    /**
     * 更新订单状态
     */
    @PutMapping("/{orderNo}/status")
    @Operation(summary = "更新订单状态", description = "更新订单状态")
    @ApiResponse(responseCode = "200", description = "状态更新成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> updateOrderStatus(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "订单状态", required = true) 
            @RequestParam Integer status) {
        orderService.updateOrderStatusByOrderNo(orderNo, status);
        return R.success("状态更新成功");
    }
}