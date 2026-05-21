package com.ecofreshfood.order.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Declares the shared topic exchange for the order-service.
 * The exchange must be declared in every service that publishes to it —
 * RabbitMQ makes declaration idempotent for durable exchanges.
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE        = "ecofresh.exchange";
    public static final String ORDER_QUEUE     = "order.queue";
    public static final String KEY_ORDER       = "order.created";

    @Bean
    public TopicExchange ecoFreshExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE).durable(true).build();
    }

    @Bean
    public Queue orderQueue() {
        return QueueBuilder.durable(ORDER_QUEUE).build();
    }

    @Bean
    public Binding orderBinding() {
        return BindingBuilder.bind(orderQueue()).to(ecoFreshExchange()).with(KEY_ORDER);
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
