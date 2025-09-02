package com.ecommerce.order_service.dtos;

import com.ecommerce.order_service.models.AddressType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressDto {
    private Long id;
    private String name;
    private String phone;
    private String line1;
    private String line2;
    private String city;
    private String state;
    private String zip;
    private String country;
    private String landmark;
    private Long userId;
    private AddressType addressType;
}

