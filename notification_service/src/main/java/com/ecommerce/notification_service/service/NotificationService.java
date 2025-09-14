package com.ecommerce.notification_service.service;

import com.ecommerce.notification_service.model.EventEnvelope;
import com.ecommerce.notification_service.model.OrderEvent;
import com.ecommerce.notification_service.provider.EmailProvider;
import com.ecommerce.notification_service.provider.SmsProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
public class NotificationService {

    private final EmailProvider emailProvider;
    private final SmsProvider smsProvider;

    public NotificationService(@Qualifier("smtpEmailProvider") EmailProvider emailProvider, SmsProvider smsProvider) {
        this.emailProvider = emailProvider;
        this.smsProvider = smsProvider;
    }

    public void handle(EventEnvelope event) {
        String eventType = event.getEventType();
        Map<String, Object> payload = event.getPayload();
        String email = payload != null ? (String) payload.getOrDefault("email", "") : "";
        String phone = payload != null ? (String) payload.getOrDefault("phone", "") : "";
        String firstName = payload != null ? (String) payload.getOrDefault("firstName", "Customer") : "Customer";
        String[] cc = parseCc(payload != null ? payload.get("cc") : null);

        if (eventType == null) {
            log.warn("Event Type missing for event {}", event.getEventId());
            return;
        }

        switch (eventType.toUpperCase(Locale.ROOT)) {
            case "ORDER_PLACED" -> {
                sendEmail(email, "We got your order " + event.getOrderId(),
                        "Hi " + firstName + ",\nYour order " + event.getOrderId() + " is received.", cc);
                sendSms(phone, "Order " + event.getOrderId() + " received.");
            }
            case "ORDER_CONFIRMED" -> sendEmail(email, "Order confirmed " + event.getOrderId(),
                    "Hi " + firstName + ",\nYour order is confirmed.", cc);
            case "ORDER_SHIPPED" -> {
                String tracking = payload != null ? String.valueOf(payload.getOrDefault("trackingNumber", "")) : "";
                String carrier = payload != null ? String.valueOf(payload.getOrDefault("carrier", "")) : "";
                sendEmail(email, "Order shipped " + event.getOrderId(),
                        "Hi " + firstName + ",\nYour order has shipped. Tracking: " + tracking + " (" + carrier + ")", cc);
                sendSms(phone, "Shipped: " + event.getOrderId() + ", TRK: " + tracking);
            }
            case "OUT_FOR_DELIVERY" -> sendSms(phone, "Out for delivery: " + event.getOrderId());
            case "DELIVERED" -> sendEmail(email, "Delivered " + event.getOrderId(),
                    "Hi " + firstName + ",\nYour package was delivered.", cc);
            case "DELIVERY_FAILED" -> {
                sendEmail(email, "Delivery failed " + event.getOrderId(),
                        "Hi " + firstName + ",\nWe couldn't deliver your package. We'll retry or contact support.", cc);
                sendSms(phone, "Delivery failed for " + event.getOrderId());
            }
            case "CANCELLED" -> sendEmail(email, "Order cancelled " + event.getOrderId(),
                    "Hi " + firstName + ",\nYour order was cancelled.", cc);
            case "REFUNDED" -> sendEmail(email, "Refund processed " + event.getOrderId(),
                    "Hi " + firstName + ",\nYour refund was processed.", cc);
            default -> log.info("No notification mapping for eventType={}, orderId={}", eventType, event.getOrderId());
        }
    }

    // For type-safe handling of OrderEvent
    public void handleOrderEvent(OrderEvent event) {
        if (event == null || event.getEventType() == null) {
            log.warn("OrderEvent or eventType is null");
            return;
        }
        // Use the new fields for email sending
        String to = event.getToEmail();
        List<String> ccList = event.getCcEmails();
        String subject = event.getSubject();
        String body = event.getBody();
        String[] cc = ccList != null ? ccList.toArray(new String[0]) : new String[0];
        if (to == null || to.isBlank() || subject == null || subject.isBlank() || body == null || body.isBlank()) {
            log.warn("Missing required email fields in OrderEvent: to={}, subject={}, body={}", to, subject, body);
            return;
        }
        sendEmail(to, subject, body, cc);
    }

    private void sendEmail(String to, String subject, String body, String... cc) {
        if (to == null || to.isBlank()) return;
        emailProvider.send(to, subject, body, cc);
    }

    private void sendSms(String to, String message) {
        if (to == null || to.isBlank()) return;
        smsProvider.send(to, message);
    }

    private String[] parseCc(Object ccObj) {
        if (ccObj == null) return new String[0];
        List<String> out = new ArrayList<>();
        if (ccObj instanceof String str) {
            for (String part : str.split("[;,]")) {
                String email = (part == null) ? "" : part.trim();
                if (!email.isEmpty()) out.add(email);
            }
        } else if (ccObj instanceof Collection<?> col) {
            for (Object o : col) {
                if (o == null) continue;
                String email = o.toString().trim();
                if (!email.isEmpty()) out.add(email);
            }
        } else {
            String email = ccObj.toString().trim();
            if (!email.isEmpty()) out.add(email);
        }
        return out.toArray(new String[0]);
    }
}
