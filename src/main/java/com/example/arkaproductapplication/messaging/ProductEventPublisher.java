package com.example.arkaproductapplication.messaging;

import com.example.arkaproductapplication.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishStockChanged(Long productId,
                                    String productName,
                                    int oldStock,
                                    int newStock,
                                    int delta,
                                    String reason) {
        try {
            Map<String, Object> message = Map.of(
                    "productId", productId,
                    "productName", productName,
                    "oldStock", oldStock,
                    "newStock", newStock,
                    "delta", delta,
                    "reason", reason,
                    "eventType", "product.stock.changed"
            );

            rabbitTemplate.convertAndSend(
                    RabbitConfig.PRODUCT_EXCHANGE,
                    RabbitConfig.STOCK_CHANGED_ROUTING_KEY,
                    message
            );

            log.info(" Evento 'product.stock.changed' publicado a RabbitMQ para producto {} ({} -> {})",
                    productName, oldStock, newStock);

        } catch (Exception e) {
            log.error(" Error al publicar evento RabbitMQ para producto {}: {}", productName, e.getMessage(), e);
        }
    }
}
