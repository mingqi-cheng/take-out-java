package com.cmq.mq;

import com.cmq.mq.SalesMessageProducer.SalesMessage;
import com.cmq.service.SalesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 销量增加消息消费者
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "sales-increase-topic", consumerGroup = "merchant-sales-increase-group")
public class SalesIncreaseConsumer implements RocketMQListener<SalesMessage> {
    
    private final SalesService salesService;
    
    @Override
    public void onMessage(SalesMessage salesMessage) {
        try {
            log.info("接收到增加销量消息: 商家ID={}, 菜品销量={}", salesMessage.getMerchantId(), salesMessage.getDishQuantities());
            salesService.increaseSales(salesMessage.getMerchantId(), salesMessage.getDishQuantities());
            log.info("增加销量处理完成: 商家ID={}, 菜品销量={}", salesMessage.getMerchantId(), salesMessage.getDishQuantities());
        } catch (Exception e) {
            log.error("增加销量处理失败: {}", e.getMessage(), e);
            // 可以在这里添加失败重试逻辑或死信队列处理
        }
    }
}