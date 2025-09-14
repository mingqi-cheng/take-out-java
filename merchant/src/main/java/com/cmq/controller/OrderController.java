package com.cmq.controller;

import com.cmq.feign.OrderServiceClient;
import com.cmq.vo.OrderDetailVO;
import com.cmq.vo.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 商家订单管理控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-14
 */
@RestController
@RequestMapping("/api/merchant/orders")
@RequiredArgsConstructor
@Tag(name = "商家订单管理", description = "商家订单操作接口")
public class OrderController {
    
    private final OrderServiceClient orderServiceClient;
    
    /**
     * 根据订单号获取订单详情
     */
    @GetMapping("/{orderNo}/detail")
    @Operation(summary = "根据订单号获取订单详情", description = "根据订单号获取订单详情（包含菜品信息）")
    @ApiResponse(responseCode = "200", description = "获取订单详情成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<OrderDetailVO> getOrderDetailByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        return orderServiceClient.getOrderDetailByOrderNo(orderNo);
    }
    
    /**
     * 支付订单
     */
    @PutMapping("/{orderNo}/pay")
    @Operation(summary = "支付订单", description = "更新订单支付状态")
    @ApiResponse(responseCode = "200", description = "支付成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> payOrderByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "支付方式", required = true) 
            @RequestParam String paymentMethod) {
        return orderServiceClient.payOrderByOrderNo(orderNo, paymentMethod);
    }
    
    /**
     * 接单
     */
    @PutMapping("/{orderNo}/accept")
    @Operation(summary = "接单", description = "商家接单")
    @ApiResponse(responseCode = "200", description = "接单成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> acceptOrderByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        return orderServiceClient.acceptOrderByOrderNo(orderNo);
    }
    
    /**
     * 拒绝订单
     */
    @PutMapping("/{orderNo}/reject")
    @Operation(summary = "拒绝订单", description = "商家拒绝订单")
    @ApiResponse(responseCode = "200", description = "拒绝订单成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> rejectOrderByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "拒绝原因", required = true) 
            @RequestParam String reason) {
        return orderServiceClient.rejectOrderByOrderNo(orderNo, reason);
    }
    
    /**
     * 开始配送
     */
    @PutMapping("/{orderNo}/deliver")
    @Operation(summary = "开始配送", description = "订单开始配送")
    @ApiResponse(responseCode = "200", description = "开始配送", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> startDeliveryByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        return orderServiceClient.startDeliveryByOrderNo(orderNo);
    }
    
    /**
     * 完成订单
     */
    @PutMapping("/{orderNo}/complete")
    @Operation(summary = "完成订单", description = "订单完成")
    @ApiResponse(responseCode = "200", description = "订单完成", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> completeOrderByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo) {
        return orderServiceClient.completeOrderByOrderNo(orderNo);
    }
    
    /**
     * 取消订单
     */
    @PutMapping("/{orderNo}/cancel")
    @Operation(summary = "取消订单", description = "取消订单")
    @ApiResponse(responseCode = "200", description = "订单取消成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> cancelOrderByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "取消原因", required = true) 
            @RequestParam String reason) {
        return orderServiceClient.cancelOrderByOrderNo(orderNo, reason);
    }
    
    /**
     * 更新订单状态
     */
    @PutMapping("/{orderNo}/status")
    @Operation(summary = "更新订单状态", description = "更新订单状态")
    @ApiResponse(responseCode = "200", description = "状态更新成功", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> updateOrderStatusByOrderNo(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "订单状态", required = true) 
            @RequestParam Integer status) {
        return orderServiceClient.updateOrderStatusByOrderNo(orderNo, status);
    }
}