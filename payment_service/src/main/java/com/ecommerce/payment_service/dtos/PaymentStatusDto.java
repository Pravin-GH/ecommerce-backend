package com.ecommerce.payment_service.dtos;

import com.ecommerce.payment_service.models.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class PaymentStatusDto {
    private Long paymentId;
    private Long orderId;
    private PaymentStatus status; // SUCCESS, FAILED, PENDING, etc.
    private String message;
    private LocalDateTime processedAt;
}
