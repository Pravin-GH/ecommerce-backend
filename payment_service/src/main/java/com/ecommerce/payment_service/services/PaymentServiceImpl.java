package com.ecommerce.payment_service.services;

import com.ecommerce.payment_service.dtos.*;
import com.ecommerce.payment_service.payment_gateway.PaymentGateway;
import com.ecommerce.payment_service.repositories.PaymentDetailsRepository;
import com.ecommerce.payment_service.models.PaymentDetails;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {
    PaymentGateway paymentGateway;
    PaymentDetailsRepository paymentDetailsRepository;

    @Value("${stripe.webhook-secret:}")
    private String stripeWebhookSecret;

    @Autowired
    public PaymentServiceImpl(PaymentGateway paymentGateway, PaymentDetailsRepository paymentDetailsRepository) {
        this.paymentGateway = paymentGateway;
        this.paymentDetailsRepository = paymentDetailsRepository;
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
    public RefundResDto processRefund(RefundReqDto refundReqDto) throws StripeException {
        // Delegate to the configured payment gateway (Stripe)
        return paymentGateway.processRefund(refundReqDto);
    }

    @Override
    public PaymentDetailsDto getPaymentDetails(Long paymentId) throws StripeException {
        return null;
    }

    @Override
    public void handleWebhookEvent(String payload, String signature) throws StripeException {
        // Verify signature if secret is configured
        Event event;
        try {
            if (stripeWebhookSecret != null && !stripeWebhookSecret.isBlank()) {
                event = Webhook.constructEvent(payload, signature, stripeWebhookSecret);
            } else {
                // In dev, accept payload without signature (not recommended for prod)
                log.warn("Stripe webhook secret not configured; skipping signature verification.");
                event = Event.GSON.fromJson(payload, Event.class);
            }
        } catch (SignatureVerificationException e) {
            log.error("Invalid Stripe webhook signature: {}", e.getMessage());
            throw e;
        }

        String type = event.getType();
        log.info("Received Stripe event: {}", type);

        // Safely deserialize the event object
        EventDataObjectDeserializer dataObjectDeserializer = event.getDataObjectDeserializer();
        if (dataObjectDeserializer.getObject().isEmpty()) {
            log.warn("Stripe event had no data object; type={}", type);
            return;
        }

        Object stripeObject = dataObjectDeserializer.getObject().get();

        switch (type) {
            case "checkout.session.completed": {
                Session session = (Session) stripeObject;
                String paymentIntentId = session.getPaymentIntent();
                String sessionId = session.getId();
                log.info("Checkout session completed. sessionId={}, paymentIntentId={}", sessionId, paymentIntentId);
                // TODO: Update your PaymentDetails by matching order metadata if you set it when creating the link/session
                break;
            }
            case "payment_intent.succeeded": {
                PaymentIntent pi = (PaymentIntent) stripeObject;
                log.info("Payment intent succeeded: {} amount={} {}", pi.getId(), pi.getAmount(), pi.getCurrency());
                // TODO: Locate PaymentDetails by your own correlation (e.g., orderId in metadata) and mark as CAPTURED/SETTLED
                break;
            }
            case "payment_intent.payment_failed": {
                PaymentIntent pi = (PaymentIntent) stripeObject;
                log.warn("Payment intent failed: {} reason={} ", pi.getId(), pi.getLastPaymentError());
                // TODO: Update PaymentDetails -> FAILED
                break;
            }
            default: {
                log.debug("Unhandled Stripe event type: {}", type);
            }
        }
    }
}
