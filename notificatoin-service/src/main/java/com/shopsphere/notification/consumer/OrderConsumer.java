package com.shopsphere.notification.consumer;

import com.shopsphere.notification.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consumeOrderNotification(Map<String, Object> event) {
        log.info("📩 [RabbitMQ Notification] Received ORDER_PLACED event: {}", event);
        log.info("📧 Dispatched email/SMS confirmation to customer: {}", event.get("userId"));
    }
}