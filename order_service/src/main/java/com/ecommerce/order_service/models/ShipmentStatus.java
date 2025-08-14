package com.ecommerce.order_service.models;

import lombok.Getter;

@Getter
public enum ShipmentStatus {
    PENDING, //order is being processed
    PICKED_UP,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERY_ATTEMPTED, //Delivery attempt was made but unsuccessful
    DELIVERED,
    RETURNING,
    RETURNED,
    LOST, //Order is lost in transit
    DAMAGED,
    DELAYED;

    public boolean isTerminal() {
        return this == DELIVERED || this == RETURNED || this == LOST || this == DAMAGED;
    }

    public boolean isInTransit() {
        return this == IN_TRANSIT || this == OUT_FOR_DELIVERY || this == DELIVERY_ATTEMPTED || this == DELAYED;
    }
}
