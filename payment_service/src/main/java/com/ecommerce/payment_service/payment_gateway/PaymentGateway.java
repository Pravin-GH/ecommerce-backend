package com.ecommerce.payment_service.payment_gateway;

import com.ecommerce.payment_service.dtos.PaymentOrderDetailsReqDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.ecommerce.payment_service.dtos.RefundReqDto;
import com.ecommerce.payment_service.dtos.RefundResDto;
import com.stripe.exception.StripeException;
public interface PaymentGateway {
    String initiatePayment(Long orderId, String phone, PaymentOrderDetailsReqDto paymentOrderDetailsReqDto) throws StripeException;
    PaymentStatusDto verifyAndProcessPayment(String paymentId) throws StripeException;
    RefundResDto processRefund(RefundReqDto refundReqDto) throws StripeException;

}
