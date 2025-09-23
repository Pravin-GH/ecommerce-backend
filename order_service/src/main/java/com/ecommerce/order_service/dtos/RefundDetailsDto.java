package com.ecommerce.order_service.dtos;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class RefundDetailsDto {
    private String refundTransactionId;
    private BigDecimal refundAmount;
    private LocalDateTime refundDate;
    private String refundCurrency;
    private String refundReason;
}

