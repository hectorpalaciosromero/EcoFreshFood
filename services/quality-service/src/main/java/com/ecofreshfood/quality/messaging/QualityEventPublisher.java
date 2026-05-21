package com.ecofreshfood.quality.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class QualityEventPublisher {

    private static final String EXCHANGE = "ecofresh.exchange";
    private static final String KEY_APPROVED = "quality.approved";
    private static final String KEY_REJECTED = "quality.rejected";

    private final RabbitTemplate rabbitTemplate;

    public void publishQualityApproved(Long auditId, Long productId, String batchCode) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "QUALITY_APPROVED");
        event.put("auditId", auditId);
        event.put("productId", productId);
        event.put("batchCode", batchCode);
        event.put("timestamp", Instant.now().toString());

        rabbitTemplate.convertAndSend(EXCHANGE, KEY_APPROVED, event);
        log.info("Published QUALITY_APPROVED event: auditId={} productId={}", auditId, productId);
    }

    public void publishQualityRejected(Long auditId, Long productId, String batchCode, String reason) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventType", "QUALITY_REJECTED");
        event.put("auditId", auditId);
        event.put("productId", productId);
        event.put("batchCode", batchCode);
        event.put("reason", reason);
        event.put("timestamp", Instant.now().toString());

        rabbitTemplate.convertAndSend(EXCHANGE, KEY_REJECTED, event);
        log.warn("Published QUALITY_REJECTED event: auditId={} productId={} reason={}", auditId, productId, reason);
    }
}
