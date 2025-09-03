package com.ecommerce.order_service.dtos;

import com.ecommerce.order_service.models.PaymentMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderReqDto {
    @NotNull(message = "User ID is required")
    private String userId;

    @NotNull(message = "User name is required")
    private String userName;


    @NotNull(message = "Email is required")
    private String email;

    @NotNull(message = "Phone number is required")
    private String phone;


    @NotEmpty(message = "Order items cannot be empty")
    private List<@Valid OrderItemReqDto> items;
    
    @NotNull(message = "Billing address is required")
//    private  OrderAddress billingAddress;
    private AddressDto billingAddress;
    
    @NotNull(message = "Shipping address is required")
//    private OrderAddress shippingAddress;
    private AddressDto shippingAddress;

//    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;
    
    private String promoCode;
    private String notes;

    // Convenience: expose ids for service/mappers if needed
    public Long getBillingAddressId() {
        return billingAddress != null ? billingAddress.getId() : null;
    }
    public Long getShippingAddressId() {
        return shippingAddress != null ? shippingAddress.getId() : null;
    }

    // Validate that only ids are provided (and present) for addresses in create flow
    @AssertTrue(message = "Billing and Shipping address id must be provided and > 0")
    public boolean isAddressIdsPresent() {
        return billingAddress != null && billingAddress.getId() != null && billingAddress.getId() > 0
            && shippingAddress != null && shippingAddress.getId() != null && shippingAddress.getId() > 0;
    }

    @Data
    public static class OrderItemReqDto extends com.ecommerce.order_service.dtos.OrderItemReqDto {
        // This extends the standalone DTO for backward compatibility
    }
}
