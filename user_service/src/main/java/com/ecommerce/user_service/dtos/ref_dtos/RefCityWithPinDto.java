package com.ecommerce.user_service.dtos.ref_dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Minimal city representation with inline pin (1:1).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefCityWithPinDto {
    private Long id;
    private String name;
    private Long pinId;
    private String pinCode;
}

