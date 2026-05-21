package com.ecofreshfood.user.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

/**
 * Publishes user-related domain events to RabbitMQ.
 * Downstream services (notification-service) consume these events asynchronously.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class UserEventPublisher {

    private static final String EXCHANGE = "ecofresh.exchange";
    private static final String ROUTING_KEY_REGISTERED = "user.registered";

    private final RabbitTemplate rabbitTemplate;

    public void publishUserRegistered(Long userId, String email, String role) {
        Map<String, Object> event = Map.of(
                "eventType", "USER_REGISTERED",
                "userId", userId,
                "email", email,
                "role", role,
                "timestamp", Instant.now().toString()
        );

        try {
            rabbitTemplate.convertAndSend(EXCHANGE, ROUTING_KEY_REGISTERED, event);
            log.info("Published USER_REGISTERED event for userId={} email={}", userId, email);
        } catch (Exception e) {
            log.error("Failed to publish USER_REGISTERED event: {}", e.getMessage(), e);
        }
    }
}
