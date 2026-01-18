package com.shopstack.notification_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.util.backoff.ExponentialBackOff;

import com.shopstack.notification_service.dto.OrderCreatedEvent;

import java.util.Map;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;

@EnableKafka
@Configuration
public class KafkaConfig {

    @Value("${kafka.topics.orderCreated}")
    private String orderCreatedTopic;

    @Value("${kafka.topics.orderCreatedDlq}")
    private String orderCreatedDlqTopic;

    // 1. Topic Definition
    @Bean
    NewTopic orderCreated() {
        return new NewTopic(orderCreatedTopic, 3, (short) 1);
    }

    @Bean
    NewTopic orderCreatedDlq() {
        return new NewTopic(orderCreatedDlqTopic, 3, (short) 1);
    }


    // 2. Producer Factory (How to make messages)
    @Bean
    ProducerFactory<String, Object> producerFactory(Environment env) {
        Map<String, Object> props = Map.of(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                env.getProperty("spring.kafka.bootstrap-servers"), ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class, ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        return new DefaultKafkaProducerFactory<>(props);
    }

    // 3. Kafka Template (The tool used to actually send messages to the DLQ)
    @Bean
    KafkaTemplate<String, Object> kafkaTemplate(ProducerFactory<String, Object> pf){
        return new KafkaTemplate<>(pf);
    }

    // 4. Listener Container Factory (How to listen for messages)
    @Bean
    ConcurrentKafkaListenerContainerFactory<String, OrderCreatedEvent> orderCreatedKafkaListenerContainerFactory(
            ConsumerFactory<String, OrderCreatedEvent> consumerFactory,
            KafkaTemplate<String, Object> kafkaTemplate) {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, OrderCreatedEvent>();
        factory.setConsumerFactory(consumerFactory);

        var backoff = new ExponentialBackOff(500L, 2.0);
        backoff.setMaxElapsedTime(5_000L);

        var errorHandler = new DefaultErrorHandler((record, ex) -> {
            kafkaTemplate.send(orderCreatedDlqTopic, (String) record.key(), (Object) record.value());
        }, backoff);

        factory.setCommonErrorHandler(errorHandler);
        factory.setConcurrency(3);
        return factory;
    }

    // 5. Consumer Factory (How to read/deserialize messages)
    @Bean
    public ConsumerFactory<String, OrderCreatedEvent> consumerFactory(Environment env){
        var deser = new JsonDeserializer<>(OrderCreatedEvent.class);

        deser.addTrustedPackages("*");
        Map<String, Object> props = Map.of(
            ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, env.getProperty("spring.kafka.bootstrap-servers"),
            ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
            ConsumerConfig.GROUP_ID_CONFIG, env.getProperty("spring.kafka.consumer.group-id","notification-service")
        );

        return new DefaultKafkaConsumerFactory<>(props, new StringDeserializer(), deser);
    }

}
