package com.ecommerce.notification_service.provider;

public interface EmailProvider {
    void send(String to, String subject, String body);

    default void send(String to, String subject, String body, String... cc) {
        send(to, subject, body);
    }
}
