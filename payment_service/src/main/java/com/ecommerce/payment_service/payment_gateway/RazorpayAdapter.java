package com.ecommerce.payment_service.payment_gateway;

import com.ecommerce.payment_service.dtos.PaymentOrderDetailsReqDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.stripe.exception.StripeException;

public class RazorpayAdapter implements PaymentGateway {

    @Override
    public String initiatePayment(Long orderId, String phone, PaymentOrderDetailsReqDto paymentOrderDetailsReqDto) throws StripeException {
        return "";
    }

    @Override
    public PaymentStatusDto verifyAndProcessPayment(String paymentId) throws StripeException {
        return null;
    }
}
