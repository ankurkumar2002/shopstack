package com.shopstack.order_service.kafka;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.shopstack.order_service.entity.dto.OrderCreatedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.topics.orderCreated}")
    private String topic;

    public void publishOrderCreated(OrderCreatedEvent event){
        kafkaTemplate.send(topic, event.orderId().toString(),event);
        log.info("Successfully pushed message to Kafka for order: {}", event.orderId());

    }
}
