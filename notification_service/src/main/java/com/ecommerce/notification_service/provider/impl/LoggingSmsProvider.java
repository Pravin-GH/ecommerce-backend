package com.ecommerce.notification_service.provider.impl;

import com.ecommerce.notification_service.provider.SmsProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LoggingSmsProvider implements SmsProvider {
    @Override
    public void send(String to, String message) {
        log.info("[SMS] to={}, message={}", to, message);
    }
}

