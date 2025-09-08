package com.ecommerce.payment_service.controllers;

import com.ecommerce.payment_service.dtos.InitiatePaymentReqDto;
import com.ecommerce.payment_service.dtos.InitiatePaymentResDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.ecommerce.payment_service.dtos.RefundReqDto;
import com.ecommerce.payment_service.dtos.RefundResDto;
import com.ecommerce.payment_service.services.PaymentService;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/initiate")
    public InitiatePaymentResDto initiatePayment(@RequestBody InitiatePaymentReqDto initiatePaymentReq) throws StripeException {
        return paymentService.initiatePayment(initiatePaymentReq.getOrderId(), initiatePaymentReq.getPhone(),
                initiatePaymentReq.getPaymentOrderDetailsReqDto());
    }

    @GetMapping("/callback")
    public PaymentStatusDto handlePaymentCallback(@RequestParam("payment_id") String paymentId) throws StripeException {
        return paymentService.handlePaymentCallback(paymentId);
    }

    @PostMapping("/refund")
    public RefundResDto processRefund(@RequestBody RefundReqDto refundReqDto) throws StripeException {
        return paymentService.processRefund(refundReqDto);
    }

    @PostMapping("/stripe/webhook")
    public void handleStripeWebhook(@RequestBody String payload,
                                    @RequestHeader(name = "Stripe-Signature", required = false) String signatureHeader) throws StripeException {
        paymentService.handleWebhookEvent(payload, signatureHeader);
    }
}
