package com.ecommerce.order_service.utils;

import com.ecommerce.order_service.models.OrderItemStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.EnumSet;
import java.util.Set;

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
    
    public static boolean canBeDelivered(OrderItemStatus currentStatus) {
        return currentStatus != OrderItemStatus.DELIVERED && 
               !NON_DELIVERABLE_STATUSES.contains(currentStatus);
    }
    
    public static Set<OrderItemStatus> getNonDeliverableStatuses() {
        return Set.copyOf(NON_DELIVERABLE_STATUSES);
    }
}
