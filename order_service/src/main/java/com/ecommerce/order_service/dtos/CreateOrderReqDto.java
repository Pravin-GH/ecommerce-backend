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
    public static class OrderItemReqDto {

    @NotBlank(message = "Product ID is required")
        private String productId;

    @NotBlank(message = "Product name is required")
        private String productName;
        
    @NotBlank(message = "Product SKU is required")
        private String sku;
        
    @Min(value = 1, message = "Quantity must be at least 1")
        private int quantity;
        
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        private BigDecimal unitPrice;
        
    @DecimalMin(value = "0.00", message = "Discount cannot be negative")
        private BigDecimal discount = BigDecimal.ZERO;
        
    @DecimalMin(value = "0.00", message = "Tax cannot be negative")
        private BigDecimal tax = BigDecimal.ZERO;
    }
}
