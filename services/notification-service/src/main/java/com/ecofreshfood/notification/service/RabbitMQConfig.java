package com.ecofreshfood.notification.service;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for notification-service.
 * Declares all queues, the shared topic exchange, and bindings.
 */
@Configuration
public class RabbitMQConfig {

    // Exchange
    public static final String EXCHANGE = "ecofresh.exchange";

    // Queues
    public static final String ORDER_QUEUE            = "order.queue";
    public static final String QUALITY_APPROVED_QUEUE = "quality.approved.queue";
    public static final String QUALITY_REJECTED_QUEUE = "quality.rejected.queue";
    public static final String USER_QUEUE             = "user.queue";

    // Routing keys
    public static final String KEY_ORDER_CREATED      = "order.created";
    public static final String KEY_QUALITY_APPROVED   = "quality.approved";
    public static final String KEY_QUALITY_REJECTED   = "quality.rejected";
    public static final String KEY_USER_REGISTERED    = "user.registered";

    @Bean
    public TopicExchange ecoFreshExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE).durable(true).build();
    }

    @Bean
    public Queue orderQueue() {
        return QueueBuilder.durable(ORDER_QUEUE).build();
    }

    @Bean
    public Queue qualityApprovedQueue() {
        return QueueBuilder.durable(QUALITY_APPROVED_QUEUE).build();
    }

    @Bean
    public Queue qualityRejectedQueue() {
        return QueueBuilder.durable(QUALITY_REJECTED_QUEUE).build();
    }

    @Bean
    public Queue userQueue() {
        return QueueBuilder.durable(USER_QUEUE).build();
    }

    @Bean
    public Binding orderBinding() {
        return BindingBuilder.bind(orderQueue()).to(ecoFreshExchange()).with(KEY_ORDER_CREATED);
    }

    @Bean
    public Binding qualityApprovedBinding() {
        return BindingBuilder.bind(qualityApprovedQueue()).to(ecoFreshExchange()).with(KEY_QUALITY_APPROVED);
    }

    @Bean
    public Binding qualityRejectedBinding() {
        return BindingBuilder.bind(qualityRejectedQueue()).to(ecoFreshExchange()).with(KEY_QUALITY_REJECTED);
    }

    @Bean
    public Binding userBinding() {
        return BindingBuilder.bind(userQueue()).to(ecoFreshExchange()).with(KEY_USER_REGISTERED);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
