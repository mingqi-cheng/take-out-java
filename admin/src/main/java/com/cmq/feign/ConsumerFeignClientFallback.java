package com.cmq.feign;

import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 消费者服务 Feign 客户端降级处理
 * 
 * @author cmq
 */
@Component
public class ConsumerFeignClientFallback implements ConsumerFeignClient {
    
    @Override
    public R<PageResult> getUsers(String username, String phone, Integer status, 
                                   Integer pageNum, Integer pageSize) {
        return R.error("消费者服务调用失败");
    }
    
    @Override
    public R<Map<String, Object>> getUserById(Long id) {
        return R.error("消费者服务调用失败");
    }
    
    @Override
    public R<Void> updateUserStatus(Long id, Integer status) {
        return R.error("消费者服务调用失败");
    }
    
    @Override
    public R<Map<String, Object>> getUserStatistics() {
        return R.error("消费者服务调用失败");
    }
}
