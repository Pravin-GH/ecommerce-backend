package com.ecommerce.payment_service.services;

import com.ecommerce.payment_service.dtos.InitiatePaymentResDto;
import com.ecommerce.payment_service.dtos.PaymentDetailsDto;
import com.ecommerce.payment_service.dtos.PaymentOrderDetailsReqDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.stripe.exception.StripeException;

public interface PaymentService {

    InitiatePaymentResDto initiatePayment(Long orderId, String phone, PaymentOrderDetailsReqDto paymentOrderDetailsReqDto) throws StripeException;

    PaymentStatusDto handlePaymentCallback(String paymentId) throws StripeException;
    Boolean checkPaymentStatus(Long paymentId) throws StripeException;
    Boolean processRefund(Long paymentId, Double amount) throws StripeException;

    PaymentDetailsDto getPaymentDetails(Long paymentId) throws StripeException;

    void handleWebhookEvent(String payload, String signature) throws StripeException;


}
