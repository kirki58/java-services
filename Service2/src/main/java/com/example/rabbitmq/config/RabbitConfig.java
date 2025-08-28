package com.example.rabbitmq.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    
    public static final String QUEUE_NAME = "string-queue";
    
    @Bean
    public Queue stringQueue() {
        return QueueBuilder.durable(QUEUE_NAME).build();
    }
}