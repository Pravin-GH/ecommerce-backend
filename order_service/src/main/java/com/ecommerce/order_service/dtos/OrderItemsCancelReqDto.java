package com.ecommerce.order_service.dtos;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemsCancelReqDto {
    @NotEmpty(message = "At least one item ID to replace is required")
    private List<OrderItemReqDto> orderItemsToCancel;

}
