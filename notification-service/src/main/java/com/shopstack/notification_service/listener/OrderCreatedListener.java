package com.shopstack.notification_service.listener;

import java.util.concurrent.ThreadLocalRandom;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import com.shopstack.notification_service.dto.OrderCreatedEvent;
import com.shopstack.notification_service.service.MailService; // 1. Import MailService

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedListener {
    
    private final MailService mailService; // 2. Inject MailService

    @KafkaListener(
        topics = "${kafka.topics.orderCreated}",
        containerFactory = "orderCreatedKafkaListenerContainerFactory"
    )
    public void onOrderCreated(OrderCreatedEvent event,
        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
        @Header(KafkaHeaders.OFFSET) long offset,
        @Header(KafkaHeaders.RECEIVED_PARTITION) int partition
    ){
        log.info("Received order.created event: {} topic={} partition={} offset={}", event, topic, partition, offset);

        // 3. ACTUAL LOGIC: Send the real email
        try {
            mailService.sendOrderCreatedEmail(event);
            log.info("Mail successfully sent for orderId={}", event.orderId());
        } catch (Exception e) {
            log.error("Failed to send email for orderId={}: {}", event.orderId(), e.getMessage());
            throw e; // Rethrow to trigger Kafka retry/DLQ logic
        }

        // Keep your simulated failure for testing retries if you want
        if (ThreadLocalRandom.current().nextInt(0,10) == 0) {
            throw new RuntimeException("Simulated transient email failure");
        }
    }
}
