package com.ecommerce.order_service.models;

import lombok.Getter;

import java.util.*;

@Getter
public enum OrderStatus {
    PLACED, //initial status when order is created
    CONFIRMED, //confirmed by the system
    PROCESSING,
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
    RETURNED, //returned by the customer and refund processed
    CANCELLED, //cancelled by the customer or system

    REFUNDED;

    /**
     * User roles for status visibility.
     */
    public enum UserRole {
        WAREHOUSE, DELIVERY_PARTNER
    }

    /**
     * Statuses visible to Warehouse users.
     */
    public static final Set<OrderStatus> WAREHOUSE_STATUSES = EnumSet.of(
            PROCESSING, ON_HOLD, READY_FOR_PICKUP, DELIVERY_RETURN_RECEIVED, DELIVERY_FAILED
    );

    /**
     * Statuses visible to Delivery Partner/Channel users.
     */
    public static final Set<OrderStatus> DELIVERY_PARTNER_STATUSES = EnumSet.of(
            PICKED_UP, SHIPPED, ARRIVED_AT_DESTINATION, OUT_FOR_DELIVERY, DELIVERY_REATTEMPT, DELIVERY_RETURNED
    );

    /**
     * Get visible statuses for a given user role.
     */
    public static Set<OrderStatus> getVisibleStatusesForRole(UserRole role) {
        return switch (role) {
            case WAREHOUSE -> WAREHOUSE_STATUSES;
            case DELIVERY_PARTNER -> DELIVERY_PARTNER_STATUSES;
        };
    }

    /**
     * Returns the set of next valid statuses for this status and the given user role.
     * Only includes statuses that are both valid transitions and visible to the role.
     */
    public Set<OrderStatus> getNextValidStatusesForRole(UserRole role) {
        Set<OrderStatus> visible = getVisibleStatusesForRole(role);
        Set<OrderStatus> result = EnumSet.noneOf(OrderStatus.class);
        for (OrderStatus status : OrderStatus.values()) {
            if (this.isValidStatusTransition(status) && visible.contains(status)) {
                result.add(status);
            }
        }
        return result;
    }

    public boolean isCompleted() {
        return this == DELIVERED || this == CANCELLED || this == RETURNED;
    }

    public boolean isModifiable() {
        return !(this == CANCELLED || this == RETURNED || this == DELIVERED);
    }

    public boolean isPONC() {
        return this == SHIPPED || this == DELIVERED;
    }

    /**
     * Validate if transition from this status to newStatus is allowed.
     */
    public boolean isValidStatusTransition(OrderStatus newStatus) {
        if (this == newStatus) {
            return true; // No change is always valid
        }
        return switch (this) {
            case PLACED -> newStatus == CONFIRMED || newStatus == CANCELLED; // || newStatus == FAILED;
            case CONFIRMED -> newStatus == PROCESSING || newStatus == CANCELLED; // || newStatus == ON_HOLD || newStatus == FAILED;
            case PROCESSING -> newStatus == READY_FOR_PICKUP || newStatus == ON_HOLD || newStatus == CANCELLED;
            case ON_HOLD -> newStatus == CONFIRMED || newStatus == CANCELLED;
            case READY_FOR_PICKUP -> newStatus == PICKED_UP;// || newStatus == CANCELLED;
            case PICKED_UP -> newStatus == SHIPPED; // || newStatus == CANCELLED;
            case SHIPPED -> newStatus == ARRIVED_AT_DESTINATION; // || newStatus == CANCELLED;
            case ARRIVED_AT_DESTINATION -> newStatus == OUT_FOR_DELIVERY; // || newStatus == CANCELLED;
            case OUT_FOR_DELIVERY -> newStatus == DELIVERED || newStatus == DELIVERY_REATTEMPT || newStatus == DELIVERY_RETURNED; // || newStatus == CANCELLED;
            case DELIVERED -> newStatus == RETURNED || newStatus == REPLACED;
            case DELIVERY_REATTEMPT -> newStatus == DELIVERED || newStatus == DELIVERY_RETURNED; // || newStatus == CANCELLED;
            case DELIVERY_RETURNED -> newStatus == DELIVERY_RETURN_RECEIVED || newStatus == DELIVERY_FAILED;
            case REPLACED, RETURNED, CANCELLED -> false; // Terminal states cannot be changed
            default -> false;
        };
    }
}
