package com.ecommerce.notification_service.model;

import lombok.Data;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
public class EventEnvelope {
    private UUID eventId;
    private String eventType;
    private Instant occurredAt;
    private String orderId;
    private String userId;
    private String correlationId;
    private Map<String, Object> payload;
}

