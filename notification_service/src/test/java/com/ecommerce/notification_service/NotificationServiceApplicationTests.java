package com.ecommerce.notification_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.ecommerce.notification_service.provider.EmailProvider;


@SpringBootTest
class NotificationServiceApplicationTests {

    @Autowired
    private EmailProvider emailProvider;

    @Test
    void contextLoads() {
    }

    @Test
    void sendTestEmail() {
        emailProvider.send("pravinmundada7@gmail.com", "Test Email", "Hi, Test email for ecomm site");
    }

}
