package com.ecommerce.notification_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import com.ecommerce.notification_service.provider.EmailProvider;

@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }

/*
    @Bean
    public CommandLineRunner testEmailSender(@Autowired @Qualifier("smtpEmailProvider") EmailProvider emailProvider) {
        return args -> {
            try {
                emailProvider.send("", "Test Email", "Hi, Test email for ecomm site");
                System.out.println("Test email sent to .......");
            } catch (Exception e) {
                System.err.println("Failed to send test email: " + e.getMessage());
            }
        };
    }
*/

}
