package com.ecommerce.order_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class InitiatePaymentReqDto {
    private Long orderId;
    private String phone;
    PaymentOrderDetailsReqDto paymentOrderDetailsReqDto;
}
