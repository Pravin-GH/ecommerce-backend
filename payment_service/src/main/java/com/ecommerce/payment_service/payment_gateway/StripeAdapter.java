package com.ecommerce.payment_service.payment_gateway;

import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentLink;
import com.stripe.model.Price;
import com.stripe.param.PaymentLinkCreateParams;
import com.stripe.param.PriceCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class StripeAdapter implements PaymentGateway {
    @Value("${stripe.apikey}")
    private String apiKey;

    @PostConstruct
    public void init() {
        if (this.apiKey == null || this.apiKey.isBlank()) {
            throw new IllegalStateException("Stripe API key is not configured. Please set 'stripe.apikey' in application.properties");
        }
        Stripe.apiKey = this.apiKey;
    }


    @Override
    public String initiatePayment(Long orderId, String phone) throws StripeException {

// Set your secret key. Remember to switch to your live secret key in production.
// See your keys here: https://dashboard.stripe.com/apikeys

        Stripe.apiKey = this.apiKey;

        PriceCreateParams params =
                PriceCreateParams.builder()
                        .setCurrency("inr")//"usd")
                        .setUnitAmount(1000L)
                        .setProduct("{{PRODUCT_ID}}")
                        .build();

        Price price = Price.create(params);

        // Create line items
        PaymentLinkCreateParams.LineItem lineItem = PaymentLinkCreateParams.LineItem.builder()
                .setPrice("price_1234") // Replace with your actual Price ID
                .setQuantity(1L)
                .build();

        // Create payment link
        PaymentLinkCreateParams linkParams = PaymentLinkCreateParams.builder()
                .addLineItem(lineItem)
                .build();

        PaymentLink paymentLink = PaymentLink.create(linkParams);

        // Print the payment link URL


        return paymentLink.getUrl();
    }

    @Override
    public PaymentStatusDto verifyAndProcessPayment(String paymentId) throws StripeException {
        return null;
    }


}
