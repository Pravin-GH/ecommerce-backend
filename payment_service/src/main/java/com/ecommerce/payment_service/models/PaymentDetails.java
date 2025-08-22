package com.ecommerce.payment_service.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@Setter
@Getter

@Entity(name = "payment_details")
@Table(name = "payment_details")
public class PaymentDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @CreatedDate
    private LocalDateTime paymentRequestDate;
    @LastModifiedDate
    private LocalDateTime updatedAt;
//    private LocalDateTime paymentRequestDate;

    @Column(nullable = false)
    private Long orderId;
    @Column(unique = true, nullable = false)
    private Long paymentId;
    @Column(unique = true, nullable = false)
    private String transactionId;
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

    @Column
    private LocalDateTime refundDate;
    @Column(unique = true)
    private String refundTransactionId;
    @Column
    private String refundReason;
    @Column
    private String refundNote;
}
