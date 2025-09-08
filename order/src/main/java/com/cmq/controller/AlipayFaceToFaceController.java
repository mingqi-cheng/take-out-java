package com.cmq.controller;

import com.alipay.api.AlipayApiException;
import com.alipay.api.response.AlipayTradePayResponse;
import com.cmq.entity.Order;
import com.cmq.service.AlipayFaceToFaceService;
import com.cmq.service.OrderService;
import com.cmq.vo.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 支付宝当面付控制器
 * 
 * 提供支付宝当面付（条码支付）相关接口
 */
@Slf4j
@RestController
@RequestMapping("/api/orders/alipay/f2f")
@RequiredArgsConstructor
@Tag(name = "支付宝当面付", description = "支付宝当面付（条码支付）相关接口")
public class AlipayFaceToFaceController {
    
    private final AlipayFaceToFaceService alipayFaceToFaceService;
    private final OrderService orderService;
    
    /**
     * 当面付条码支付
     */
    @PostMapping("/pay/{orderNo}")
    @Operation(summary = "当面付条码支付", description = "通过用户付款码完成当面付支付")
    @ApiResponse(responseCode = "200", description = "支付处理完成", 
                 content = @Content(schema = @Schema(implementation = R.class)))
    public R<String> pay(
            @Parameter(description = "订单号", required = true) 
            @PathVariable String orderNo,
            @Parameter(description = "用户付款码", required = true) 
            @RequestParam String authCode) {
        try {
            // 获取订单信息
            Order order = orderService.getOrderByOrderNo(orderNo);
            if (order == null) {
                return R.error("订单不存在");
            }
            
            // 执行当面付支付
            AlipayTradePayResponse response = alipayFaceToFaceService.pay(order, authCode);
            
            // 根据支付结果返回相应信息
            if ("10000".equals(response.getCode())) {
                return R.success("支付处理成功，请等待最终结果确认");
            } else if ("40004".equals(response.getCode())) {
                return R.error("支付失败: " + response.getSubMsg());
            } else if ("10003".equals(response.getCode())) {
                return R.success("等待用户付款，请稍后查询支付结果");
            } else if ("20000".equals(response.getCode())) {
                return R.error("支付处理异常，请稍后查询支付结果");
            } else {
                return R.error("支付处理未知状态: " + response.getMsg());
            }
        } catch (AlipayApiException e) {
            log.error("当面付支付失败，订单号: {}", orderNo, e);
            return R.error("支付处理失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("当面付支付异常，订单号: {}", orderNo, e);
            return R.error("支付处理异常: " + e.getMessage());
        }
    }
}