package com.ecommerce.order_service.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemReqDto {
    @NotBlank(message = "Product ID is required")
    private String productId;

    @NotBlank(message = "Product name is required")
    private String productName;

    @NotBlank(message = "Product image URL is required")
    private String productImageUrl;
    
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
    
    private Long replaceItemId; // For replacements, to track which item is being replaced
    private String replacementReason; // Reason for replacement

}
