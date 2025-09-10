package com.ecommerce.payment_service.config;

import com.ecommerce.payment_service.payment_gateway.PaymentGateway;
import com.ecommerce.payment_service.payment_gateway.StripeAdapter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//@Configuration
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
}
