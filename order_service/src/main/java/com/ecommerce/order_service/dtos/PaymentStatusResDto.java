package com.ecommerce.order_service.dtos;

import com.ecommerce.order_service.models.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class PaymentStatusResDto {
    private Long paymentId;
    private Long orderId;
    private PaymentStatus paymentStatus;
    private LocalDateTime paymentDate;
}
