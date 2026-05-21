package com.ecofreshfood.notification.messaging;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * RabbitMQ Consumer for all EcoFreshFood domain events.
 * Processes asynchronous messages and triggers notification logic.
 * In production, this would integrate with email/SMS/push notification providers.
 */
@Component
@Slf4j
public class NotificationConsumer {

    /**
     * Listens for new order creation events.
     * Sends order confirmation to the customer.
     */
    @RabbitListener(queues = "order.queue")
    public void handleOrderCreated(Map<String, Object> event) {
        log.info("📦 [NOTIFICATION] Order created event received:");
        log.info("   Order: {} | Customer: {} | Amount: {}",
                event.get("orderNumber"),
                event.get("customerEmail"),
                event.get("totalAmount"));

        // Simulate sending confirmation email
        sendEmail(
            event.get("customerEmail").toString(),
            "Order Confirmed — " + event.get("orderNumber"),
            "Your EcoFreshFood order " + event.get("orderNumber") + " has been confirmed. Total: " + event.get("totalAmount")
        );
    }

    /**
     * Listens for quality approval events.
     * Notifies internal teams that a product is now available.
     */
    @RabbitListener(queues = "quality.approved.queue")
    public void handleQualityApproved(Map<String, Object> event) {
        log.info("✅ [NOTIFICATION] Quality APPROVED event received:");
        log.info("   Audit: {} | Product: {} | Batch: {}",
                event.get("auditId"),
                event.get("productId"),
                event.get("batchCode"));

        sendInternalNotification(
            "Quality Audit Approved",
            "Batch " + event.get("batchCode") + " for product ID " + event.get("productId") + " has been APPROVED. Product is now available for sale."
        );
    }

    /**
     * Listens for quality rejection events.
     * Alerts inspector team and logs the rejection reason.
     */
    @RabbitListener(queues = "quality.rejected.queue")
    public void handleQualityRejected(Map<String, Object> event) {
        log.warn("❌ [NOTIFICATION] Quality REJECTED event received:");
        log.warn("   Audit: {} | Product: {} | Batch: {} | Reason: {}",
                event.get("auditId"),
                event.get("productId"),
                event.get("batchCode"),
                event.get("reason"));

        sendInternalNotification(
            "Quality Audit Rejected — Action Required",
            "Batch " + event.get("batchCode") + " was REJECTED. Reason: " + event.get("reason")
        );
    }

    /**
     * Listens for new user registration events.
     * Sends welcome email to new customers.
     */
    @RabbitListener(queues = "user.queue")
    public void handleUserRegistered(Map<String, Object> event) {
        log.info("👤 [NOTIFICATION] User registered event received:");
        log.info("   UserId: {} | Email: {} | Role: {}",
                event.get("userId"),
                event.get("email"),
                event.get("role"));

        sendEmail(
            event.get("email").toString(),
            "Welcome to EcoFreshFood! 🌿",
            "Thank you for joining EcoFreshFood! Your account has been created successfully."
        );
    }

    // ─── Private notification methods ─────────────────────────────────────────

    private void sendEmail(String to, String subject, String body) {
        // In production: integrate with SendGrid, AWS SES, JavaMailSender, etc.
        log.info("📧 [EMAIL] To: {} | Subject: {} | Body: {}", to, subject, body);
    }

    private void sendInternalNotification(String subject, String body) {
        // In production: integrate with Slack webhooks, Teams, PagerDuty, etc.
        log.info("🔔 [INTERNAL] Subject: {} | Body: {}", subject, body);
    }
}
