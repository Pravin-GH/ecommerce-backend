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
import com.stripe.model.PaymentLink;
import com.stripe.model.Price;
import com.stripe.model.Product;
import com.stripe.model.Refund;
import com.stripe.model.checkout.Session;
import com.stripe.param.PaymentLinkCreateParams;
import com.stripe.param.PriceCreateParams;
import com.stripe.param.ProductCreateParams;
import com.stripe.param.RefundCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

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

// Set your secret key. Remember to switch to your live secret key in production.
// See your keys here: https://dashboard.stripe.com/apikeys

        System.out.println("StripeAdapter: InitiatePayment Order Id: " + orderId + ", Order.getOrderId: " + paymentOrderDetailsReqDto.getId());

        Stripe.apiKey = this.apiKey;

        ProductCreateParams productParams = ProductCreateParams.builder()
//                .setId("price_1234")
                .setName("Order Id: " + orderId + "OrderNumber: " + paymentOrderDetailsReqDto.getOrderNumber() + " Phone: " + phone)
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
                .setPrice(price.getId()) // Replace with your actual Price ID
                .setQuantity(1L)
                .build();

        String paymentSuccessRedirectUrlReq = paymentSuccessRedirectUrl + "/order-confirmation?orderId=" + orderId +
                "&paymentStatus=SUCCESS";
        System.out.println("paymentSuccessRedirectUrl: " + paymentSuccessRedirectUrlReq);

        // Build the after completion redirect configuration
        PaymentLinkCreateParams.AfterCompletion.Redirect redirect =
                PaymentLinkCreateParams.AfterCompletion.Redirect.builder()
//                        .setUrl("https://19da0a05bea5.ngrok-free.app/order-confirmation?orderId=" + orderId + "&paymentStatus=SUCCESS") // Replace with your actual redirect URL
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

        // Create payment link
        PaymentLinkCreateParams linkParams = PaymentLinkCreateParams.builder()
                .addLineItem(lineItem)
                .setAfterCompletion(afterCompletion)
                .putAllMetadata(metadata)
                .build();


        PaymentLink paymentLink = PaymentLink.create(linkParams);

        // Print the payment link URL
        System.out.println(paymentLink.toString());
        System.out.println(paymentLink.getMetadata());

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

        // Resolve the correct Stripe reference (payment_intent or charge) from our DB transactionId
        String paymentIntentId = null;
        String chargeId = null;
        if (refundReqDto.getPaymentId() != null) {
            Optional<PaymentDetails> detailsOpt = paymentDetailsRepository.findByPaymentId(refundReqDto.getPaymentId());
            if (detailsOpt.isPresent()) {
                String txId = detailsOpt.get().getTransactionId();
                if (txId != null && !txId.isBlank()) {
                    if (txId.startsWith("pi_")) {
                        paymentIntentId = txId;
                    } else if (txId.startsWith("ch_")) {
                        chargeId = txId;
                    } else if (txId.startsWith("cs_")) { // Checkout Session
                        // Try to resolve the payment intent from the session
                        try {
                            Session session = Session.retrieve(txId);
                            String piFromSession = session.getPaymentIntent();
                            if (piFromSession != null && piFromSession.startsWith("pi_")) {
                                paymentIntentId = piFromSession;
                            }
                        } catch (Exception ignored) {
                            // Fall through to error below if we can't resolve
                        }
                    }
                }
            }
        }

        if (paymentIntentId != null) {
            builder.setPaymentIntent(paymentIntentId);
        } else if (chargeId != null) {
            builder.setCharge(chargeId);
        } else {
            throw new IllegalArgumentException("No Stripe payment reference found for refund: need payment_intent or charge id. Ensure transactionId is stored as 'pi_...' or 'ch_...' or a 'cs_...' session.");
        }

        Refund refund = Refund.create(builder.build());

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
            String stripeRefundId = refund.getId(); // e.g., re_...
            String balanceTxnId = refund.getBalanceTransaction(); // e.g., txn_...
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
