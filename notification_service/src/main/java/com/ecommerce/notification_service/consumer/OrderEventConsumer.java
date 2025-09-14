package com.ecommerce.notification_service.consumer;

import com.ecommerce.notification_service.model.OrderEvent;
import com.ecommerce.notification_service.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventConsumer {
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public OrderEventConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "order.events", groupId = "notification-service")
    public void handleOrderEvent(String eventJson) {
        try {
            OrderEvent event = objectMapper.readValue(eventJson, OrderEvent.class);
            notificationService.handleOrderEvent(event);
            System.out.println("Received event: " + event.getEventType() + " for order: " + event.getOrderId());
        } catch (Exception e) {
            System.err.println("Failed to process event: " + e.getMessage());
        }
    }
}
