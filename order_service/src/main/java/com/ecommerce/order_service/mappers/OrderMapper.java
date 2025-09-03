package com.ecommerce.order_service.mappers;

import com.ecommerce.order_service.dtos.OrderResDto;
import com.ecommerce.order_service.models.OrderItem;
import com.ecommerce.order_service.models.OrderSummary;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class OrderMapper {
    
    public OrderResDto mapToOrderResponse(OrderSummary order) {
        if (order == null) {
            return null;
        }
        
        return OrderResDto.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .orderDate(order.getCreatedAt())
                .status(order.getOrderStatus())
                .paymentStatus(order.getPaymentStatus())
                .shipmentStatus(order.getShipmentStatus())
                .subtotal(order.getTotalOrderAmount())
                .tax(order.getTotalTax())
                .discount(order.getTotalDiscount())
                .shippingCost(order.getTotalShippingCost())
                .total(order.getTotalAmountToPay())
                .shippingAddress(order.getShippingAddress())
                .billingAddressId(order.getBillingAddressId())
                .items(order.getOrderItems().stream()
                        .map(this::mapToOrderItemDto)
                        .collect(Collectors.toList()))
                .build();
    }
    
    private OrderResDto.OrderItemResDto mapToOrderItemDto(OrderItem item) {
        return OrderResDto.OrderItemResDto.builder()
                .id(item.getId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .discount(item.getDiscountAmount())
                .tax(item.getTaxAmount())
                .totalPrice(item.getTotalPrice())
                .itemStatus(item.getItemStatus())
                .build();
    }
}
