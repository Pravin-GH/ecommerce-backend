package com.ecommerce.payment_service.dtos;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class InitiatePaymentReqDto {
    private Long orderId;
    private String phone;
    private PaymentOrderDetailsReqDto paymentOrderDetailsReqDto;
}
