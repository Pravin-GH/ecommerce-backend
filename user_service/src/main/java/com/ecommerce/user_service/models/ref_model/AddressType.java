package com.ecommerce.user_service.models.ref_model;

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
