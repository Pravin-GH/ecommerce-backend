package com.ecommerce.order_service.models;

import lombok.Getter;

@Getter
public enum AddressType {
    BILLING,
    SHIPPING,
    BOTH;

    public boolean isBillingAddress() {
        return this == BILLING || this == BOTH;
    }

    public boolean isShippingAddress() {
        return this == SHIPPING || this == BOTH;
    }
}
