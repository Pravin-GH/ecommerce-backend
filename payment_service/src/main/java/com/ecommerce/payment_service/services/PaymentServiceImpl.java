package com.ecommerce.payment_service.services;

import com.ecommerce.payment_service.dtos.*;
import com.ecommerce.payment_service.payment_gateway.PaymentGateway;
import com.ecommerce.payment_service.repositories.PaymentDetailsRepository;
import com.ecommerce.payment_service.models.PaymentDetails;
import com.ecommerce.payment_service.models.PaymentStatus;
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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {
    private final PaymentGateway paymentGateway;
    private final PaymentDetailsRepository paymentDetailsRepository;

    @Value("${stripe.webhook-secret:}")
    private String stripeWebhookSecret;

    @Autowired
    public PaymentServiceImpl(PaymentGateway paymentGateway, PaymentDetailsRepository paymentDetailsRepository) {
        this.paymentGateway = paymentGateway;
        this.paymentDetailsRepository = paymentDetailsRepository;
    }

    @Override
    public InitiatePaymentResDto initiatePayment(Long orderId, String phone, PaymentOrderDetailsReqDto paymentOrderDetailsReqDto) throws StripeException {
        InitiatePaymentResDto resDto = new InitiatePaymentResDto();
        String paymentLink = paymentGateway.initiatePayment(orderId, phone, paymentOrderDetailsReqDto);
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
        return paymentGateway.processRefund(refundReqDto);
    }

    @Override
    public PaymentDetailsDto getPaymentDetails(Long paymentId) throws StripeException {
        return null;
    }

    @Override
    @Transactional
    public void handleWebhookEvent(String payload, String signature) throws StripeException {
        Event event;
        try {
            if (stripeWebhookSecret != null && !stripeWebhookSecret.isBlank()) {
                event = Webhook.constructEvent(payload, signature, stripeWebhookSecret);
            } else {
                log.warn("Stripe webhook secret not configured; skipping signature verification.");
                event = Event.GSON.fromJson(payload, Event.class);
            }
        } catch (SignatureVerificationException e) {
            log.error("Invalid Stripe webhook signature: {}", e.getMessage());
            throw e;
        }

        String type = event.getType();
        log.info("Received Stripe event: {}", type);

        EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
        if (deserializer.getObject().isEmpty()) {
            log.warn("Stripe event had no data object; type={}", type);
            return;
        }

        Object obj = deserializer.getObject().get();
        switch (type) {
            case "checkout.session.completed" -> handleCheckoutSessionCompleted((Session) obj);
            case "payment_intent.succeeded" -> handlePaymentIntentUpdate((PaymentIntent) obj, PaymentStatus.CAPTURED);
            case "payment_intent.payment_failed" -> handlePaymentIntentUpdate((PaymentIntent) obj, PaymentStatus.FAILED);
            default -> log.debug("Unhandled Stripe event type: {}", type);
        }
    }

    private void handleCheckoutSessionCompleted(Session session) {
        try {
            String paymentIntentId = session.getPaymentIntent();
            String sessionId = session.getId();
            Map<String, String> md = session.getMetadata();
            Long orderId = null;
            if (md != null && md.get("orderId") != null) {
                try { orderId = Long.parseLong(md.get("orderId")); } catch (NumberFormatException ignored) {}
            }
            final Long orderIdRef = orderId;

            String transactionId = paymentIntentId != null ? paymentIntentId : sessionId;
            if (transactionId == null) {
                log.warn("checkout.session.completed missing transaction id");
                return;
            }

            Optional<PaymentDetails> byTxn = paymentDetailsRepository.findByTransactionId(transactionId);
            PaymentDetails details = byTxn.orElseGet(() -> orderIdRef != null ?
                    paymentDetailsRepository.findByOrderId(orderIdRef).orElseGet(PaymentDetails::new) : new PaymentDetails());

            boolean isNew = (details.getId() == null);

            // If this would be a brand new row and we still don't know orderId, skip to avoid DB not-null violation
            if (isNew && orderIdRef == null) {
                log.warn("Skipping persist for session event: missing orderId metadata; will rely on later events. txn={}", transactionId);
                return;
            }

            if (orderIdRef != null) details.setOrderId(orderIdRef);
            details.setTransactionId(transactionId);
            if (details.getPaymentId() == null) {
                details.setPaymentId((long) Math.abs(transactionId.hashCode()));
            }
            if (session.getAmountTotal() != null) {
                details.setAmount(session.getAmountTotal() / 100.0d);
            }
            details.setCurrency(session.getCurrency());
            details.setPaymentGateway("STRIPE");
            if (details.getPaymentMethod() == null) {
                details.setPaymentMethod("STRIPE_LINK");
            }
            details.setPaymentStatus(PaymentStatus.CAPTURED);
            details.setProcessedAt(LocalDateTime.now());
            if (details.getPaymentRequestDate() == null) {
                details.setPaymentRequestDate(LocalDateTime.now());
            }
            details.setUpdatedAt(LocalDateTime.now());
            paymentDetailsRepository.save(details);

            log.info("Upserted PaymentDetails from session: orderId={}, txn={}, status={}", details.getOrderId(), transactionId, details.getPaymentStatus());
        } catch (Exception e) {
            log.error("Failed to handle checkout.session.completed: {}", e.getMessage(), e);
        }
    }

    private void handlePaymentIntentUpdate(PaymentIntent pi, PaymentStatus status) {
        try {
            String paymentIntentId = pi.getId();
            Map<String, String> md = pi.getMetadata();
            Long orderId = null;
            if (md != null && md.get("orderId") != null) {
                try { orderId = Long.parseLong(md.get("orderId")); } catch (NumberFormatException ignored) {}
            }
            final Long orderIdRef = orderId;

            Optional<PaymentDetails> byTxn = paymentDetailsRepository.findByTransactionId(paymentIntentId);
            PaymentDetails details = byTxn.orElseGet(() -> orderIdRef != null ?
                    paymentDetailsRepository.findByOrderId(orderIdRef).orElseGet(PaymentDetails::new) : new PaymentDetails());

            boolean isNew = (details.getId() == null);
            if (isNew && orderIdRef == null) {
                // Avoid inserting an incomplete row (orderId is @NotNull in schema). Let session.completed fill later.
                log.warn("Skipping persist for PI event: missing orderId metadata; txn={}", paymentIntentId);
                return;
            }

            if (orderIdRef != null) details.setOrderId(orderIdRef);
            details.setTransactionId(paymentIntentId);
            if (details.getPaymentId() == null) {
                details.setPaymentId((long) Math.abs(paymentIntentId.hashCode()));
            }
            if (pi.getAmount() != null) {
                details.setAmount(pi.getAmount() / 100.0d);
            }
            details.setCurrency(pi.getCurrency());
            details.setPaymentGateway("STRIPE");
            if (details.getPaymentMethod() == null) {
                details.setPaymentMethod("STRIPE");
            }
            details.setPaymentStatus(status);
            details.setProcessedAt(LocalDateTime.now());
            if (details.getPaymentRequestDate() == null) {
                details.setPaymentRequestDate(LocalDateTime.now());
            }
            details.setUpdatedAt(LocalDateTime.now());
            paymentDetailsRepository.save(details);

            log.info("Upserted PaymentDetails from PI: orderId={}, txn={}, status={}", details.getOrderId(), paymentIntentId, details.getPaymentStatus());
        } catch (Exception e) {
            log.error("Failed to handle payment_intent update: {}", e.getMessage(), e);
        }
    }
}
