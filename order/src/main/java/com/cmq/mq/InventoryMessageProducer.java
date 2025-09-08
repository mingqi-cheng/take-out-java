package com.cmq.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 库存消息生产者
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryMessageProducer {
    
    private final RocketMQTemplate rocketMQTemplate;
    
    /**
     * 发送扣减库存消息
     */
    public void sendDeductInventoryMessage(Map<Long, Integer> dishQuantities) {
        try {
            rocketMQTemplate.sendOneWay("inventory-deduct-topic", 
                MessageBuilder.withPayload(dishQuantities).build());
            log.info("发送扣减库存消息成功: {}", dishQuantities);
        } catch (Exception e) {
            log.error("发送扣减库存消息失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 发送恢复库存消息
     */
    public void sendRestoreInventoryMessage(Map<Long, Integer> dishQuantities) {
        try {
            rocketMQTemplate.sendOneWay("inventory-restore-topic", 
                MessageBuilder.withPayload(dishQuantities).build());
            log.info("发送恢复库存消息成功: {}", dishQuantities);
        } catch (Exception e) {
            log.error("发送恢复库存消息失败: {}", e.getMessage(), e);
        }
    }
}