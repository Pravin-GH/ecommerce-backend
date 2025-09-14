package com.ecommerce.notification_service.provider;

public interface SmsProvider {
    void send(String to, String message);
}

