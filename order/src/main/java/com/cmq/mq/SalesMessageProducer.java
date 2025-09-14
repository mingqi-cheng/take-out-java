package com.cmq.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 销量消息生产者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SalesMessageProducer {
    
    private final RocketMQTemplate rocketMQTemplate;
    
    /**
     * 发送增加销量消息
     */
    public void sendIncreaseSalesMessage(Long merchantId, Map<Long, Integer> dishQuantities) {
        try {
            // 创建消息内容
            SalesMessage salesMessage = new SalesMessage(merchantId, dishQuantities);
            
            rocketMQTemplate.sendOneWay("sales-increase-topic", 
                MessageBuilder.withPayload(salesMessage).build());
            log.info("发送增加销量消息成功: 商家ID={}, 菜品销量={}", merchantId, dishQuantities);
        } catch (Exception e) {
            log.error("发送增加销量消息失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 销量消息实体类
     */
    public static class SalesMessage {
        private Long merchantId;
        private Map<Long, Integer> dishQuantities;
        
        public SalesMessage() {}
        
        public SalesMessage(Long merchantId, Map<Long, Integer> dishQuantities) {
            this.merchantId = merchantId;
            this.dishQuantities = dishQuantities;
        }
        
        // Getters and Setters
        public Long getMerchantId() {
            return merchantId;
        }
        
        public void setMerchantId(Long merchantId) {
            this.merchantId = merchantId;
        }
        
        public Map<Long, Integer> getDishQuantities() {
            return dishQuantities;
        }
        
        public void setDishQuantities(Map<Long, Integer> dishQuantities) {
            this.dishQuantities = dishQuantities;
        }
    }
}