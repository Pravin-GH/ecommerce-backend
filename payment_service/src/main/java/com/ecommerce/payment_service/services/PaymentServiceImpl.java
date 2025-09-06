package com.ecommerce.payment_service.services;

import com.ecommerce.payment_service.dtos.InitiatePaymentResDto;
import com.ecommerce.payment_service.dtos.PaymentDetailsDto;
import com.ecommerce.payment_service.dtos.PaymentOrderDetailsReqDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.ecommerce.payment_service.payment_gateway.PaymentGateway;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {
    PaymentGateway paymentGateway;

    @Autowired
    public PaymentServiceImpl(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    public InitiatePaymentResDto initiatePayment(Long OrderId, String phone, PaymentOrderDetailsReqDto paymentOrderDetailsReqDto) throws StripeException {

        InitiatePaymentResDto resDto = new InitiatePaymentResDto();
        String paymentLink = paymentGateway.initiatePayment(OrderId, phone, paymentOrderDetailsReqDto);

        resDto.setPaymentLink(paymentLink);
        return resDto;
    }

    @Override
    public PaymentStatusDto handlePaymentCallback(String paymentId) throws StripeException {
        return null;
    }

    @Override
    public Boolean checkPaymentStatus(Long paymentId) throws StripeException {
        return null;
    }

    @Override
    public Boolean processRefund(Long paymentId, Double amount) throws StripeException {
        return null;
    }

    @Override
    public PaymentDetailsDto getPaymentDetails(Long paymentId) throws StripeException {
        return null;
    }

    @Override
    public void handleWebhookEvent(String payload, String signature) throws StripeException {

    }
}
