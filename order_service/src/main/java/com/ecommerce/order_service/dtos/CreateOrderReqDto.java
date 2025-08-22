package com.ecommerce.order_service.dtos;

import com.ecommerce.order_service.models.OrderAddress;
import com.ecommerce.order_service.models.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderReqDto {
    @NotNull(message = "User ID is required")
    private String userId;

    @NotEmpty(message = "Order items cannot be empty")
    private List<@Valid OrderItemReqDto> items;
    
    @NotNull(message = "Billing address is required")
    private OrderAddress billingAddress;
    
    @NotNull(message = "Shipping address is required")
    private OrderAddress shippingAddress;
    
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
    
    private String promoCode;
    private String notes;
    
    @Data
    public static class OrderItemReqDto extends com.ecommerce.order_service.dtos.OrderItemReqDto {
        // This extends the standalone DTO for backward compatibility
    }
}
