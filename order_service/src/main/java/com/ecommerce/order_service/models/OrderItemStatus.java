package com.ecommerce.order_service.models;

import lombok.Getter;

@Getter
public enum OrderItemStatus {
    ORDERED,
    PLACED, //yet to be processed
    CONFIRMED, //confirmed by the system
    PROCESSING, //prepared for shipment
    ON_HOLD,
    READY_FOR_PICKUP,
    PICKED_UP,
    SHIPPED,
    ARRIVED_AT_DESTINATION,
    OUT_FOR_DELIVERY,
    DELIVERED,
    DELIVERY_REATTEMPT,
    DELIVERY_RETURNED,
    DELIVERY_RETURN_RECEIVED,
    DELIVERY_FAILED,
    REPLACED,
    RETURNED,
    CANCELLED, //cancelled by the customer or system
    REFUNDED,
    REPLACEMENT_IN_PROGRESS,
    REPLACEMENT_DELIVERED,
    BACKORDER, //not available, but on backorder list to be processed
    OUT_OF_STOCK;

    public boolean isTerminal() {
/*
        return this == DELIVERED ||
               this == RETURNED ||
               this == REFUNDED || 
               this == CANCELLED;
*/
        return  this == RETURNED ||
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
