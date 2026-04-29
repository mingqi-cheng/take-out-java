package com.cmq.feign;

import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 订单服务 Feign 客户端降级处理
 * 
 * @author cmq
 */
@Component
public class OrderFeignClientFallback implements OrderFeignClient {
    
    @Override
    public R<PageResult> getOrders(String orderNo, Integer status, Long merchantId, 
                                    Long userId, Integer pageNum, Integer pageSize) {
        return R.error("订单服务调用失败");
    }
    
    @Override
    public R<Map<String, Object>> getOrderById(Long id) {
        return R.error("订单服务调用失败");
    }
    
    @Override
    public R<Map<String, Object>> getOrderStatistics() {
        return R.error("订单服务调用失败");
    }
}
