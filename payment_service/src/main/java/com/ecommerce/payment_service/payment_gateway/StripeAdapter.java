package com.ecommerce.payment_service.payment_gateway;

import com.ecommerce.payment_service.dtos.PaymentOrderDetailsReqDto;
import com.ecommerce.payment_service.dtos.PaymentStatusDto;
import com.ecommerce.payment_service.dtos.RefundReqDto;
import com.ecommerce.payment_service.dtos.RefundResDto;
import com.ecommerce.payment_service.models.PaymentStatus;
import com.ecommerce.payment_service.repositories.PaymentDetailsRepository;
import com.ecommerce.payment_service.models.PaymentDetails;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.PaymentLink;
import com.stripe.model.Price;
import com.stripe.model.Product;
import com.stripe.model.Refund;
import com.stripe.model.StripeSearchResult;
import com.stripe.model.checkout.Session;
import com.stripe.model.checkout.SessionCollection;
import com.stripe.param.PaymentLinkCreateParams;
import com.stripe.param.PriceCreateParams;
import com.stripe.param.ProductCreateParams;
import com.stripe.param.RefundCreateParams;
import com.stripe.param.PaymentLinkCreateParams.PaymentIntentData;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
public class StripeAdapter implements PaymentGateway {
    @Value("${stripe.apikey}")
    private String apiKey;
    @Value("${stripe.payment-success-redirect-url}")
    private String paymentSuccessRedirectUrl;

    private final PaymentDetailsRepository paymentDetailsRepository;

    @Autowired
    public StripeAdapter(PaymentDetailsRepository paymentDetailsRepository) {
        this.paymentDetailsRepository = paymentDetailsRepository;
    }

    @PostConstruct
    public void init() {
        if (this.apiKey == null || this.apiKey.isBlank()) {
            throw new IllegalStateException("Stripe API key is not configured. Please set 'stripe.apikey' in application.properties");
        }
        Stripe.apiKey = this.apiKey;
    }


    @Override
    public String initiatePayment(Long orderId, String phone, PaymentOrderDetailsReqDto paymentOrderDetailsReqDto) throws StripeException {

        // Set API key for safety
        Stripe.apiKey = this.apiKey;

        ProductCreateParams productParams = ProductCreateParams.builder()
                .setName("Order Id: " + orderId + " OrderNumber: " + paymentOrderDetailsReqDto.getOrderNumber() + " Phone: " + phone)
                .setType(ProductCreateParams.Type.GOOD)
                .build();

        Product product = Product.create(productParams);

        Long amount = paymentOrderDetailsReqDto.getTotal().multiply(new BigDecimal(100)).longValueExact(); // Convert to cents

        PriceCreateParams params =
                PriceCreateParams.builder()
                        .setCurrency(paymentOrderDetailsReqDto.getCurrency())
                        .setUnitAmount(amount) // Amount in cents
                        .setProduct(product.getId())
                        .build();

        Price price = Price.create(params);

        // Create line items
        PaymentLinkCreateParams.LineItem lineItem = PaymentLinkCreateParams.LineItem.builder()
                .setPrice(price.getId())
                .setQuantity(1L)
                .build();

        String paymentSuccessRedirectUrlReq = paymentSuccessRedirectUrl + "/order-confirmation?orderId=" + orderId +
                "&paymentStatus=SUCCESS";

        // Build the after completion redirect configuration
        PaymentLinkCreateParams.AfterCompletion.Redirect redirect =
                PaymentLinkCreateParams.AfterCompletion.Redirect.builder()
                        .setUrl(paymentSuccessRedirectUrlReq)
                        .build();

        PaymentLinkCreateParams.AfterCompletion afterCompletion =
                PaymentLinkCreateParams.AfterCompletion.builder()
                        .setType(PaymentLinkCreateParams.AfterCompletion.Type.REDIRECT)
                        .setRedirect(redirect)
                        .build();

        // Metadata to help correlate webhooks to our order/payment
        Map<String, String> metadata = new HashMap<>();
        metadata.put("orderId", String.valueOf(orderId));
        if (paymentOrderDetailsReqDto.getOrderNumber() != null) metadata.put("orderNumber", paymentOrderDetailsReqDto.getOrderNumber());
        if (paymentOrderDetailsReqDto.getUserId() != null) metadata.put("userId", paymentOrderDetailsReqDto.getUserId());
        if (paymentOrderDetailsReqDto.getEmail() != null) metadata.put("email", paymentOrderDetailsReqDto.getEmail());
        if (phone != null) metadata.put("phone", phone);

        // Ensure the PaymentIntent created by the link receives the same metadata
        PaymentIntentData piData = PaymentIntentData.builder()
                .putAllMetadata(metadata)
                .build();

        // Create payment link
        PaymentLinkCreateParams linkParams = PaymentLinkCreateParams.builder()
                .addLineItem(lineItem)
                .setAfterCompletion(afterCompletion)
                .putAllMetadata(metadata) // keep on link for reference
                .setPaymentIntentData(piData) // critical: PI carries orderId metadata for webhooks
                .build();

        PaymentLink paymentLink = PaymentLink.create(linkParams);

        // Persist a pending payment record so later we can resolve PI/Charge via webhook or session listing
        try {
            String plinkId = paymentLink.getId(); // e.g., plink_...
            Optional<PaymentDetails> existing = paymentDetailsRepository.findByTransactionId(plinkId);
            PaymentDetails details = existing.orElseGet(PaymentDetails::new);
            details.setOrderId(orderId);
            details.setTransactionId(plinkId);
            // Synthesize a stable internal paymentId if new
            if (details.getPaymentId() == null) {
                details.setPaymentId((long) Math.abs(plinkId.hashCode()));
            }
            details.setCustomerId(null);
            details.setPaymentMethod("STRIPE_LINK");
            details.setPaymentGateway("STRIPE");
            details.setPaymentLink(paymentLink.getUrl());
            details.setPaymentLinkDate(LocalDateTime.now());
            details.setPaymentLinkExpiryDate(null); // Payment Links are typically reusable; no explicit expiry
            if (paymentOrderDetailsReqDto.getTotal() != null) {
                details.setAmount(paymentOrderDetailsReqDto.getTotal().doubleValue());
            }
            details.setCurrency(paymentOrderDetailsReqDto.getCurrency());
            details.setPaymentStatus(PaymentStatus.PENDING);
            details.setPaymentRequestDate(LocalDateTime.now());
            details.setUpdatedAt(LocalDateTime.now());
            paymentDetailsRepository.save(details);
        } catch (Exception e) {
            // Do not fail link creation on DB issues; just log
            System.err.println("Failed to persist PaymentDetails for order " + orderId + ": " + e.getMessage());
        }

        return paymentLink.getUrl();
    }

    @Override
    public PaymentStatusDto verifyAndProcessPayment(String paymentId) throws StripeException {
        return null;
    }

    @Override
    public RefundResDto processRefund(RefundReqDto refundReqDto) throws StripeException {
        if (refundReqDto == null) {
            throw new IllegalArgumentException("refundReqDto cannot be null");
        }
        if (refundReqDto.getAmount() == null || refundReqDto.getAmount() <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than 0");
        }

        Stripe.apiKey = this.apiKey;

        long amountInSmallestUnit = Math.round(refundReqDto.getAmount() * 100); // cents/paise
        RefundCreateParams.Builder builder = RefundCreateParams.builder()
                .setAmount(amountInSmallestUnit)
                .setReason(RefundCreateParams.Reason.REQUESTED_BY_CUSTOMER);

        // Resolve the correct Stripe reference (payment_intent or charge)
        String paymentIntentId = null;
        String chargeId = null;

        Optional<PaymentDetails> detailsOpt = Optional.empty();
        if (refundReqDto.getPaymentId() != null) {
            detailsOpt = paymentDetailsRepository.findByPaymentId(refundReqDto.getPaymentId());
        } else if (refundReqDto.getOrderId() != null) {
            detailsOpt = paymentDetailsRepository.findByOrderId(refundReqDto.getOrderId());
        }
        if (detailsOpt.isPresent()) {
            String txId = detailsOpt.get().getTransactionId();
            if (txId != null && !txId.isBlank()) {
                if (txId.startsWith("pi_")) {
                    paymentIntentId = txId;
                } else if (txId.startsWith("ch_")) {
                    chargeId = txId;
                } else if (txId.startsWith("cs_")) { // Checkout Session
                    try {
                        Session session = Session.retrieve(txId);
                        String piFromSession = session.getPaymentIntent();
                        if (piFromSession != null && piFromSession.startsWith("pi_")) {
                            paymentIntentId = piFromSession;
                        }
                    } catch (Exception ignored) { }
                } else if (txId.startsWith("plink_")) {
                    try {
                        Map<String, Object> params = new HashMap<>();
                        params.put("payment_link", txId);
                        params.put("limit", 5);
                        SessionCollection sessions = Session.list(params);
                        if (sessions != null && sessions.getData() != null) {
                            for (Session s : sessions.getData()) {
                                if ("paid".equalsIgnoreCase(s.getPaymentStatus()) && s.getPaymentIntent() != null) {
                                    paymentIntentId = s.getPaymentIntent();
                                    break;
                                }
                            }
                        }
                    } catch (Exception ignored) { }
                }
            }
        }

        // Fallback 1: search PaymentIntents by metadata orderId (if provided)
        if (paymentIntentId == null && refundReqDto.getOrderId() != null) {
            try {
                Map<String, Object> searchParams = new HashMap<>();
                String query = String.format("metadata['orderId']:'%d' AND status:'succeeded'", refundReqDto.getOrderId());
                searchParams.put("query", query);
                StripeSearchResult<PaymentIntent> result = PaymentIntent.search(searchParams);
                if (result != null && result.getData() != null && !result.getData().isEmpty()) {
                    PaymentIntent pi = result.getData().get(0);
                    paymentIntentId = pi.getId();
                    // Upsert into DB for future
                    PaymentDetails pd = paymentDetailsRepository.findByOrderId(refundReqDto.getOrderId()).orElseGet(PaymentDetails::new);
                    pd.setOrderId(refundReqDto.getOrderId());
                    pd.setTransactionId(paymentIntentId);
                    if (pd.getPaymentId() == null) pd.setPaymentId((long) Math.abs(paymentIntentId.hashCode()));
                    if (pi.getAmount() != null) pd.setAmount(pi.getAmount() / 100.0d);
                    pd.setCurrency(pi.getCurrency());
                    pd.setPaymentGateway("STRIPE");
                    pd.setPaymentStatus(PaymentStatus.CAPTURED);
                    pd.setProcessedAt(LocalDateTime.now());
                    if (pd.getPaymentRequestDate() == null) pd.setPaymentRequestDate(LocalDateTime.now());
                    pd.setUpdatedAt(LocalDateTime.now());
                    paymentDetailsRepository.save(pd);
                }
            } catch (Exception ignored) { }
        }

        // Fallback 2: scan recent sessions by metadata orderId
        if (paymentIntentId == null && refundReqDto.getOrderId() != null) {
            try {
                Map<String, Object> params = new HashMap<>();
                params.put("limit", 25);
                SessionCollection sessions = Session.list(params);
                if (sessions != null && sessions.getData() != null) {
                    for (Session s : sessions.getData()) {
                        Map<String, String> md = s.getMetadata();
                        if (md != null && String.valueOf(refundReqDto.getOrderId()).equals(md.get("orderId"))
                                && "paid".equalsIgnoreCase(s.getPaymentStatus())
                                && s.getPaymentIntent() != null) {
                            paymentIntentId = s.getPaymentIntent();
                            PaymentDetails pd = paymentDetailsRepository.findByOrderId(refundReqDto.getOrderId()).orElseGet(PaymentDetails::new);
                            pd.setOrderId(refundReqDto.getOrderId());
                            pd.setTransactionId(paymentIntentId);
                            if (pd.getPaymentId() == null) pd.setPaymentId((long) Math.abs(paymentIntentId.hashCode()));
                            pd.setPaymentGateway("STRIPE");
                            pd.setPaymentStatus(PaymentStatus.CAPTURED);
                            pd.setUpdatedAt(LocalDateTime.now());
                            paymentDetailsRepository.save(pd);
                            break;
                        }
                    }
                }
            } catch (Exception ignored) { }
        }

        // Fallback 3: scan recent paid sessions by amount match (if metadata not present)
        if (paymentIntentId == null) {
            try {
                Map<String, Object> params = new HashMap<>();
                params.put("limit", 50);
                SessionCollection sessions = Session.list(params);
                if (sessions != null && sessions.getData() != null) {
                    for (Session s : sessions.getData()) {
                        if ("paid".equalsIgnoreCase(s.getPaymentStatus()) && s.getPaymentIntent() != null) {
                            Long amt = s.getAmountTotal();
                            if (amt != null && amt == amountInSmallestUnit) {
                                paymentIntentId = s.getPaymentIntent();
                                // Persist if orderId was supplied
                                if (refundReqDto.getOrderId() != null) {
                                    PaymentDetails pd = paymentDetailsRepository.findByOrderId(refundReqDto.getOrderId()).orElseGet(PaymentDetails::new);
                                    pd.setOrderId(refundReqDto.getOrderId());
                                    pd.setTransactionId(paymentIntentId);
                                    if (pd.getPaymentId() == null) pd.setPaymentId((long) Math.abs(paymentIntentId.hashCode()));
                                    pd.setAmount(amt / 100.0d);
                                    pd.setCurrency(s.getCurrency());
                                    pd.setPaymentGateway("STRIPE");
                                    pd.setPaymentStatus(PaymentStatus.CAPTURED);
                                    pd.setProcessedAt(LocalDateTime.now());
                                    if (pd.getPaymentRequestDate() == null) pd.setPaymentRequestDate(LocalDateTime.now());
                                    pd.setUpdatedAt(LocalDateTime.now());
                                    paymentDetailsRepository.save(pd);
                                }
                                break;
                            }
                        }
                    }
                }
            } catch (Exception ignored) { }
        }

        if (paymentIntentId != null) {
            builder.setPaymentIntent(paymentIntentId);
        } else if (chargeId != null) {
            builder.setCharge(chargeId);
        } else {
            throw new IllegalArgumentException("No Stripe payment reference found for refund: need payment_intent or charge id. Ensure transactionId is stored as Stripe id (pi_/ch_/cs_/plink_). You can also pass either paymentId or orderId.");
        }

        Refund refund = Refund.create(builder.build());

        // Persist refund details into PaymentDetails
        try {
            PaymentDetails target = null;
            if (detailsOpt.isPresent()) {
                target = detailsOpt.get();
            } else if (paymentIntentId != null) {
                target = paymentDetailsRepository.findByTransactionId(paymentIntentId).orElse(null);
            }
            if (target == null && refundReqDto.getOrderId() != null) {
                target = paymentDetailsRepository.findByOrderId(refundReqDto.getOrderId()).orElse(null);
            }
            if (target == null) {
                // Create minimal record if nothing found and we have orderId or PI
                target = new PaymentDetails();
                if (refundReqDto.getOrderId() != null) target.setOrderId(refundReqDto.getOrderId());
                if (paymentIntentId != null) target.setTransactionId(paymentIntentId);
                if (target.getPaymentId() == null && (target.getTransactionId() != null)) {
                    target.setPaymentId((long) Math.abs(target.getTransactionId().hashCode()));
                }
                // Ensure required fields
                target.setPaymentMethod("STRIPE_LINK");
                target.setPaymentGateway("STRIPE");
                if (target.getOrderId() != null && target.getTransactionId() != null) {
                    // ok to insert
                } else {
                    target = null; // don't attempt insert without basics
                }
            }
            if (target != null) {
                // refund timestamp
                LocalDateTime rDate;
                try {
                    Long created = refund.getCreated();
                    rDate = (created != null && created > 0) ?
                            LocalDateTime.ofInstant(Instant.ofEpochSecond(created), ZoneId.systemDefault()) : LocalDateTime.now();
                } catch (Exception e) { rDate = LocalDateTime.now(); }
                target.setRefundDate(rDate);
                // Store Stripe refund id as refundTransactionId (schema has only this column)
                target.setRefundTransactionId(refund.getId());
                // Optionally set reason
                target.setRefundReason("REQUESTED_BY_CUSTOMER");
                // Mark status
                target.setPaymentStatus(PaymentStatus.REFUNDED);
                target.setUpdatedAt(LocalDateTime.now());
                paymentDetailsRepository.save(target);
            }
        } catch (Exception persistEx) {
            System.err.println("Warning: failed to persist refund details: " + persistEx.getMessage());
        }

        RefundResDto res = new RefundResDto();
        res.setOrderId(refundReqDto.getOrderId());
        res.setPaymentId(refundReqDto.getPaymentId());
        res.setRefundAmount(java.math.BigDecimal.valueOf(refundReqDto.getAmount()));
        res.setCurrency(refund.getCurrency());

            PaymentStatus status;
        if ("succeeded".equalsIgnoreCase(refund.getStatus())) {
            status = PaymentStatus.REFUNDED;
        } else if ("pending".equalsIgnoreCase(refund.getStatus())) {
            status = PaymentStatus.UNDER_REVIEW;
        } else if ("failed".equalsIgnoreCase(refund.getStatus())) {
            status = PaymentStatus.FAILED;
        } else {
            status = PaymentStatus.UNDER_REVIEW;
        }
        res.setRefundStatus(status);

        try {
            Long created = refund.getCreated();
            if (created != null && created > 0) {
                LocalDateTime createdAt = LocalDateTime.ofInstant(Instant.ofEpochSecond(created), ZoneId.systemDefault());
                res.setRefundDate(createdAt);
            } else {
                res.setRefundDate(LocalDateTime.now());
            }
        } catch (Exception e) {
            res.setRefundDate(LocalDateTime.now());
        }
        try {
            String stripeRefundId = refund.getId();
            String balanceTxnId = refund.getBalanceTransaction();
            long refundIdNumeric = stripeRefundId != null ? Math.abs((long) stripeRefundId.hashCode()) : 0L;
            long refundTxnIdNumeric = balanceTxnId != null ? Math.abs((long) balanceTxnId.hashCode()) : refundIdNumeric;
            res.setRefundId(refundIdNumeric);
            res.setRefundTransactionId(refundTxnIdNumeric);
        } catch (Exception ignored) {
            res.setRefundId(null);
            res.setRefundTransactionId(null);
        }

        return res;
    }
}
