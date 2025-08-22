package com.ecommerce.order_service.models;

import lombok.Getter;

@Getter
public enum OrderItemStatus {
    ORDERED, //yet to be processed
    PROCESSING, //prepared for shipment
    SHIPPED,
    OUT_FOR_DELIVERY,
    DELIVERED,
    RETURNED,
    REPLACED,
    REFUNDED,
    CANCELLED,
    BACKORDER, //not available, but on backorder list to be processed
    OUT_OF_STOCK, ON_HOLD;

    public boolean isTerminal() {
        return this == DELIVERED ||
               this == RETURNED ||
               this == REFUNDED || 
               this == CANCELLED;
    }

    public boolean isModifiable() {
        return !(this == DELIVERED || this == RETURNED || this == REFUNDED || this == CANCELLED);
    }

    public boolean isInTransit() {
        return this == SHIPPED || this == OUT_FOR_DELIVERY;
    }
}
