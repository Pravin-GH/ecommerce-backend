package com.ecommerce.order_service.events;

import com.ecommerce.order_service.model.OrderEvent;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

//import javax.annotation.PostConstruct;

@Component
public class OrderEventPublisher {
    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    public void publishOrderEvent(OrderEvent event) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            kafkaTemplate.send("order.events", eventJson);
        } catch (Exception e) {
            System.out.println("Failed to publish event: " + e.getMessage());
        }
    }

/*
    @PostConstruct
    public void sendStartupTestEvent() {
        try {
            OrderEvent testEvent = new OrderEvent();
            testEvent.setEventType(null); // or set a specific type if you want
            testEvent.setOrderId("startup-test");
            testEvent.setUserId("system");
            kafkaTemplate.send("order.events", objectMapper.writeValueAsString(testEvent));
            System.out.println("[OrderEventPublisher] Sent startup test event to Kafka.");
        } catch (Exception e) {
            System.out.println("[OrderEventPublisher] Failed to send startup test event: " + e.getMessage());
        }
    }
*/
}
