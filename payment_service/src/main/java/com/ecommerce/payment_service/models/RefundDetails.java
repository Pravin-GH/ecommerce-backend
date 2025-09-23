package com.ecommerce.payment_service.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "refund_details")
public class RefundDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_details_id", nullable = false)
    private PaymentDetails paymentDetails;

    @Column(nullable = false, unique = true)
    private String refundTransactionId; // Stripe refund id (re_...)

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal refundAmount;

    @Column(nullable = false)
    private LocalDateTime refundDate;

    @Column(length = 255)
    private String refundReason;

    @Column(length = 50)
    private String refundCurrency;
}

