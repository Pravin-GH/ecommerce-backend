package com.ecommerce.payment_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class PaymentConfig {

    public static final String ORDER_SERVICE_URL = "http://order-service/orders";

    @Value("${stripe.apikey:}")
    private String stripeApiKey;

/*
    @Bean
    public PaymentGateway paymentGateway() {
        return new StripeAdapter(stripeApiKey);
    }
*/

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
