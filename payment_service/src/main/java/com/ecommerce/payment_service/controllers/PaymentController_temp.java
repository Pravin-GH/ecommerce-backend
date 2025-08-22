package com.ecommerce.payment_service.controllers;

import com.ecommerce.payment_service.dtos.InitiatePaymentReqDto;
import com.ecommerce.payment_service.dtos.InitiatePaymentResDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.ecommerce.payment_service.services.PaymentService;
import com.stripe.exception.StripeException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController_temp {
/*

    PaymentService paymentService;

    @Autowired
    public PaymentController_temp(PaymentService paymentService) {
        this.paymentService = paymentService;
    }


    */
/**
     * Initiates a payment process for an order.
     * Flow:
     * 1. Validates the order details
     * 2. Creates a payment record in PENDING status
     * 3. Generates a payment link from the payment gateway
     * 4. Returns the link for redirection
     *//*


    @PostMapping("/initiate")
    public InitiatePaymentResDto initiatePayment(@RequestBody InitiatePaymentReqDto initiatePaymentReq) throws StripeException {
        return paymentService.initiatePayment(initiatePaymentReq.getOrderId(), initiatePaymentReq.getPhone());
    }

    @GetMapping("/callback")
    public PaymentStatus handlePaymentCallback(@RequestParam("payment_id") String paymentId) {
        return paymentService.handlePaymentCallback(paymentId);
    }

    */
/**
     * Handles the callback from payment gateway after payment attempt.
     * This is the endpoint where payment gateway redirects after payment.
     * Flow:
     * 1. Validates the payment ID
     * 2. Verifies payment status with payment gateway
     * 3. Updates payment and order status
     * 4. Returns appropriate status to frontend
     *//*

    @GetMapping("/callback")
    public ResponseEntity<PaymentStatusDto> handleCallback(
            @RequestParam("payment_id") String paymentId,
            @RequestParam("order_id") String orderId) {
        // Implementation will be added
        return null;
    }

    */
/**
     * Webhook endpoint for payment gateway to send async payment updates.
     * More reliable than relying on frontend callbacks.
     * Flow:
     * 1. Verifies webhook signature
     * 2. Processes the event (payment success/failure)
     * 3. Updates payment and order status
     *//*

    @PostMapping("/webhook")
    public ResponseEntity<Void> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature) {
        // Implementation will be added
        return null;
    }

*/
}
