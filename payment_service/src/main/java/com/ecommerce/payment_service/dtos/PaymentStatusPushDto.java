package com.ecommerce.payment_service.dtos;

import com.ecommerce.payment_service.models.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
public class PaymentStatusPushDto {
    private Long paymentId;
    private Long orderId;
    private PaymentStatus newPaymentStatus;

    private String providerTransactionId;
    private String paymentProvider; // e.g., STRIPE
    private String paymentMethod;   // send as string enum expected by order-service
    private String currency;
    private BigDecimal amountPaid;
    private BigDecimal totalRefundedAmount;
    private String receiptUrl;
    private LocalDateTime paymentStatusUpdatedAt;
}

