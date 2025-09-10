package com.ecommerce.order_service.models;

import lombok.Getter;

@Getter
public enum OrderStatus {
    SUBMITTED, //created but not yet confirmed
    CONFIRMED, //confirmed by the system
    PAID, //payment done but not yet shipped
    PAYMENT_FAILED,
    PROCESSING,
    AWAITING_PICK_UP,
    PICKED_UP,
    SHIPPED,
    IN_TRANSIT,
    DELIVERED,
    DELIVERY_RE_ATTEMPT,
    DELIVERY_FAILED,
    CANCELLED, //cancelled by the customer or system
    RETURNED, //returned by the customer and refund processed
    ON_HOLD,
    FAILED,
    REFUNDED,
    REPLACEMENT_IN_PROGRESS, OUT_FOR_DELIVERY;

    public boolean isCompleted() {
        return this == DELIVERED || this == CANCELLED || this == RETURNED;
    }

    public boolean isModifiable() {
        return !(this == CANCELLED || this == RETURNED || this == DELIVERED);
    }

    public boolean isPONC() {
        return this == SHIPPED || this == DELIVERED;
    }
    public boolean isValidStatusTransition(OrderStatus newStatus) {
        if (this == newStatus) {
            return true; // No change is always valid
        }

        return switch (this) {
            case SUBMITTED -> newStatus == CONFIRMED || newStatus == CANCELLED || newStatus == FAILED;
            case CONFIRMED -> newStatus == PAID || newStatus == CANCELLED || newStatus == ON_HOLD || newStatus == FAILED;
            case PAID -> newStatus == SHIPPED || newStatus == CANCELLED || newStatus == FAILED;
            case SHIPPED -> newStatus == DELIVERED || newStatus == RETURNED || newStatus == FAILED;
            case DELIVERED -> newStatus == RETURNED;
            case ON_HOLD -> newStatus == CONFIRMED || newStatus == CANCELLED || newStatus == FAILED;
            case CANCELLED, RETURNED, FAILED -> false; // Terminal states cannot be changed
            default -> false;
        };

/*
        switch (this) {
            case SUBMITTED:
                return newStatus == CONFIRMED || newStatus == CANCELLED || newStatus == FAILED;
            case CONFIRMED:
                return newStatus == PAID || newStatus == CANCELLED || newStatus == ON_HOLD || newStatus == FAILED;
            case PAID:
                return newStatus == SHIPPED || newStatus == CANCELLED || newStatus == FAILED;
            case SHIPPED:
                return newStatus == DELIVERED || newStatus == RETURNED || newStatus == FAILED;
            case DELIVERED:
                return newStatus == RETURNED;
            case ON_HOLD:
                return newStatus == CONFIRMED || newStatus == CANCELLED || newStatus == FAILED;
            case CANCELLED:
            case RETURNED:
            case FAILED:
                return false; // Terminal states cannot be changed
            default:
                return false;
        }
 */
    }
}
