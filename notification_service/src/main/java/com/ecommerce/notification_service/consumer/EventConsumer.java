package com.ecommerce.notification_service.consumer;

import com.ecommerce.notification_service.model.EventEnvelope;
import com.ecommerce.notification_service.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventConsumer {

    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    @Value("${app.kafka.order-topic:order.events}")
    private String orderTopic;

    @Value("${app.kafka.delivery-topic:delivery.events}")
    private String deliveryTopic;

    @KafkaListener(topics = "${app.kafka.order-topic:order.events}", groupId = "notification-service", containerFactory = "kafkaListenerContainerFactory")
    public void onOrderEvent(ConsumerRecord<String, String> record) {
        handleRecord(record);
    }

    @KafkaListener(topics = "${app.kafka.delivery-topic:delivery.events}", groupId = "notification-service", containerFactory = "kafkaListenerContainerFactory")
    public void onDeliveryEvent(ConsumerRecord<String, String> record) {
        handleRecord(record);
    }

    private void handleRecord(ConsumerRecord<String, String> record) {
        try {
            String value = record.value();
            EventEnvelope event = objectMapper.readValue(value, EventEnvelope.class);
            notificationService.handle(event);
        } catch (Exception e) {
            // TODO: add error topic
            log.error("Failed to process record from topic={}, partition={}, offset={}: {}", record.topic(), record.partition(), record.offset(), e.getMessage(), e);
        }
    }
}
