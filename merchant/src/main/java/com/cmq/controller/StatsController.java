package com.cmq.controller;

import com.cmq.service.StatsService;
import com.cmq.utils.JwtUtils;
import com.cmq.vo.R;
import com.cmq.vo.SalesStatsVO;
import com.cmq.vo.OrderStatsVO;
import com.cmq.vo.DishRankingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 统计管理控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Tag(name = "统计管理", description = "统计管理相关接口")
public class StatsController {
    
    private final StatsService statsService;
    private final JwtUtils jwtUtils;
    
    /**
     * 获取销售统计数据
     *
     * @return 销售统计数据
     */
    @GetMapping("/sales")
    @Operation(summary = "获取销售统计数据", description = "获取商家的销售统计数据，包括今日收入、昨日收入、环比增长率、本周收入、本月收入")
    public R<SalesStatsVO> getSalesStats(HttpServletRequest request) {
        // 从认证信息中获取商家ID
        Long merchantId = getMerchantIdFromRequest(request);
        System.out.println(merchantId);
        SalesStatsVO salesStats = statsService.getSalesStats(merchantId);
        return R.success(salesStats);
    }
    
    /**
     * 获取订单统计数据
     *
     * @return 订单统计数据
     */
    @GetMapping("/orders")
    @Operation(summary = "获取订单统计数据", description = "获取商家的订单统计数据，包括今日订单数、昨日订单数、已完成订单数、待处理订单数、制作中订单数、本周订单数、本月订单数")
    public R<OrderStatsVO> getOrderStats(HttpServletRequest request) {
        // 从认证信息中获取商家ID
        Long merchantId = getMerchantIdFromRequest(request);
        System.out.println(merchantId);
        OrderStatsVO orderStats = statsService.getOrderStats(merchantId);
        return R.success(orderStats);
    }
    
    /**
     * 获取菜品销售排行
     *
     * @return 菜品销售排行
     */
    @GetMapping("/dish-ranking")
    @Operation(summary = "获取菜品销售排行", description = "获取商家的菜品销售排行，包括菜品ID、菜品名称、菜品价格、销售数量")
    public R<List<DishRankingVO>> getDishRanking(HttpServletRequest request) {
        // 从认证信息中获取商家ID
        Long merchantId = getMerchantIdFromRequest(request);
        System.out.println(merchantId);
        List<DishRankingVO> dishRanking = statsService.getDishRanking(merchantId);
        return R.success(dishRanking);
    }
    
    /**
     * 从请求中获取商家ID
     *
     * @param request HTTP请求
     * @return 商家ID
     */
    private Long getMerchantIdFromRequest(HttpServletRequest request) {
        // 从请求头中获取token
        String token = request.getHeader(jwtUtils.getHeaderName());
        if (token != null && !token.isEmpty()) {
            try {

                // 从token中解析用户ID
                return jwtUtils.getUserId(token);
            } catch (Exception e) {
                // 如果解析失败，返回默认商家ID（仅用于测试）
                return 1L;
            }
        }
        // 如果没有token，返回默认商家ID（仅用于测试）
        return 1L;
    }
}