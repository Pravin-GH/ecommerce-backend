package com.ecommerce.payment_service.dtos;

import com.ecommerce.payment_service.models.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Setter
@Getter
public class RefundResDto {
    private Long paymentId;
    private Long orderId;
    private BigDecimal refundAmount;
    private String currency;
    private PaymentStatus refundStatus;
    private LocalDateTime refundDate;
    private Long refundId;
    private Long refundTransactionId;
}
