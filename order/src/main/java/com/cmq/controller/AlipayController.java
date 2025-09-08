package com.cmq.controller;

import com.alipay.api.AlipayApiException;
import com.cmq.entity.Order;
import com.cmq.service.AlipayService;
import com.cmq.service.OrderService;
import com.cmq.vo.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * 支付宝支付控制器
 * 
 * 提供支付宝沙箱环境下的支付功能，包括支付页面生成、异步通知处理、同步返回处理和支付状态查询
 */
@Slf4j
@RestController
@RequestMapping("/api/orders/alipay")
@RequiredArgsConstructor
@Tag(name = "支付宝支付", description = "支付宝沙箱环境支付相关接口")
public class AlipayController {
    
    private final AlipayService alipayService;
    private final OrderService orderService;
    
    /**
     * 发起支付
     * 
     * 根据订单号生成支付宝支付页面，重定向到支付宝进行支付
     *
     * @param orderNo 订单号
     * @param response HttpServletResponse
     * @throws IOException IO异常
     */
    @PostMapping("/pay/{orderNo}")
    @Operation(summary = "发起支付", description = "根据订单号生成支付宝支付页面")
    @ApiResponse(responseCode = "200", description = "返回支付宝支付页面HTML表单")
    public void pay(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo, 
            HttpServletResponse response) throws IOException {
        try {
            // 获取订单信息
            Order order = orderService.getOrderByOrderNo(orderNo);
            
            if (order == null) {
                response.getWriter().write("订单不存在");
                return;
            }
            
            // 生成支付页面
            String form = alipayService.generatePayPage(order);
            
            // 直接将完整的表单html输出到页面
            response.setContentType("text/html;charset=" + "UTF-8");
            response.getWriter().write(form);
            response.getWriter().flush();
            response.getWriter().close();
        } catch (AlipayApiException e) {
            log.error("生成支付页面失败", e);
            response.getWriter().write("支付页面生成失败: " + e.getMessage());
        }
    }
    
    /**
     * 支付宝异步通知
     * 
     * 接收支付宝异步通知，处理支付结果并更新订单状态
     *
     * @param request HttpServletRequest
     * @return 处理结果 success表示成功，fail表示失败
     */
    @PostMapping("/notify")
    @Operation(summary = "支付宝异步通知", description = "接收支付宝异步通知，处理支付结果")
    @ApiResponse(responseCode = "200", description = "返回success表示处理成功，fail表示处理失败")
    public String notify(HttpServletRequest request) {
        return alipayService.handleNotify(request);
    }
    
    /**
     * 支付宝同步返回
     * 
     * 处理支付宝同步返回，用户支付后跳转回商户页面
     *
     * @param request HttpServletRequest
     * @return R<String> 统一响应格式
     */
    @GetMapping("/return")
    @Operation(summary = "支付宝同步返回", description = "处理支付宝同步返回")
    @ApiResponse(responseCode = "200", description = "统一响应格式", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> returnUrl(HttpServletRequest request) {
        boolean success = alipayService.handleReturn(request);
        if (success) {
            return R.success("支付成功");
        } else {
            return R.error("支付失败");
        }
    }
    
    /**
     * 查询支付状态
     * 
     * 查询指定订单的支付状态
     *
     * @param orderNo 订单号
     * @return R<Boolean> 统一响应格式，true表示已支付，false表示未支付
     */
    @GetMapping("/status/{orderNo}")
    @Operation(summary = "查询支付状态", description = "查询指定订单的支付状态")
    @ApiResponse(responseCode = "200", description = "统一响应格式", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<Boolean> queryPayStatus(
            @Parameter(description = "订单号", required = true) @PathVariable String orderNo) {
        try {
            boolean paid = alipayService.queryPayStatus(orderNo);
            return R.success(paid);
        } catch (AlipayApiException e) {
            log.error("查询支付状态失败", e);
            return R.error("查询支付状态失败: " + e.getMessage());
        }
    }
}