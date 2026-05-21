package com.ecofreshfood.quality.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares the shared topic exchange for quality-service.
 * RabbitMQ exchange declaration is idempotent — safe to declare in multiple services.
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE                = "ecofresh.exchange";
    public static final String QUALITY_APPROVED_QUEUE  = "quality.approved.queue";
    public static final String QUALITY_REJECTED_QUEUE  = "quality.rejected.queue";
    public static final String KEY_QUALITY_APPROVED    = "quality.approved";
    public static final String KEY_QUALITY_REJECTED    = "quality.rejected";

    @Bean
    public TopicExchange ecoFreshExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE).durable(true).build();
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
    public Binding qualityApprovedBinding() {
        return BindingBuilder.bind(qualityApprovedQueue()).to(ecoFreshExchange()).with(KEY_QUALITY_APPROVED);
    }

    @Bean
    public Binding qualityRejectedBinding() {
        return BindingBuilder.bind(qualityRejectedQueue()).to(ecoFreshExchange()).with(KEY_QUALITY_REJECTED);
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
