package com.ecommerce.payment_service.models;

import lombok.Getter;

@Getter
public enum PaymentStatus {
    PENDING,
    AUTHORIZED, //Payment has been authorized but not yet captured
    CAPTURED, //Payment has been successfully captured
    SETTLED, //Payment has been settled to the merchant's account
    DECLINED,
    FAILED,
    REFUNDED,
    UNDER_REVIEW, //Payment is under review for potential fraud
    VOIDED; //voided/cancelled

    public boolean isSuccessful() {
        return this == AUTHORIZED || this == CAPTURED || this == SETTLED;
    }

    public boolean isTerminal() { //check if payment is in final state/cannot be modified
        return this == SETTLED || this == DECLINED || this == FAILED || this == REFUNDED || this == VOIDED;
    }
}
