package com.ecommerce.payment_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RefundReqDto {
    private Long paymentId;
    private Long orderId;
    private Double amount;
}
