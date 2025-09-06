package com.ecommerce.payment_service.dtos;


import com.ecommerce.payment_service.models.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentOrderDetailsReqDto {
    private Long id;
    private String orderNumber;
    private String userId;
    private String email;
    private String phone;
//    private OrderStatus status;
    private LocalDateTime orderDate;
    private BigDecimal subtotal;
    private BigDecimal tax;
    private BigDecimal shippingCost;
    private BigDecimal discount;
    private BigDecimal total;
    private PaymentStatus paymentStatus;
//    private PaymentMethod paymentMethod;
//    private ShipmentStatus shipmentStatus;
//    private LocalDateTime deliveryDate;
    private List<OrderItemReqDto> items;
//    private OrderAddress billingAddress;
//    private OrderAddress shippingAddress;
//    private String trackingNumber;
    private String currency;
//    private String notes;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemReqDto {
        private Long id;
        private String productId;
        private String productName;
        private String productSku;
        private String productImageUrl;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal discount;
        private BigDecimal tax;
        private BigDecimal totalPrice;
//        private OrderItemStatus itemStatus;
        private boolean returnable;
        private Integer returnWindowDays;
    }
}
