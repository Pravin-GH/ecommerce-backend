package com.ecommerce.order_service.utils;

import com.ecommerce.order_service.models.OrderItemStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.EnumSet;
import java.util.Set;

/**
 * Utility class for validating order item status transitions and rules.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OrderItemStatusValidator {
    
    private static final Set<OrderItemStatus> NON_DELIVERABLE_STATUSES = EnumSet.of(
        OrderItemStatus.CANCELLED,
        OrderItemStatus.RETURNED,
        OrderItemStatus.REPLACED,
        OrderItemStatus.REFUNDED,
        OrderItemStatus.ON_HOLD,
        OrderItemStatus.BACKORDER,
        OrderItemStatus.OUT_OF_STOCK
    );
    
    /**
     * Checks if an order item can be marked as delivered.
     *
     * @param currentStatus The current status of the order item
     * @return true if the item can be delivered, false otherwise
     */
    public static boolean canBeDelivered(OrderItemStatus currentStatus) {
        return currentStatus != OrderItemStatus.DELIVERED && 
               !NON_DELIVERABLE_STATUSES.contains(currentStatus);
    }
    
    /**
     * Gets the set of statuses that prevent an item from being delivered.
     *
     * @return An unmodifiable set of non-deliverable statuses
     */
    public static Set<OrderItemStatus> getNonDeliverableStatuses() {
        return Set.copyOf(NON_DELIVERABLE_STATUSES);
    }
}
