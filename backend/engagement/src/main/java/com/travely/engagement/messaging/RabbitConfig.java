package com.travely.engagement.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "travely.events";

    public static final String ATTRACTION_UPSERTED_QUEUE = "engagement.attraction-upserted";
    public static final String ATTRACTION_DELETED_QUEUE = "engagement.attraction-deleted";

    public static final String ATTRACTION_UPSERTED_KEY = "location.attraction-upserted";
    public static final String ATTRACTION_DELETED_KEY = "location.attraction-deleted";

    @Bean
    public TopicExchange travelyExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE).durable(true).build();
    }

    @Bean
    public Queue attractionUpsertedQueue() {
        return QueueBuilder.durable(ATTRACTION_UPSERTED_QUEUE).build();
    }

    @Bean
    public Queue attractionDeletedQueue() {
        return QueueBuilder.durable(ATTRACTION_DELETED_QUEUE).build();
    }

    @Bean
    public Binding attractionUpsertedBinding(Queue attractionUpsertedQueue, TopicExchange travelyExchange) {
        return BindingBuilder.bind(attractionUpsertedQueue).to(travelyExchange).with(ATTRACTION_UPSERTED_KEY);
    }

    @Bean
    public Binding attractionDeletedBinding(Queue attractionDeletedQueue, TopicExchange travelyExchange) {
        return BindingBuilder.bind(attractionDeletedQueue).to(travelyExchange).with(ATTRACTION_DELETED_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        JacksonJsonMessageConverter converter = new JacksonJsonMessageConverter();
        converter.setAlwaysConvertToInferredType(true);
        return converter;
    }
}
