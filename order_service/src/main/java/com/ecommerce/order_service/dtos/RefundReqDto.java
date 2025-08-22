package com.ecommerce.order_service.dtos;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class RefundReqDto {
    private Long paymentId;
    private Long orderId;
    private BigDecimal amount;
}
