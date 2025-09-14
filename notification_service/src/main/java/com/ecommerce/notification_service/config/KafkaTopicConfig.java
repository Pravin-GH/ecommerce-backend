package com.ecommerce.notification_service.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.order-topic:order.events}")
    private String orderTopic;

    @Value("${app.kafka.delivery-topic:delivery.events}")
    private String deliveryTopic;

    @Bean
    public NewTopic orderEventsTopic() {
        return TopicBuilder.name(orderTopic).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic deliveryEventsTopic() {
        return TopicBuilder.name(deliveryTopic).partitions(1).replicas(1).build();
    }
}

