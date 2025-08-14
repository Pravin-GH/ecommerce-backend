package com.ecommerce.order_service.models;

import lombok.Getter;

@Getter
public enum PaymentMethod {
    CREDIT_CARD("Credit Card", true, true, false),
    UPI("UPI", true, true, true),
    NET_BANKING("Net Banking", true, true, true),
    COD("Cash on Delivery", false, false, false),
    WALLET("Digital Wallet", true, true, true),
    BNPL("Buy Now Pay Later", true, false, true),
    BANK_TRANSFER("Bank Transfer", true, true, true);

    private final String displayName;
    private final boolean online;
    private final boolean requiresPreAuthorization;
    private final boolean supportsRefund;

    PaymentMethod(String displayName, boolean online, boolean requiresPreAuthorization, boolean supportsRefund) {
        this.displayName = displayName;
        this.online = online;
        this.requiresPreAuthorization = requiresPreAuthorization;
        this.supportsRefund = supportsRefund;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
