package com.cmq.feign;

import com.cmq.vo.OrderDetailVO;
import com.cmq.vo.R;
import com.cmq.vo.DailyRevenueVO;
import com.cmq.vo.DailyOrdersVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单服务Feign客户端
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@FeignClient(name = "order-service")
public interface OrderServiceClient {
    
    /**
     * 根据订单号获取订单详情
     *
     * @param orderNo 订单号
     * @return 订单详情
     */
    @GetMapping("/api/orders/{orderNo}/detail")
    R<OrderDetailVO> getOrderDetailByOrderNo(@PathVariable("orderNo") String orderNo);
    
    /**
     * 支付订单
     *
     * @param orderNo 订单号
     * @param paymentMethod 支付方式
     * @return 操作结果
     */
    @PutMapping("/api/orders/{orderNo}/pay")
    R<String> payOrderByOrderNo(@PathVariable("orderNo") String orderNo, 
                               @RequestParam("paymentMethod") String paymentMethod);
    
    /**
     * 接单
     *
     * @param orderNo 订单号
     * @return 操作结果
     */
    @PutMapping("/api/orders/{orderNo}/accept")
    R<String> acceptOrderByOrderNo(@PathVariable("orderNo") String orderNo);
    
    /**
     * 拒绝订单
     *
     * @param orderNo 订单号
     * @param reason 拒绝原因
     * @return 操作结果
     */
    @PutMapping("/api/orders/{orderNo}/reject")
    R<String> rejectOrderByOrderNo(@PathVariable("orderNo") String orderNo, 
                                  @RequestParam("reason") String reason);
    
    /**
     * 开始配送
     *
     * @param orderNo 订单号
     * @return 操作结果
     */
    @PutMapping("/api/orders/{orderNo}/deliver")
    R<String> startDeliveryByOrderNo(@PathVariable("orderNo") String orderNo);
    
    /**
     * 完成订单
     *
     * @param orderNo 订单号
     * @return 操作结果
     */
    @PutMapping("/api/orders/{orderNo}/complete")
    R<String> completeOrderByOrderNo(@PathVariable("orderNo") String orderNo);
    
    /**
     * 取消订单
     *
     * @param orderNo 订单号
     * @param reason 取消原因
     * @return 操作结果
     */
    @PutMapping("/api/orders/{orderNo}/cancel")
    R<String> cancelOrderByOrderNo(@PathVariable("orderNo") String orderNo, 
                                  @RequestParam("reason") String reason);
    
    /**
     * 更新订单状态
     *
     * @param orderNo 订单号
     * @param status 订单状态
     * @return 操作结果
     */
    @PutMapping("/api/orders/{orderNo}/status")
    R<String> updateOrderStatusByOrderNo(@PathVariable("orderNo") String orderNo, 
                                        @RequestParam("status") Integer status);
    
    /**
     * 获取指定时间范围内的订单总收入
     *
     * @param merchantId 商家ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单总收入
     */
    @GetMapping("/stats/revenue")
    R<BigDecimal> getOrderRevenue(@RequestParam("merchantId") Long merchantId,
                                  @RequestParam("startTime") LocalDateTime startTime,
                                  @RequestParam("endTime") LocalDateTime endTime);
    
    /**
     * 获取指定时间范围内的订单数量
     *
     * @param merchantId 商家ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    @GetMapping("/stats/count")
    R<Integer> getOrderCount(@RequestParam("merchantId") Long merchantId,
                             @RequestParam("startTime") LocalDateTime startTime,
                             @RequestParam("endTime") LocalDateTime endTime);
    
    /**
     * 根据状态获取订单数量
     *
     * @param merchantId 商家ID
     * @param status 订单状态
     * @return 订单数量
     */
    @GetMapping("/stats/count-by-status")
    R<Integer> getOrderCountByStatus(@RequestParam("merchantId") Long merchantId,
                                     @RequestParam("status") Integer status);
    
    /**
     * 获取热销菜品排行
     *
     * @param merchantId 商家ID
     * @param limit 返回记录数
     * @return 菜品排行列表
     */
    @GetMapping("/stats/dish-ranking")
    R<List<Map<String, Object>>> getDishRanking(@RequestParam("merchantId") Long merchantId,
                                                @RequestParam("limit") Integer limit);
    
    /**
     * 获取近7日收入数据
     *
     * @param merchantId 商家ID
     * @return 近7日收入数据
     */
    @GetMapping("/stats/daily-revenue")
    R<List<DailyRevenueVO>> getDailyRevenue(@RequestParam("merchantId") Long merchantId);
    
    /**
     * 获取近7日订单数据
     *
     * @param merchantId 商家ID
     * @return 近7日订单数据
     */
    @GetMapping("/stats/daily-orders")
    R<List<DailyOrdersVO>> getDailyOrders(@RequestParam("merchantId") Long merchantId);
}