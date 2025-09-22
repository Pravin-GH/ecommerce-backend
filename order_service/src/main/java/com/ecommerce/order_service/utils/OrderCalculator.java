package com.ecommerce.order_service.utils;

import com.ecommerce.order_service.models.OrderItem;
import com.ecommerce.order_service.models.OrderSummary;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Utility class for order-related calculations
 */
@Component
public class OrderCalculator {
    // Shipping configuration constants - could be moved to application.properties
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("100.00");
    private static final BigDecimal STANDARD_SHIPPING_COST = new BigDecimal("9.99");
    private static final BigDecimal HEAVY_ITEM_SURCHARGE = new BigDecimal("5.00");
    private static final BigDecimal HEAVY_ITEM_WEIGHT_THRESHOLD = new BigDecimal("10.00");
    
    /**
     * Calculate total for a single order item
     */
    public static BigDecimal calculateItemTotal(BigDecimal unitPrice, int quantity, BigDecimal discount,
                                               BigDecimal tax) {
        BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return subtotal.subtract(discount).add(tax);
    }
    
    /**
     * Calculate all order totals (subtotal, tax, shipping, etc.)
     */
    public void calculateOrderTotals(OrderSummary order, List<OrderItem> items) {
        // Calculate subtotal (sum of all item totals)
        BigDecimal subtotal = items.stream()
                .map(item -> item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        // Calculate total discount and tax
        BigDecimal totalDiscount = items.stream()
                .map(OrderItem::getDiscountAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
        BigDecimal totalTax = items.stream()
                .map(OrderItem::getTaxAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        

        // Set calculated values
        order.setTotalOrderAmount(subtotal);
        order.setTotalDiscount(totalDiscount);
        order.setTotalTax(totalTax);

        // Calculate shipping cost
        BigDecimal shippingCost = calculateShippingCost(order, items);
        order.setTotalShippingCost(shippingCost);
        order.setTotalAmountToPay(calculateFinalTotal(order));
    }
    
    /**
     * Calculate shipping cost based on order details
     */
    public BigDecimal calculateShippingCost(OrderSummary order, List<OrderItem> items) {
        if (order.getTotalOrderAmount().compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal baseShippingCost = STANDARD_SHIPPING_COST;
        
        boolean hasHeavyItems = items.stream()
                .anyMatch(item -> item.getWeight() != null && 
                        item.getWeight().compareTo(HEAVY_ITEM_WEIGHT_THRESHOLD) > 0);
                
        if (hasHeavyItems) {
            baseShippingCost = baseShippingCost.add(HEAVY_ITEM_SURCHARGE);
        }
        
        return baseShippingCost;
    }
    
    /**
     * Calculate final total including all charges
     */
    public BigDecimal calculateFinalTotal(OrderSummary order) {
        return order.getTotalOrderAmount()
                .add(order.getTotalShippingCost())
                .subtract(order.getTotalDiscount())
                .add(order.getTotalTax());
    }
}
