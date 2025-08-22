package com.ecommerce.payment_service.dtos;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class PaymentDetailsDto {
    private Long paymentId;
    private Double amount;
    private String currency;
    private String status;
    private String customerId;
    private LocalDateTime paymentDate;
}
