package com.ecommerce.payment_service.services;

import com.ecommerce.payment_service.dtos.*;
import com.ecommerce.payment_service.models.RefundDetails;
import com.ecommerce.payment_service.payment_gateway.PaymentGateway;
import com.ecommerce.payment_service.repositories.PaymentDetailsRepository;
import com.ecommerce.payment_service.models.PaymentDetails;
import com.ecommerce.payment_service.models.PaymentStatus;
import com.ecommerce.payment_service.config.PaymentConfig;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {
    private final PaymentGateway paymentGateway;
    private final PaymentDetailsRepository paymentDetailsRepository;
    private final RestTemplate restTemplate;

    @Value("${stripe.webhook-secret:}")
    private String stripeWebhookSecret;

    @Value("${order.service.url:}")
    private String orderServiceUrlProp;

    @Autowired
    public PaymentServiceImpl(PaymentGateway paymentGateway, PaymentDetailsRepository paymentDetailsRepository, RestTemplate restTemplate) {
        this.paymentGateway = paymentGateway;
        this.paymentDetailsRepository = paymentDetailsRepository;
        this.restTemplate = restTemplate;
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
            case "checkout.session.completed" -> handleCheckoutSessionCompleted((Session) obj, event.getId());
            case "payment_intent.succeeded" -> handlePaymentIntentUpdate((PaymentIntent) obj, PaymentStatus.CAPTURED, event.getId());
            case "payment_intent.payment_failed" -> handlePaymentIntentUpdate((PaymentIntent) obj, PaymentStatus.FAILED, event.getId());
            case "charge.succeeded" -> handleChargeSucceeded((Charge) obj, event.getId());
            case "refund.created" -> handleRefundCreated((com.stripe.model.Refund) obj, event.getId());
            case "charge.refunded" -> handleChargeRefunded((com.stripe.model.Charge) obj, event.getId());
            default -> log.debug("Unhandled Stripe event type: {}", type);
        }
    }

    private void handleCheckoutSessionCompleted(Session session, String eventId) {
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
                log.warn("Skipping persist for session event: missing orderId metadata; txn={}", transactionId);
                return;
            }

            if (orderIdRef != null) details.setOrderId(orderIdRef);
            details.setTransactionId(transactionId);
            details.setCheckoutSessionId(sessionId);
            if (paymentIntentId != null) details.setPaymentIntentId(paymentIntentId);
            details.setCustomerId(session.getCustomer());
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
            details.setWebhookLastEventId(eventId);
            details.setWebhookLastSeenAt(LocalDateTime.now());

            // Enrich with latest charge details (receipt/card/fees) if PI known
            try {
                if (paymentIntentId != null) {
                    PaymentIntent piFull = PaymentIntent.retrieve(paymentIntentId);
                    String latestChargeId = piFull.getLatestCharge();
                    if (latestChargeId != null) {
                        Charge ch = Charge.retrieve(latestChargeId);
                        details.setChargeId(ch.getId());
                        details.setReceiptUrl(ch.getReceiptUrl());
                        details.setBalanceTransactionId(ch.getBalanceTransaction());
                        try {
                            Charge.PaymentMethodDetails pmd = ch.getPaymentMethodDetails();
                            if (pmd != null && pmd.getCard() != null) {
                                details.setCardBrand(pmd.getCard().getBrand());
                                details.setCardLast4(pmd.getCard().getLast4());
                            }
                        } catch (Exception ignored) {}
                        try {
                            if (ch.getBalanceTransaction() != null) {
                                BalanceTransaction bt = BalanceTransaction.retrieve(ch.getBalanceTransaction());
                                if (bt.getFee() != null) details.setFeeAmount(BigDecimal.valueOf(bt.getFee() / 100.0d));
                                details.setFeeCurrency(bt.getCurrency());
                                if (bt.getNet() != null) details.setNetAmount(BigDecimal.valueOf(bt.getNet() / 100.0d));
                                details.setNetCurrency(bt.getCurrency());
                            }
                        } catch (Exception ignored) {}
                    }
                }
            } catch (Exception enrichEx) {
                log.warn("Could not enrich session with charge details: {}", enrichEx.getMessage());
            }

            details.setUpdatedAt(LocalDateTime.now());
            paymentDetailsRepository.save(details);
            // Do not push from session; charge.succeeded will push with receipt and final amounts
            log.info("Not pushing to order-service for order {} on session event; will push on charge.succeeded", details.getOrderId());
            // Push only when we have a receipt (prevents duplicate pushes from PI/Session events)
            if (details.getReceiptUrl() != null && !details.getReceiptUrl().isBlank()) {
                pushToOrderService(details);
            } else {
                log.info("Skipping order-service push for order {} (no receipt yet)", details.getOrderId());
            }

            log.info("Upserted PaymentDetails from session: orderId={}, txn={}, status={}", details.getOrderId(), transactionId, details.getPaymentStatus());
        } catch (Exception e) {
            log.error("Failed to handle checkout.session.completed: {}", e.getMessage(), e);
        }
    }

    private void handlePaymentIntentUpdate(PaymentIntent pi, PaymentStatus status, String eventId) {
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
            details.setPaymentIntentId(paymentIntentId);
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
            details.setWebhookLastEventId(eventId);
            details.setWebhookLastSeenAt(LocalDateTime.now());

            // Enrich with latest charge details
            try {
                String latestChargeId = pi.getLatestCharge();
                if (latestChargeId != null) {
                    Charge ch = Charge.retrieve(latestChargeId);
                    details.setChargeId(ch.getId());
                    details.setReceiptUrl(ch.getReceiptUrl());
                    details.setBalanceTransactionId(ch.getBalanceTransaction());
                    try {
                        Charge.PaymentMethodDetails pmd = ch.getPaymentMethodDetails();
                        if (pmd != null && pmd.getCard() != null) {
                            details.setCardBrand(pmd.getCard().getBrand());
                            details.setCardLast4(pmd.getCard().getLast4());
                        }
                    } catch (Exception ignored) {}
                    try {
                        if (ch.getBalanceTransaction() != null) {
                            BalanceTransaction bt = BalanceTransaction.retrieve(ch.getBalanceTransaction());
                            if (bt.getFee() != null) details.setFeeAmount(BigDecimal.valueOf(bt.getFee() / 100.0d));
                            details.setFeeCurrency(bt.getCurrency());
                            if (bt.getNet() != null) details.setNetAmount(BigDecimal.valueOf(bt.getNet() / 100.0d));
                            details.setNetCurrency(bt.getCurrency());
                        }
                    } catch (Exception ignored) {}
                }
            } catch (Exception enrichEx) {
                log.warn("Could not enrich PI with charge details: {}", enrichEx.getMessage());
            }

            details.setUpdatedAt(LocalDateTime.now());
            paymentDetailsRepository.save(details);
            // Do not push from PI; charge.succeeded will push with receipt and final amounts
            log.info("Not pushing to order-service for order {} on PI event; will push on charge.succeeded", details.getOrderId());
        } catch (Exception e) {
            log.error("Failed to handle payment_intent update: {}", e.getMessage(), e);
        }
    }

    private void handleChargeSucceeded(Charge charge, String eventId) {
        try {
            String chargeId = charge.getId();
            String paymentIntentId = charge.getPaymentIntent();
            String balanceTxnId = charge.getBalanceTransaction();
            String customerId = charge.getCustomer();
            String receiptUrl = charge.getReceiptUrl();

            Optional<PaymentDetails> byPi = paymentDetailsRepository.findByTransactionId(paymentIntentId);
            PaymentDetails details = byPi.orElseGet(PaymentDetails::new);

            // If completely new and we lack orderId, try metadata
            Long orderId = null;
            Map<String, String> md = charge.getMetadata();
            if (md != null && md.get("orderId") != null) {
                try { orderId = Long.parseLong(md.get("orderId")); } catch (NumberFormatException ignored) {}
            }
            if (details.getId() == null && orderId != null) {
                details = paymentDetailsRepository.findByOrderId(orderId).orElse(details);
            }
            if (orderId != null && details.getOrderId() == null) {
                details.setOrderId(orderId);
            }

            if (paymentIntentId != null) {
                details.setTransactionId(paymentIntentId);
                details.setPaymentIntentId(paymentIntentId);
            }
            details.setChargeId(chargeId);
            details.setBalanceTransactionId(balanceTxnId);
            details.setCustomerId(customerId);
            details.setReceiptUrl(receiptUrl);

            // Card details (non-PCI)
            try {
                Charge.PaymentMethodDetails pmd = charge.getPaymentMethodDetails();
                if (pmd != null && pmd.getCard() != null) {
                    details.setCardBrand(pmd.getCard().getBrand());
                    details.setCardLast4(pmd.getCard().getLast4());
                }
            } catch (Exception ignored) {}

            // Amount/currency
            if (charge.getAmount() != null) {
                details.setAmount(charge.getAmount() / 100.0d);
            }
            details.setCurrency(charge.getCurrency());

            // Fee/net from balance transaction (optional)
            try {
                if (balanceTxnId != null) {
                    BalanceTransaction bt = BalanceTransaction.retrieve(balanceTxnId);
                    if (bt != null) {
                        if (bt.getFee() != null) details.setFeeAmount(java.math.BigDecimal.valueOf(bt.getFee() / 100.0d));
                        details.setFeeCurrency(bt.getCurrency());
                        if (bt.getNet() != null) details.setNetAmount(java.math.BigDecimal.valueOf(bt.getNet() / 100.0d));
                        details.setNetCurrency(bt.getCurrency());
                    }
                }
            } catch (Exception ignored) {}

            if (details.getPaymentMethod() == null) details.setPaymentMethod("STRIPE");
            details.setPaymentGateway("STRIPE");
            details.setPaymentStatus(PaymentStatus.CAPTURED);
            details.setProcessedAt(LocalDateTime.now());
            if (details.getPaymentRequestDate() == null) details.setPaymentRequestDate(LocalDateTime.now());
            details.setWebhookLastEventId(eventId);
            details.setWebhookLastSeenAt(LocalDateTime.now());
            details.setUpdatedAt(LocalDateTime.now());
            paymentDetailsRepository.save(details);

            // Always push on charge.succeeded (has receiptUrl and final amounts)
            pushToOrderService(details);

            log.info("Upserted PaymentDetails from charge: orderId={}, pi={}, charge={}, status={} ", details.getOrderId(), paymentIntentId, chargeId, details.getPaymentStatus());
        } catch (Exception e) {
            log.error("Failed to handle charge.succeeded: {}", e.getMessage(), e);
        }
    }

    // --- Add refund event handlers ---
    @Autowired
    private com.ecommerce.payment_service.repositories.RefundDetailsRepository refundDetailsRepository;

    private void handleRefundCreated(com.stripe.model.Refund refund, String eventId) {
        try {
            String paymentIntentId = refund.getPaymentIntent();
            String chargeId = refund.getCharge();
            String refundId = refund.getId();
            java.math.BigDecimal refundAmount = java.math.BigDecimal.valueOf(refund.getAmount() / 100.0d);
            String currency = refund.getCurrency();
            String reason = refund.getReason();
            LocalDateTime refundDate = LocalDateTime.ofInstant(refund.getCreated() != null ? java.time.Instant.ofEpochSecond(refund.getCreated()) : java.time.Instant.now(), java.time.ZoneId.systemDefault());

            Optional<PaymentDetails> paymentOpt = paymentDetailsRepository.findByTransactionId(paymentIntentId);
            if (paymentOpt.isEmpty() && chargeId != null) {
                paymentOpt = paymentDetailsRepository.findByChargeId(chargeId);
            }
            if (paymentOpt.isEmpty()) {
                log.warn("No PaymentDetails found for refund event: {}", refundId);
                return;
            }
            PaymentDetails payment = paymentOpt.get();

            // Prevent duplicate refund records
            if (refundDetailsRepository.findByRefundTransactionId(refundId) != null) {
                log.info("Refund {} already recorded.", refundId);
                return;
            }

            RefundDetails refundDetails = new RefundDetails();
            refundDetails.setPaymentDetails(payment);
            refundDetails.setRefundTransactionId(refundId);
            refundDetails.setRefundAmount(refundAmount);
            refundDetails.setRefundDate(refundDate);
            refundDetails.setRefundCurrency(currency);
            refundDetails.setRefundReason(reason);
            refundDetailsRepository.save(refundDetails);

            // Update total refunded amount in PaymentDetails
            java.math.BigDecimal totalRefunded = payment.getRefunds().stream()
                .map(com.ecommerce.payment_service.models.RefundDetails::getRefundAmount)
                .filter(java.util.Objects::nonNull)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            payment.setRefundAmount(totalRefunded);
            payment.setRefundDate(refundDate);
            payment.setRefundTransactionId(refundId);
            payment.setRefundCurrency(currency);
            payment.setUpdatedAt(LocalDateTime.now());
            paymentDetailsRepository.save(payment);
            log.info("Recorded refund {} for payment {} (total refunded: {})", refundId, payment.getTransactionId(), totalRefunded);
            // Notify order service of the refund event
            pushToOrderService(payment);
        } catch (Exception e) {
            log.error("Failed to handle refund.created: {}", e.getMessage(), e);
        }
    }

    private void handleChargeRefunded(com.stripe.model.Charge charge, String eventId) {
        // Optionally, update payment status or log the event
        log.info("Charge {} was refunded (event: {})", charge.getId(), eventId);
    }

    private void pushToOrderService(PaymentDetails details) {
        try {
            if (details == null || details.getOrderId() == null) return;
            Map<String, Object> body = new HashMap<>();
            body.put("orderId", details.getOrderId());
            body.put("paymentId", details.getPaymentId());
            body.put("newPaymentStatus", details.getPaymentStatus() != null ? details.getPaymentStatus().name() : null);
            body.put("providerTransactionId", details.getTransactionId());
            body.put("paymentProvider", "STRIPE");
            body.put("currency", details.getCurrency());
            body.put("amountPaid", details.getAmount() != null ? BigDecimal.valueOf(details.getAmount()) : null);
            body.put("receiptUrl", details.getReceiptUrl());
            body.put("paymentStatusUpdatedAt", LocalDateTime.now());
            body.put("totalRefundedAmount", details.getRefundAmount());

            // Add all individual refunds as a list
            List<Map<String, Object>> refundList = new ArrayList<>();
            if (details.getRefunds() != null) {
                for (com.ecommerce.payment_service.models.RefundDetails refund : details.getRefunds()) {
                    Map<String, Object> refundMap = new HashMap<>();
                    refundMap.put("refundTransactionId", refund.getRefundTransactionId());
                    refundMap.put("refundAmount", refund.getRefundAmount());
                    refundMap.put("refundDate", refund.getRefundDate());
                    refundMap.put("refundCurrency", refund.getRefundCurrency());
                    refundMap.put("refundReason", refund.getRefundReason());
                    refundList.add(refundMap);
                }
            }
            body.put("refunds", refundList);

            String base = (orderServiceUrlProp != null && !orderServiceUrlProp.isBlank()) ? orderServiceUrlProp : PaymentConfig.ORDER_SERVICE_URL;
            String url = base.endsWith("/payment") ? base : (base.endsWith("/") ? base + "payment" : base + "/payment");
            restTemplate.postForLocation(url, body);
            log.info("Pushed payment status to order-service {} for order {} ({} refunds)", url, details.getOrderId(), refundList.size());
        } catch (Exception ex) {
            log.error("Failed to push payment status to order-service for order {}: {}", details != null ? details.getOrderId() : null, ex.getMessage());
        }
    }
}
