package com.cmq.feign;

import com.cmq.vo.PageResult;
import com.cmq.vo.R;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 商家服务 Feign 客户端降级处理
 * 
 * @author cmq
 */
@Component
public class MerchantFeignClientFallback implements MerchantFeignClient {
    
    @Override
    public R<PageResult> getMerchants(String name, Integer status, Integer pageNum, Integer pageSize) {
        return R.error("商家服务调用失败");
    }
    
    @Override
    public R<Map<String, Object>> getMerchantById(Long id) {
        return R.error("商家服务调用失败");
    }
    
    @Override
    public R<Void> updateMerchantStatus(Long id, Integer status) {
        return R.error("商家服务调用失败");
    }
    
    @Override
    public R<Void> deleteMerchant(Long id) {
        return R.error("商家服务调用失败");
    }
    
    @Override
    public R<Map<String, Object>> getMerchantStatistics() {
        return R.error("商家服务调用失败");
    }
}
