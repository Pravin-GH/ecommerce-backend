package com.ecommerce.notification_service.model;

import lombok.Getter;
import lombok.Setter;

import java.util.Map;

@Setter
@Getter
public class OrderEvent {
    private OrderEventType eventType;
    private String orderId;
    private String userId;
    private Map<String, Object> orderDetails;
    private Map<String, Object> paymentDetails;
    private Map<String, Object> refundDetails;
    private Map<String, Object> deliveryDetails;
    private String toEmail;
    private java.util.List<String> ccEmails;
    private String subject;
    private String body;

}
