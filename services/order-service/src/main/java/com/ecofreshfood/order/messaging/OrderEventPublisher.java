package com.ecofreshfood.order.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderEventPublisher {

    private static final String EXCHANGE = "ecofresh.exchange";
    private static final String ROUTING_KEY = "order.created";

    private final RabbitTemplate rabbitTemplate;

    public void publishOrderCreated(Long orderId, String orderNumber, String customerEmail, BigDecimal total) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "ORDER_CREATED");
        event.put("orderId", orderId);
        event.put("orderNumber", orderNumber);
        event.put("customerEmail", customerEmail);
        event.put("totalAmount", total.toString());
        event.put("timestamp", Instant.now().toString());

        try {
            rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY, event);
            log.info("Published ORDER_CREATED event: {} for {}", orderNumber, customerEmail);
        } catch (Exception e) {
            log.error("Failed to publish ORDER_CREATED event: {}", e.getMessage(), e);
        }
    }
}
