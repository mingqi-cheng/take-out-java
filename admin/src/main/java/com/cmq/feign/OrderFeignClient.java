package com.cmq.feign;

import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 订单服务 Feign 客户端
 *
 * @author cmq
 */
@FeignClient(name = "order-service",path ="/api")
public interface OrderFeignClient {

    /**
     * 分页查询订单列表
     */
    @GetMapping("/orders")
    R<PageResult> getOrders(
            @RequestParam(value = "orderNo", required = false) String orderNo,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "merchantId", required = false) Long merchantId,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "pageNum") Integer pageNum,
            @RequestParam(value = "pageSize") Integer pageSize
    );

    /**
     * 获取订单详情
     */
    @GetMapping("/orders/{id}")
    R<Map<String, Object>> getOrderById(@PathVariable("id") Long id);
    
    /**
     * 获取订单统计数据
     */
    @GetMapping("/orders/admin/statistics")
    R<Map<String, Object>> getOrderStatistics();
}