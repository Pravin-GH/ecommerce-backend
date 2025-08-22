package com.ecommerce.order_service.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ShippingDetailsDto {
    @NotBlank(message = "Tracking number is required")
    private String trackingNumber;
    
    @NotBlank(message = "Carrier name is required")
    private String carrierName;
    
    @NotBlank(message = "Service type is required")
    private String serviceType;
    
    @NotNull(message = "Estimated delivery date is required")
    private LocalDateTime estimatedDeliveryDate;
    
    private String trackingUrl;
    private String notes;
}
