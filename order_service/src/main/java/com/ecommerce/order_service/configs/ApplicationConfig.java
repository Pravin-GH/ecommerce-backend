package com.ecommerce.order_service.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class ApplicationConfig {

    public static final String PAYMENT_SERVICE_URL = "https://localhost:8083/payment/";

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
