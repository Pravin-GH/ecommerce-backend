package com.ecommerce.notification_service.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class TestPublishController {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.order-topic:order.events}")
    private String orderTopic;

    @GetMapping("/test/publish")
    public Map<String, Object> publish(@RequestParam(required = false) String topic,
                                       @RequestParam(defaultValue = "ORDER_PLACED") String type,
                                       @RequestParam(defaultValue = "O-123") String orderId,
                                       @RequestParam(required = false) String cc) throws Exception {
        String t = (topic == null || topic.isBlank()) ? orderTopic : topic;
        Map<String, Object> event = new HashMap<>();
        event.put("eventId", UUID.randomUUID().toString());
        event.put("eventType", type);
        event.put("occurredAt", Instant.now().toString());
        event.put("orderId", orderId);
        event.put("userId", "U-42");
        event.put("correlationId", UUID.randomUUID().toString());
        Map<String, Object> payload = new HashMap<>();
        payload.put("email", "dev@example.com");
        payload.put("phone", "+15550001111");
        payload.put("firstName", "Dev");
        if (cc != null && !cc.isBlank()) {
            payload.put("cc", cc);
        }
        event.put("payload", payload);

        String json = objectMapper.writeValueAsString(event);
        kafkaTemplate.send(t, orderId, json);

        Map<String, Object> resp = new HashMap<>();
        resp.put("topic", t);
        resp.put("key", orderId);
        resp.put("event", event);
        return resp;
    }
}
