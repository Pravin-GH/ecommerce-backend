package com.ecommerce.payment_service.controllers;

import com.ecommerce.payment_service.dtos.InitiatePaymentReqDto;
import com.ecommerce.payment_service.dtos.InitiatePaymentResDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.ecommerce.payment_service.dtos.RefundReqDto;
import com.ecommerce.payment_service.dtos.RefundResDto;
import com.ecommerce.payment_service.services.PaymentService;
import com.stripe.exception.StripeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Slf4j
@RestController
@RequestMapping("/payment")
public class PaymentController {

    PaymentService paymentService;
//    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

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
    public ResponseEntity<Void> handleStripeWebhook(@RequestBody String payload,
                                    @RequestHeader(name = "Stripe-Signature", required = false) String signatureHeader) throws StripeException {
        try {
            paymentService.handleWebhookEvent(payload, signatureHeader);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            // Log the error and return 500 so Stripe will retry
            log.error("Stripe webhook processing failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
