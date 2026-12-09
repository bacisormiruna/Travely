package com.travely.notifications.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "travely.events";

    public static final String PASSWORD_RESET_QUEUE = "notification.password-reset";
    public static final String PASSWORD_RESET_ROUTING_KEY = "auth.password-reset-requested";

    @Bean
    public TopicExchange travelyExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    public Queue passwordResetQueue() {
        return QueueBuilder.durable(PASSWORD_RESET_QUEUE).build();
    }

    @Bean
    public Binding passwordResetBinding(Queue passwordResetQueue, TopicExchange travelyExchange) {
        return BindingBuilder.bind(passwordResetQueue)
                .to(travelyExchange)
                .with(PASSWORD_RESET_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
