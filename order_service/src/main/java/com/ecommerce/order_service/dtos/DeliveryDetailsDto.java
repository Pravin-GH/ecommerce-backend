package com.ecommerce.order_service.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeliveryDetailsDto {
    @NotNull(message = "Delivery date and time is required")
    private LocalDateTime deliveredAt;
    
    @NotBlank(message = "Recipient name is required")
    private String recipientName;
    
    private String recipientRelationship; // e.g., "self", "neighbor", "reception", etc.
    private String deliveryNotes;
    private String deliveryProof; // Could be a URL to signature/image
    private String deliveryPersonName;
    private String deliveryPersonContact;
    
    // For returns/replacements
    private boolean requiresReturn;
    private String returnReason;
    private String returnInstructions;
}
