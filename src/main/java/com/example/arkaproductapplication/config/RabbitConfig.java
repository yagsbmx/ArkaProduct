package com.example.arkaproductapplication.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class RabbitConfig {

    public static final String PRODUCT_EXCHANGE = "product.events.exchange";
    public static final String STOCK_CHANGED_QUEUE = "product.stock.changed.queue";
    public static final String STOCK_CHANGED_ROUTING_KEY = "product.stock.changed";

    @Bean
    public TopicExchange productExchange() {
        return new TopicExchange(PRODUCT_EXCHANGE, true, false);
    }

    @Bean
    public Queue stockChangedQueue() {
        return new Queue(STOCK_CHANGED_QUEUE, true);
    }

    @Bean
    public Binding bindingStockChanged(Queue stockChangedQueue, TopicExchange productExchange) {
        return BindingBuilder.bind(stockChangedQueue)
                .to(productExchange)
                .with(STOCK_CHANGED_ROUTING_KEY);
    }

    @PostConstruct
    public void check() {
        log.info("✅ RabbitMQ beans created: exchange='{}', queue='{}', routingKey='{}'",
                PRODUCT_EXCHANGE, STOCK_CHANGED_QUEUE, STOCK_CHANGED_ROUTING_KEY);
    }
}
