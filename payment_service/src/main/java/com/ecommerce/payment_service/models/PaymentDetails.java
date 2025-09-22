package com.ecommerce.payment_service.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter

@Entity(name = "payment_details")
@Table(name = "payment_details")
@EntityListeners(AuditingEntityListener.class)
public class PaymentDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @CreatedDate
    private LocalDateTime paymentRequestDate;
    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private Long orderId;
    @Column(unique = true, nullable = false)
    private Long paymentId;
    @Column(unique = true, nullable = false)
    private String transactionId; // primary reference (PI id preferred)

    // Stripe references
    @Column
    private String paymentIntentId; // pi_...
    @Column
    private String chargeId; // ch_...
    @Column
    private String balanceTransactionId; // txn_...
    @Column
    private String checkoutSessionId; // cs_...
    @Column
    private String paymentLinkId; // plink_...

    private String customerId;

    @Column(nullable = false)
    private String paymentMethod;
    @Column
    private String paymentGateway;
    @Column
    private String paymentLink;
    @Column
    private LocalDateTime paymentLinkDate;
    @Column
    private LocalDateTime paymentLinkExpiryDate;

    private Double amount;
    private String currency;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;
    @Column
    private LocalDateTime processedAt;

    // Receipt and card details (non-PCI)
    @Column
    private String receiptUrl;
    @Column
    private String cardBrand;
    @Column(length = 4)
    private String cardLast4;

    // Failure diagnostics
    @Column
    private String failureCode;
    @Column(length = 500)
    private String failureMessage;

    // Fees and net settlement
    @Column(precision = 12, scale = 2)
    private BigDecimal feeAmount;
    @Column
    private String feeCurrency;
    @Column(precision = 12, scale = 2)
    private BigDecimal netAmount;
    @Column
    private String netCurrency;

    // Refund details
    @OneToMany(mappedBy = "paymentDetails", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<RefundDetails> refunds = new java.util.ArrayList<>();

    @Column
    private LocalDateTime refundDate;
    @Column
    private String refundTransactionId; // re_...
    @Column(precision = 12, scale = 2)
    private BigDecimal refundAmount;
    @Column
    private String refundCurrency;
    @Column
    private String refundBalanceTransactionId; // txn_... of refund
    @Column
    private String refundReason;
    @Column
    private String refundNote;

    // Webhook diagnostics
    @Column
    private String webhookLastEventId;
    @Column
    private LocalDateTime webhookLastSeenAt;

    // Optional idempotency reference for backend→Stripe calls
    @Column
    private String idempotencyKey;
}
