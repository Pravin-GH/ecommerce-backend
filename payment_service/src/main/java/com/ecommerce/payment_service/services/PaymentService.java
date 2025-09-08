package com.ecommerce.payment_service.services;

import com.ecommerce.payment_service.dtos.*;
import com.stripe.exception.StripeException;

public interface PaymentService {

    InitiatePaymentResDto initiatePayment(Long orderId, String phone, PaymentOrderDetailsReqDto paymentOrderDetailsReqDto) throws StripeException;

    PaymentStatusDto handlePaymentCallback(String paymentId) throws StripeException;
    Boolean checkPaymentStatus(Long paymentId) throws StripeException;
    RefundResDto processRefund(RefundReqDto refundReqDto) throws StripeException;

    PaymentDetailsDto getPaymentDetails(Long paymentId) throws StripeException;

    void handleWebhookEvent(String payload, String signature) throws StripeException;


}
