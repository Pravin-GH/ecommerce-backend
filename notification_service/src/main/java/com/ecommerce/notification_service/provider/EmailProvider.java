package com.ecommerce.notification_service.provider;

import org.springframework.stereotype.Component;

public interface EmailProvider {
    void send(String to, String subject, String body);

    default void send(String to, String subject, String body, String... cc) {
        send(to, subject, body);
    }
}
