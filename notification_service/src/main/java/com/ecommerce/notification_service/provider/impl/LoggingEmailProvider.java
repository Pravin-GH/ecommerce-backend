package com.ecommerce.notification_service.provider.impl;

import com.ecommerce.notification_service.provider.EmailProvider;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LoggingEmailProvider implements EmailProvider {
    @Override
    public void send(String to, String subject, String body) {
        log.info("[EMAIL] to={}, subject={}, body={}", to, subject, body);
    }
}
