package com.ecommerce.payment_service.dtos;

import com.ecommerce.payment_service.models.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class InitiatePaymentResDto {
    private String paymentLink;
    private Long orderId;
    private Long paymentId;
    private String paymentLinkId; // plink_...
    private String paymentProvider; // STRIPE
    private BigDecimal amount;
    private String currency;
    private PaymentStatus paymentStatus;
}
