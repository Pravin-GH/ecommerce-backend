package com.ecommerce.payment_service.payment_gateway;

import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.stripe.exception.StripeException;
public interface PaymentGateway {
    String initiatePayment(Long orderId, String phone) throws StripeException;
    PaymentStatusDto verifyAndProcessPayment(String paymentId) throws StripeException;

}
