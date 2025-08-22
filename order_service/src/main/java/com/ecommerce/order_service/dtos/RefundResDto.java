package com.ecommerce.order_service.dtos;

import com.ecommerce.order_service.models.PaymentStatus;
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
