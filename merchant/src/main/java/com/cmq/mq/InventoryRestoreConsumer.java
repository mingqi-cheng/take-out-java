package com.cmq.mq;

import com.cmq.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 恢复库存消息消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "inventory-restore-topic", consumerGroup = "merchant-inventory-restore-group")
public class InventoryRestoreConsumer implements RocketMQListener<Map<Long, Integer>> {
    
    private final InventoryService inventoryService;
    
    @Override
    public void onMessage(Map<Long, Integer> dishQuantities) {
        try {
            log.info("接收到恢复库存消息: {}", dishQuantities);
            inventoryService.restoreInventory(dishQuantities);
            log.info("恢复库存处理完成: {}", dishQuantities);
        } catch (Exception e) {
            log.error("恢复库存处理失败: {}", e.getMessage(), e);
            // 可以在这里添加失败重试逻辑或死信队列处理
        }
    }
}