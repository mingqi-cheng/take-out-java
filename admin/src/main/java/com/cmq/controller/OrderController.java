package com.cmq.controller;

import com.cmq.feign.OrderFeignClient;
import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 订单管理控制器
 * 
 * @author cmq
 */
@RestController
@RequestMapping("/api/admin/orders")
public class OrderController {
    
    @Autowired
    private OrderFeignClient orderFeignClient;
    
    /**
     * 分页查询订单列表
     */
    @GetMapping
    public R<PageResult> getOrders(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        
        return orderFeignClient.getOrders(orderNo, status, merchantId, userId, pageNum, pageSize);
    }
    
    /**
     * 获取订单详情
     */
    @GetMapping("/{id}")
    public R<Map<String, Object>> getOrderById(@PathVariable Long id) {
        return orderFeignClient.getOrderById(id);
    }
}
